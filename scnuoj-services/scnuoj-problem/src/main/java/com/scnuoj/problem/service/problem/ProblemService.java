package com.scnuoj.problem.service.problem;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.scnuacm.sdk.problem.model.dto.ProblemContentRespDTO;
import com.scnuacm.sdk.problem.model.dto.ProblemRespDTO;
import com.scnuoj.problem.dto.req.problem.CreateProblemReqDTO;
import com.scnuoj.problem.dto.req.problem.ListProblemReqDTO;
import com.scnuoj.problem.dto.req.problem.UpdateProblemReqDTO;
import com.scnuoj.problem.dto.resp.problem.ListProblemRespDTO;
import com.scnuoj.problem.model.entity.ProblemDO;
import com.scnuoj.problem.model.entity.ProblemDescrDO;

import java.util.List;

public interface ProblemService extends IService<ProblemDO> {
    void createProblem(CreateProblemReqDTO requestParam);

    IPage<ListProblemRespDTO> listProblem(ListProblemReqDTO requestParam);

    void updateProblem(UpdateProblemReqDTO requestParam);

    ProblemRespDTO queryProByNum(Integer num);

    ProblemDO selectProblemById(Integer id);

    ProblemDescrDO selectProblemDescrById(Integer problemNum);

    List<Object> selectTestExampleById(Integer problemNum);

    ProblemContentRespDTO getProblemContent(Integer problemNum);
}
