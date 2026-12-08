package com.scnuoj.problem.service.judge;

import com.scnuoj.problem.dto.req.judge.ListJudgeDataReqDTO;


public interface JudgeService {
    void judgeDataManager(ListJudgeDataReqDTO requestParam);
}
