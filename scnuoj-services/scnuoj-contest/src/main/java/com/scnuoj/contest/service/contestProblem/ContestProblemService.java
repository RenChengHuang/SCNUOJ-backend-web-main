package com.scnuoj.contest.service.contestProblem;

import com.baomidou.mybatisplus.extension.service.IService;

import com.scnuacm.sdk.problem.model.dto.ProblemContentRespDTO;
import com.scnuoj.contest.dto.req.contestProblem.ContestResultReqDTO;
import com.scnuoj.contest.dto.resp.contestProblem.ContestResultRespDTO;
import com.scnuoj.contest.model.entity.ContestProblemDO;
import com.scnuoj.contest.model.pojo.ContestProblemCalculation;


import java.util.List;

public interface ContestProblemService extends IService<ContestProblemDO> {
    List<ContestProblemDO> getAllProblem(Integer contestNum);

    List<ContestProblemCalculation> getContestProblemsResult(ContestResultReqDTO contestResultReqDTO);

    ContestResultRespDTO getResult(Integer ContestNum);

    ProblemContentRespDTO getContestProblem(Integer contestNum, Integer problemNumInContest);

    List<ContestProblemCalculation> getContestProblemCalculation(ContestResultReqDTO contestResultReqDTO);

    Integer queryGobleNumByLetter(Integer contestNum, Integer problemLetterIndex);
}
