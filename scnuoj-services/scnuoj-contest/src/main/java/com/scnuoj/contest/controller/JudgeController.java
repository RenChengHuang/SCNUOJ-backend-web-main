package com.scnuoj.contest.controller;

import com.scnuoj.contest.dto.req.Judge.RegContestJudgeSubmitReqDTO;
import com.scnuacm.sdk.contest.model.dto.SubmitRemoteDTO;
import com.scnuoj.contest.service.judge.JudgeService;
import com.scnuoj.contest.service.judge.SubmitService;
import org.scnuoj.common.sdk.convention.result.Result;
import org.scnuoj.common.sdk.convention.result.Results;
import lombok.RequiredArgsConstructor;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.web.bind.annotation.*;

import static org.scnuoj.common.sdk.convention.errorcode.BaseErrorCode.JUDGE_SUBMIT_ERROR;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/scnuoj-contest")
public class JudgeController {
    private final JudgeService judgeService;
    private final SubmitService submitService;
    private final DiscoveryClient discoveryClient;
    /**
     * 提交代码 -- 链路起点
     */
    @PostMapping("/submit")
    public Result<Integer> submit(@RequestBody RegContestJudgeSubmitReqDTO requestParam){
        return Results.success(judgeService.submit(requestParam));
    }

    /**
     * submitDO更新 用于远程调用
     */
    @PutMapping("/submit")
    public Result<Boolean> submitUpdate(@RequestBody SubmitRemoteDTO requestParam){
        return Results.success(submitService.updateSubmitDO(requestParam));
    }

    @GetMapping("/code")
    public Result<String> getCode(Integer submitId){
        return Results.success(submitService.getCode(submitId));
    }
}
