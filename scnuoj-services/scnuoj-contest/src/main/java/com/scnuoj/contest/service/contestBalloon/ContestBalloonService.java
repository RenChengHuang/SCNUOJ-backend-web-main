package com.scnuoj.contest.service.contestBalloon;

import com.baomidou.mybatisplus.extension.service.IService;
import com.scnuoj.contest.dto.req.contestBalloon.ContestBalloonChangeStReqDTO;
import com.scnuoj.contest.dto.req.contestBalloon.ContestBalloonQueueReqDTO;
import com.scnuoj.contest.dto.resp.contestBalloon.ContestBalloonQueueRespDTO;
import com.scnuoj.contest.model.entity.ContestBalloonDO;

import java.util.List;

public interface ContestBalloonService extends IService<ContestBalloonDO> {
    List<ContestBalloonQueueRespDTO> queue(ContestBalloonQueueReqDTO requestParam);

    void status(ContestBalloonChangeStReqDTO requestParam);
}
