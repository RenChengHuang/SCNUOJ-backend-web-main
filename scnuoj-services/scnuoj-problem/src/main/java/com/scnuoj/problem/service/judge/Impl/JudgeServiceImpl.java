package com.scnuoj.problem.service.judge.Impl;

import com.scnuoj.problem.dto.req.judge.ListJudgeDataReqDTO;
import com.scnuoj.problem.mapper.ProblemMapper;
import com.scnuoj.problem.service.judge.JudgeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class JudgeServiceImpl implements JudgeService {
    private final ProblemMapper problemMapper;

    @Override
    public void judgeDataManager(ListJudgeDataReqDTO requestParam) {

    }

}
