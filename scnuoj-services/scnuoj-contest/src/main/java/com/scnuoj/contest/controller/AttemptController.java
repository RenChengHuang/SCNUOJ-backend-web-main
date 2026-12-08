package com.scnuoj.contest.controller;

import com.scnuoj.contest.service.contest.ContestService;
import com.scnuoj.contest.model.entity.ContestDO;
import common.biz.user.UserContext;
import common.exception.ClientException;
import lombok.RequiredArgsConstructor;
import org.scnuoj.common.sdk.convention.result.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/scnuoj-contest")
public class AttemptController {
    private final JdbcTemplate jdbc;
    private final ContestService contests;
    private static final String COLUMNS = """
            SELECT s.submit_id AS id,s.team_account AS account,COALESCE(t.team_name,s.team_account) AS name,
                   cp.problem_letter_index AS problem,s.status,s.exec_time AS ms,s.memory,s.language,
                   DATE_FORMAT(s.submit_time,'%Y-%m-%d %H:%i:%s') AS submitted
            FROM submit s JOIN contest_problem cp ON cp.problem_num=s.problem_num AND cp.contest_num=s.contest_num
            LEFT JOIN team t ON t.contest_num=s.contest_num AND t.team_account=s.team_account
            WHERE s.contest_num=?
            """;

    private record Access(String owner, boolean reveal) {}
    private Access access(int num) {
        ContestDO c=contests.getContestDO(num);
        String role=UserContext.getRole(), id=UserContext.getUserId();
        if (c==null || id==null || id.isBlank()) throw new ClientException("请登录并选择有效比赛");
        boolean admin=Set.of("1","2").contains(role);
        if (!admin && !Objects.equals(c.getAccess(),1)) {
            if (!"3".equals(role) || !Objects.equals(1,jdbc.queryForObject(
                    "SELECT COUNT(*) FROM team WHERE contest_num=? AND team_account=? AND team_status=0",
                    Integer.class,num,id))) throw new ClientException("仅对本场参赛队伍开放");
        }
        var revealAt=c.getEndTime().toInstant().plus(Math.max(0,Objects.requireNonNullElse(c.getFrozenAfter(),0)),ChronoUnit.MINUTES);
        return new Access("3".equals(role)?id:"@user:"+id, admin || !Instant.now().isBefore(revealAt));
    }

    @GetMapping("/attempts")
    public Result<?> list(@RequestParam int contestNum,@RequestParam(required=false) String account,
                          @RequestParam(required=false) Integer before, @RequestParam(required=false) Integer problem,
                          @RequestParam(required=false) Integer status, @RequestParam(required=false) String school,
                          @RequestParam(required=false) String team) {
        Access access=access(contestNum);
        String sql=COLUMNS;
        List<Object> args=new ArrayList<>(List.of(contestNum));
        if (!access.reveal()) {
            sql+=" AND s.team_account=?";
            args.add(access.owner());
        }
        if (account!=null && !account.isBlank()) {sql+=" AND s.team_account=?"; args.add(account);}
        if (problem!=null) {sql+=" AND cp.problem_letter_index=?"; args.add(problem);}
        if (status!=null) {sql+=" AND s.status=?"; args.add(status);}
        if (school!=null && !school.isBlank()) {sql+=" AND LOCATE(?,t.school)>0";args.add(school);}
        if (team!=null && !team.isBlank()) {sql+=" AND (LOCATE(?,t.team_name)>0 OR LOCATE(?,s.team_account)>0)";args.add(team);args.add(team);}
        if (before!=null) {sql+=" AND s.submit_id<?";args.add(before);}
        return Results.success(Map.of("publicSources",access.reveal(),"items",
                jdbc.queryForList(sql+" ORDER BY s.submit_id DESC LIMIT 30",args.toArray())));
    }
    @GetMapping("/attempt")
    public Result<?> detail(@RequestParam int contestNum,@RequestParam int id) {
        Access access=access(contestNum);
        var rows=jdbc.queryForList(COLUMNS+" AND s.submit_id=?",contestNum,id);
        if(rows.isEmpty()) throw new ClientException("该比赛中没有这条提交");
        var row=rows.get(0);
        if(!access.reveal() && !access.owner().equals(row.get("account"))) throw new ClientException("赛后解榜时公开其他选手的源代码");
        row.put("code",jdbc.queryForObject("SELECT code FROM submit_code WHERE submit_id=?",String.class,id));
        var local=jdbc.queryForObject("SELECT judger FROM submit WHERE submit_id=?",String.class,id);
        if("WASM".equals(local) && !Set.of(8,12).contains(((Number)row.get("status")).intValue())) {
            row.put("diagnostic",jdbc.queryForObject("SELECT diagnostic FROM wasm_verdict WHERE submit_id=?",String.class,id));
        }
        return Results.success(row);
    }
}
