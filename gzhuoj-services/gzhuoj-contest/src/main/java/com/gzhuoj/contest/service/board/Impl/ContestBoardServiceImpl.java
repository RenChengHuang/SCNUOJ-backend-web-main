package com.gzhuoj.contest.service.board.Impl;

import com.gzhuoj.contest.dto.ContestantPerformanceDTO;
import com.gzhuoj.contest.model.entity.ContestDO;
import com.gzhuoj.contest.model.pojo.PersonalProblemResults;
import com.gzhuoj.contest.service.board.ContestBoardService;
import com.gzhuoj.contest.service.contest.ContestService;
import common.biz.user.UserContext;
import common.exception.ClientException;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ContestBoardServiceImpl implements ContestBoardService {
    private final JdbcTemplate jdbc;
    private final ContestService contests;

    @Override
    @Transactional(readOnly = true)
    public List<ContestantPerformanceDTO> getContestBoard(Integer contestNum, boolean practice) {
        ContestDO contest = contestNum == null ? null : contests.getContestDO(contestNum);
        if (contest == null) throw new ClientException("比赛不存在");
        boolean admin = Set.of("1", "2").contains(UserContext.getRole());
        if (!admin && !Objects.equals(contest.getAccess(), 1)) {
            Integer member = jdbc.queryForObject("""
                    SELECT COUNT(*) FROM team WHERE contest_num=? AND team_account=? AND team_status=0
                    """, Integer.class, contestNum, UserContext.getUserId());
            if (!"3".equals(UserContext.getRole()) || member == null || member == 0)
                throw new ClientException("该榜单仅对本场参赛队伍开放");
        }
        Instant start = contest.getStartTime().toInstant();
        Instant end = contest.getEndTime().toInstant();
        Instant now = Instant.now();
        Instant cutoff = now.isBefore(end) ? now : end;
        int freeze = Objects.requireNonNullElse(contest.getFrozenMinute(), 0);
        int after = Math.max(0, Objects.requireNonNullElse(contest.getFrozenAfter(), 0));
        if (practice && !now.isBefore(end.plus(after, ChronoUnit.MINUTES))) cutoff = now;
        if (!admin && freeze > 0 && now.isBefore(end.plus(after, ChronoUnit.MINUTES))) {
            Instant lock = end.minus(freeze, ChronoUnit.MINUTES);
            if (cutoff.isAfter(lock)) cutoff = lock;
        }

        Map<String,ContestantPerformanceDTO> teams = new HashMap<>();
        jdbc.query("SELECT team_account,team_name,school,team_type FROM team WHERE contest_num=? AND team_status=0",
                rs -> {
                    String account = rs.getString("team_account");
                    teams.put(account, ContestantPerformanceDTO.builder().teamAccount(account)
                            .teamName(rs.getString("team_name")).schoolName(rs.getString("school"))
                            .teamType(rs.getInt("team_type")).runtimeMs(0L).passedProblemNum(0).penalty(0).dirt(0)
                            .problemResults(new ArrayList<>()).build());
                }, contestNum);

        // Keep attempts through the first AC, ordered deterministically when timestamps tie.
        jdbc.query("""
                WITH attempts AS (
                    SELECT s.team_account, cp.problem_letter_index, s.submit_time, s.status,s.exec_time,
                           SUM(s.status=0) OVER (PARTITION BY s.team_account,s.problem_num
                             ORDER BY s.submit_time,s.submit_id ROWS BETWEEN UNBOUNDED PRECEDING AND CURRENT ROW) AS ac
                    FROM submit s JOIN contest_problem cp
                      ON cp.contest_num=s.contest_num AND cp.problem_num=s.problem_num
                    WHERE s.contest_num=? AND s.submit_time>=? AND s.submit_time<?
                )
                SELECT team_account,problem_letter_index,
                       MIN(CASE WHEN status=0 THEN submit_time END) AS first_ac,
                       MIN(CASE WHEN status=0 THEN exec_time END) AS best_ms,
                       SUM(CASE WHEN ac=0 AND status BETWEEN 1 AND 6 THEN 1 ELSE 0 END) AS wrong_count
                FROM attempts GROUP BY team_account,problem_letter_index ORDER BY problem_letter_index
                """, rs -> {
                    ContestantPerformanceDTO team = teams.get(rs.getString("team_account"));
                    if (team == null) return;
                    Timestamp accepted = rs.getTimestamp("first_ac");
                    int wrong = rs.getInt("wrong_count");
                    long minutes = accepted == null ? 0 : ChronoUnit.MINUTES.between(start, accepted.toInstant());
                    if (accepted != null) {
                        team.setRuntimeMs(team.getRuntimeMs() + rs.getLong("best_ms"));
                        team.setPassedProblemNum(team.getPassedProblemNum() + 1);
                        team.setPenalty(team.getPenalty() + Math.toIntExact(minutes) + wrong * 20);
                        team.setDirt(team.getDirt() + wrong);
                    }
                    team.getProblemResults().add(PersonalProblemResults.builder()
                            .problemNum(String.valueOf((char) ('A' + rs.getInt("problem_letter_index"))))
                            .status(accepted != null ? 1 : wrong > 0 ? -1 : 2)
                            .latestTime(minutes).penaltyCount(wrong).build());
                }, contestNum, Timestamp.from(start), Timestamp.from(cutoff));
        List<ContestantPerformanceDTO> result = new ArrayList<>(teams.values());
        result.sort(Comparator.comparing(ContestantPerformanceDTO::getPassedProblemNum).reversed()
                .thenComparing(ContestantPerformanceDTO::getRuntimeMs)
                .thenComparing(ContestantPerformanceDTO::getPenalty)
                .thenComparing(ContestantPerformanceDTO::getTeamAccount));
        int rank = 0;
        for (int i = 0; i < result.size(); i++) {
            var row = result.get(i);
            if (i == 0 || !row.getPassedProblemNum().equals(result.get(i-1).getPassedProblemNum())
                    || !row.getRuntimeMs().equals(result.get(i-1).getRuntimeMs())
                    || !row.getPenalty().equals(result.get(i-1).getPenalty())) rank = i+1;
            row.setRank(rank);
        }
        return result;
    }
}
