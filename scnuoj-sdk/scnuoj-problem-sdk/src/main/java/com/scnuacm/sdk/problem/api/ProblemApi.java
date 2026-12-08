package com.scnuacm.sdk.problem.api;

import com.scnuacm.sdk.problem.model.dto.*;
import org.scnuoj.common.sdk.convention.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.*;

import java.beans.Encoder;
import java.util.List;

@FeignClient(name = "scnuoj-problem-service",
        configuration = {ProblemApi.MultipartSupportConfig.class})
public interface ProblemApi {
    @GetMapping("/api/scnuoj-problem/problem/query")
    Result<ProblemRespDTO> queryProByNum(@RequestParam("problemNum") Integer problemNum);

    @GetMapping("/api/scnuoj-problem/problem/selectProblemById")
    ProblemPrintDTO selectProblemById(@RequestParam("problemNum") Integer problemNum);

    @PostMapping("/api/scnuoj-problem/problem/get/contents")
    Result<ProblemContentRespDTO> getProblemContent(@RequestBody ProblemReqDTO problemReqDTO);


    @GetMapping("/api/scnuoj-problem/judge/testcase/upload")
    Result<List<ProblemJudgeResourcesRespDTO>> upload(@RequestParam("problemNum") Integer problemNum);

    class MultipartSupportConfig {
        @Bean
        @Primary
        @Scope("prototype")
        public Encoder feignFormEncoder() {
            return new Encoder();
        }
    }
}
