package com.gzhuoj.contest.judge;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gzhuacm.sdk.problem.api.ProblemApi;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.ConnectionCallback;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
@Slf4j
public class LocalWasmJudge {
    private final JdbcTemplate jdbc;
    private final com.gzhuoj.contest.service.board.BoardEvents events;
    private final ProblemApi problems;
    private final ObjectMapper json;
    @Value("${gzhuoj.wasm.enabled:false}") private boolean enabled;
    @Value("${gzhuoj.wasm.node:node}") private String node;
    @Value("${gzhuoj.wasm.script:tools/wasm-judge/judge.mjs}") private String script;
    private boolean initialized;

    @Scheduled(fixedDelay = 800)
    public void next() {
        if (!enabled) return;
        if (!initialized) {
            jdbc.execute("""
                    CREATE TABLE IF NOT EXISTS wasm_verdict (
                        submit_id INT PRIMARY KEY, diagnostic TEXT NOT NULL
                    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
                    """);
            initialized = true;
        }
        // The connection-scoped lock is automatically released if this instance dies.
        jdbc.execute((ConnectionCallback<Void>) connection -> {
            if (!lock(connection, "GET_LOCK('gzhuoj-contest.wasm',0)")) return null;
            try (var query = connection.prepareStatement("""
                    SELECT s.submit_id,s.problem_num,s.language,c.code,s.contest_num FROM submit s
                    JOIN submit_code c USING(submit_id) WHERE s.judger='WASM' AND s.status IN (8,12)
                    ORDER BY s.submit_id LIMIT 1
                    """); var rs = query.executeQuery()) {
                if (!rs.next()) return null;
                int id = rs.getInt(1);
                jdbc.update("UPDATE submit SET status=12 WHERE submit_id=?", id);
                JsonNode verdict;
                try { verdict = evaluate(rs.getInt(2), rs.getInt(3), rs.getString(4)); }
                catch (Exception ex) {
                    log.error("Local judge failed for submission {}", id, ex);
                    verdict = json.valueToTree(Map.of("status",10,"message","评测服务异常，请查看比赛服务日志"));
                }
                jdbc.update("INSERT INTO wasm_verdict VALUES (?,?) ON DUPLICATE KEY UPDATE diagnostic=VALUES(diagnostic)",
                        id, verdict.path("message").asText(""));
                jdbc.update("UPDATE submit SET status=?,exec_time=?,memory=? WHERE submit_id=?",
                        verdict.get("status").asInt(), verdict.path("ms").asInt(), verdict.path("memory").asInt(), id);
                events.changed(rs.getInt("contest_num"));
            } finally { lock(connection,"RELEASE_LOCK('gzhuoj-contest.wasm')"); }
            return null;
        });
    }
    private boolean lock(Connection c, String expression) throws java.sql.SQLException {
        try (var stmt=c.createStatement(); var rs=stmt.executeQuery("SELECT "+expression)) {
            return rs.next() && rs.getInt(1)==1;
        }
    }
    private JsonNode evaluate(int problem, int language, String code) throws Exception {
        var info = problems.queryProByNum(problem).getData();
        if (info == null || !Objects.equals(info.getSpj(),0) || !Objects.equals(info.getProblemType(),0))
            throw new IllegalStateException("Local runner requires a standard batch problem");
        int time = info.getTimeLimit(), memory = info.getMemoryLimit();
        if (time < 1 || time > 30000 || memory < 1 || memory > 512) throw new IllegalArgumentException("Unsupported problem limits");
        var resources = problems.upload(problem).getData();
        var inputs = new TreeMap<String,String>();
        var outputs = new TreeMap<String,String>();
        for (var r : resources) {
            String n=r.getFileName();
            if (n.endsWith(".in")) inputs.put(n.substring(0,n.length()-3),r.getFileContent());
            else if (n.endsWith(".out")) outputs.put(n.substring(0,n.length()-4),r.getFileContent());
        }
        if (inputs.isEmpty() || inputs.size()>100 || !inputs.keySet().equals(outputs.keySet()))
            throw new IllegalStateException("Incomplete judge resources for problem "+problem);
        var cases = inputs.entrySet().stream().map(e -> Map.of("input",e.getValue(),"output",outputs.get(e.getKey()))).toList();
        Path runner=Path.of(script).toAbsolutePath().normalize();
        if (!Files.isRegularFile(runner)) runner=Path.of("../..").resolve(script).toAbsolutePath().normalize();
        var builder=new ProcessBuilder(node,"--max-old-space-size=384","--wasm-max-mem-pages=8192",runner.toString());
        builder.redirectError(ProcessBuilder.Redirect.INHERIT);
        var process=builder.start();
        try {
            try (var stdin=process.getOutputStream()) {
                json.writeValue(stdin,Map.of("code",code,"language",language,"timeMs",time,"memoryMb",memory,"cases",cases));
            }
            // Drain concurrently, including non-ASCII compiler diagnostics on Windows pipes.
            var output=java.util.concurrent.CompletableFuture.supplyAsync(() -> {
                try { return process.getInputStream().readNBytes(32000); }
                catch(java.io.IOException ex) { throw new java.io.UncheckedIOException(ex); }
            });
            if (!process.waitFor(75L + cases.size()*(16L+time/1000L),TimeUnit.SECONDS)) throw new IllegalStateException("Worker timeout");
            JsonNode result=json.readTree(output.get(5, TimeUnit.SECONDS));
            if(process.exitValue()!=0 || result==null || !result.has("status")) throw new IllegalStateException("Invalid judge result");
            return result;
        } finally { if (process.isAlive()) process.destroyForcibly(); }
    }
}
