package com.gzhuoj.contest.service.judge.Impl;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.gzhuoj.contest.dto.req.Judge.RegContestJudgeSubmitReqDTO;
import com.gzhuoj.contest.judge.JudgeDispatcher;
import com.gzhuoj.contest.mapper.SubmitMapper;
import com.gzhuoj.contest.model.entity.SubmitDO;
import com.gzhuoj.contest.service.judge.JudgeService;
import com.gzhuoj.contest.service.regContest.RegContestService;
import com.gzhuoj.contest.validator.JudgeValidator;
import com.gzhuoj.contest.validator.PreCheckValidator;
import common.enums.SubmissionStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
@RequiredArgsConstructor
public class JudgeServiceImpl implements JudgeService {
    @org.springframework.beans.factory.annotation.Value("${gzhuoj.wasm.enabled:false}")
    private boolean wasm;
    private final com.gzhuoj.contest.service.board.BoardEvents events;
    private final JudgeValidator judgeValidator;
    private final PreCheckValidator preCheckValidator;
    private final JudgeDispatcher judgeDispatcher;
    private final SubmitMapper submitMapper;
    @Override
    public Integer submit(RegContestJudgeSubmitReqDTO requestParam) {
        // 先判断提交的代码是否符合规范
        judgeValidator.submitArgChecker(requestParam);
        SubmitDO submitDO = SubmitDO.builder()
                .contestNum(requestParam.getContestNum())
                .judger(wasm ? "WASM" : "LOCAL")
                .language(requestParam.getLanguage())
                .codeSize(requestParam.getCode().getBytes().length)
                // 进入pending状态
                .status(SubmissionStatus.PENDING.getCode())
                .submitTime(new Date())
                .build();
        // 先将提交放入数据库，防止丢失数据
        preCheckValidator.contestPreCheckAndSave(requestParam, submitDO);

        // 将submit放入到评测队列中待下一步处理
        if (!wasm) judgeDispatcher.sendTask(submitDO.getSubmitId(), submitDO.getProblemNum());
        events.changed(submitDO.getContestNum());
        return submitDO.getSubmitId();
    }

    @Override
    public SubmitDO getSubmitDO(Integer submitId) {
        LambdaQueryWrapper<SubmitDO> queryWrapper = Wrappers.lambdaQuery(SubmitDO.class)
                .eq(SubmitDO::getSubmitId, submitId);
        return submitMapper.selectOne(queryWrapper);
    }
}
