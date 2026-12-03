package com.gzhuoj.contest.validator;

import com.gzhuoj.contest.dto.req.Judge.RegContestJudgeSubmitReqDTO;
import com.gzhuoj.contest.mapper.SubmitCodeMapper;
import com.gzhuoj.contest.mapper.SubmitMapper;
import com.gzhuoj.contest.model.entity.ContestDO;
import com.gzhuoj.contest.model.entity.SubmitCodeDO;
import com.gzhuoj.contest.model.entity.SubmitDO;
import com.gzhuoj.contest.service.contestProblem.ContestProblemService;
import com.gzhuoj.contest.service.regContest.RegContestService;
import common.biz.user.UserContext;
import common.exception.ClientException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.Set;
import java.util.Objects;
import java.util.Optional;

import static org.gzhuoj.common.sdk.convention.errorcode.BaseErrorCode.*;

/**
 * 操作前置校验
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PreCheckValidator {

    private final RegContestService regContestService;
    private final org.springframework.jdbc.core.JdbcTemplate jdbc;
    private final SubmitMapper submitMapper;
    private final SubmitCodeMapper submitCodeMapper;
    private final ContestProblemService contestProblemService;

    @Transactional
    public void contestPreCheckAndSave(RegContestJudgeSubmitReqDTO request, SubmitDO submit) {
        ContestDO contest = Optional.ofNullable(regContestService.getContest(request.getContestNum()))
                .orElseThrow(() -> new ClientException(CONTEST_NOT_FOUND_ERROR));
        if (!Objects.equals(contest.getContestStatus(),0) && !Set.of("1","2").contains(UserContext.getRole()))
            throw new ClientException("比赛未开放");
        if (contest.getStartTime().after(new Date())) throw new ClientException(CONTEST_NOT_START);
        int supported = "WASM".equals(submit.getJudger()) ? 3 : 31;
        if ((contest.getLanguageMask() & supported & (1 << request.getLanguage())) == 0)
            throw new ClientException("本场评测机不支持所选语言");
        String account = UserContext.getUserId();
        if (account == null || account.isBlank()) throw new ClientException("请先登录");
        if ("3".equals(UserContext.getRole())) {
            if (account.startsWith("@user:")) throw new ClientException(CONTEST_TEAM_NOT_FOUND);
        } else {
            if (!Set.of("0", "1", "2").contains(UserContext.getRole()) || !Objects.equals(contest.getAccess(), 1))
                throw new ClientException("该比赛仅接受本场队伍提交");
            if (account.length() > 128) throw new ClientException("参赛账号过长");
            String name = account;
            account = "@user:" + account;
            jdbc.update("""
                    INSERT INTO team(contest_num,team_account,team_name,team_status)
                    VALUES (?,?,?,0) ON DUPLICATE KEY UPDATE team_account=team.team_account
                    """, request.getContestNum(), account, name);
        }
        Integer active = jdbc.queryForObject("SELECT COUNT(*) FROM team WHERE contest_num=? AND team_account=? AND team_status=0",
                Integer.class, request.getContestNum(), account);
        if (!Objects.equals(active, 1)) throw new ClientException(CONTEST_TEAM_NOT_FOUND);
        if ("WASM".equals(submit.getJudger())) {
            jdbc.queryForObject("SELECT team_status FROM team WHERE contest_num=? AND team_account=? FOR UPDATE",
                    Integer.class, request.getContestNum(), account);
            Integer waiting = jdbc.queryForObject("SELECT COUNT(*) FROM submit WHERE contest_num=? AND team_account=? AND status IN (8,12) AND judger='WASM'",
                    Integer.class, request.getContestNum(), account);
            if (waiting != null && waiting >= 8) throw new ClientException("已有 8 份代码等待评测，请稍后再提交");
        }
        submit.setTeamAccount(account);
        submit.setProblemNum(contestProblemService.queryGobleNumByLetter(request.getContestNum(), request.getProblemLetterIndex()));
        submitMapper.insert(submit);
        submitCodeMapper.insert(new SubmitCodeDO(submit.getSubmitId(), request.getCode()));
    }
}
