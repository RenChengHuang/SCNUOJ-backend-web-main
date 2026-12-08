package com.scnuoj.contest.service.contest;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.scnuoj.contest.dto.ContestDTO;
import com.scnuoj.contest.dto.req.contest.ContestAllReqDTO;
import com.scnuoj.contest.dto.req.contest.ContestReqDTO;
import com.scnuoj.contest.dto.req.contest.ContestStatusReqDTO;
import com.scnuoj.contest.dto.resp.contest.ContestAllRespDTO;
import com.scnuoj.contest.dto.resp.contest.PrintProblemRespDTO;
import com.scnuoj.contest.model.entity.ContestDO;
import com.scnuoj.contest.model.entity.SubmitDO;
import com.scnuoj.contest.model.entity.TeamDO;

import java.util.List;

public interface ContestService extends IService<ContestDO> {
    void update(ContestReqDTO requestParam);

    void createContest(ContestReqDTO requestParam);

    ContestDO getContestDO(Integer num);

    void changeStatus(ContestStatusReqDTO requestParam);

    List<SubmitDO> submitData(Integer contestNum);

    List<TeamDO> teamData(Integer contestNum);

    PrintProblemRespDTO printProblem(Integer contestNum);


    IPage<ContestAllRespDTO> contestsView(ContestAllReqDTO requestParam);

    ContestDTO getBasicInfoForContestProblemView(Integer contestNum);
}
