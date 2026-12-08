package com.scnuoj.contest.service.regContest;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.scnuacm.sdk.contest.model.dto.ContestProblemDTO;
import com.scnuoj.contest.dto.req.contest.ContestUpdateInfoPushReqDTO;
import com.scnuoj.contest.dto.req.regContest.*;
import com.scnuoj.contest.dto.resp.regContest.*;
import com.scnuoj.contest.model.entity.ContestDO;
import com.scnuoj.contest.model.pojo.ContestProblemCalculation;
import jakarta.servlet.http.HttpServletResponse;
import org.scnuoj.common.sdk.model.pojo.Options;

import java.util.ArrayList;
import java.util.List;

public interface RegContestService {
    List<RegContestGenTeamRespDTO> genTeam(RegContestGenTeamReqDTO requestParam);

    RegContestLoginRespDTO login(RegContestLoginReqDTO requestParam, HttpServletResponse response);

    void logout(RegContestLogoutReqDTO requestParam);

    void deleteTeam(RegContestDelTeamReqDTO requestParam);

    void updateTeam(RegContestUpdateTeamReqDTO requestParam);

    RegContestTeamInfoRespDTO teamInfo(RegContestTeamInfoReqDTO requestParam);

    IPage<RegContestSubmissionRespDTO> getSubmissions(RegContestSubmissionsReqDTO requestParam);

    ContestWaitRespDTO waitTime(ContestWaitReqDTO requestParam);

    List<RegContestProblemRespDTO> getContestProblemSetView(RegContestProSetReqDTO requestParam);


    List<RegContestProblemRespDTO> getRegProblemSet(Integer contestNum);

    // TODO 写入缓存
    // TODO 总结一套完整的序列化配置方案，防止出现不同的配置情况。
    ArrayList<RegContestProblemRespDTO> getRegProblemSetByRedis(Integer contestNum);

    ContestDO getContest(Integer contestNum);

    ContestSeatRespDTO contestSeat(Integer contestNum, ContestSeatReqDTO reqDTO);

    Options<String, Integer> getLanguageOptions(Integer contestNum);

    Options<String, Integer> getProblemOptions(Integer contestNum);

    void pushContestUpdate(ContestUpdateInfoPushReqDTO requestParam);

    void notifiToAll(RegContestNotifiReqDTO requestParam);

    ContestProblemCalculation getContestProBasicCacl(ContestProblemDTO requestParam);
}
