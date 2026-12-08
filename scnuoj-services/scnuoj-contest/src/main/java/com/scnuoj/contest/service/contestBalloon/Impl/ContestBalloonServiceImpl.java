package com.scnuoj.contest.service.contestBalloon.Impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.scnuoj.contest.dto.req.contestBalloon.ContestBalloonChangeStReqDTO;
import com.scnuoj.contest.dto.req.contestBalloon.ContestBalloonQueueReqDTO;
import com.scnuoj.contest.dto.resp.contestBalloon.ContestBalloonQueueRespDTO;
import com.scnuoj.contest.mapper.ContestBalloonMapper;
import com.scnuoj.contest.model.entity.ContestBalloonDO;
import com.scnuoj.contest.model.entity.ContestDO;
import com.scnuoj.contest.model.entity.ContestProblemDO;
import com.scnuoj.contest.service.contestBalloon.ContestBalloonService;
import com.scnuoj.contest.service.contestProblem.ContestProblemService;
import com.scnuoj.contest.service.contest.ContestService;
import common.exception.ClientException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.scnuoj.common.sdk.convention.errorcode.BaseErrorCode.CONTEST_NOT_FOUND_ERROR;

@Service
@RequiredArgsConstructor
public class ContestBalloonServiceImpl extends ServiceImpl<ContestBalloonMapper, ContestBalloonDO> implements ContestBalloonService {
    private final ContestService contestService;
    private final ContestProblemService contestProblemService;
    @Override
    public List<ContestBalloonQueueRespDTO> queue(ContestBalloonQueueReqDTO requestParam) {
        ContestDO contestDO = contestService.getContestDO(requestParam.getContestNum());
        if(contestDO == null){
            throw new ClientException(CONTEST_NOT_FOUND_ERROR);
        }
        Map<Integer, Integer> map = contestProblemService
                .getAllProblem(requestParam.getContestNum())
                .stream()
                .collect(Collectors.toMap(ContestProblemDO::getProblemNum, ContestProblemDO::getProblemLetterIndex));

        LambdaQueryWrapper<ContestBalloonDO> queryWrapper = Wrappers.lambdaQuery(ContestBalloonDO.class)
                .eq(ContestBalloonDO::getContestNum, requestParam.getContestNum())
                .eq(ContestBalloonDO::getRoom, requestParam.getRoom());
        List<ContestBalloonDO> contestBalloonDOS = baseMapper.selectList(queryWrapper);

        return contestBalloonDOS.stream()
                .map(each -> BeanUtil.toBean(each, ContestBalloonQueueRespDTO.class))
                .peek(each -> each.setProblemLetterIndex(map.get(each.getProblemNum())))
                .sorted(Comparator.comparing(ContestBalloonQueueRespDTO::getAcTime))
                .collect(Collectors.toList());
    }

    @Override
    public void status(ContestBalloonChangeStReqDTO requestParam) {
        LambdaUpdateWrapper<ContestBalloonDO> updateWrapper = Wrappers.lambdaUpdate(ContestBalloonDO.class)
                .eq(ContestBalloonDO::getContestNum, requestParam.getContestNum())
                .eq(ContestBalloonDO::getProblemNum, requestParam.getProblemNum())
                .eq(ContestBalloonDO::getTeamAccount, requestParam.getTeamAccount());
        ContestBalloonDO contestBalloonDO = new ContestBalloonDO();
        contestBalloonDO.setBst(requestParam.getBst());
        baseMapper.update(contestBalloonDO, updateWrapper);
    }
}
