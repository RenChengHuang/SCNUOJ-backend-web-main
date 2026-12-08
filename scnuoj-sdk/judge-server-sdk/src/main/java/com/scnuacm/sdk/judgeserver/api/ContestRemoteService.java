package com.scnuacm.sdk.judgeserver.api;

import com.scnuacm.sdk.judgeserver.model.dto.req.SubmitRemoteDTO;
import org.scnuoj.common.sdk.convention.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.beans.Encoder;
@FeignClient(name = "scnuoj-contest-service",
        configuration = {ContestRemoteService.MultipartSupportConfig.class})
public interface ContestRemoteService {

    @PutMapping("/api/scnuoj-contest/submit")
    Result<Boolean> submitUpdate(@RequestBody SubmitRemoteDTO requestParam);

    @GetMapping("/api/scnuoj-contest/code")
    Result<String> getCode(@RequestParam("submitId") Integer submitId);

    class MultipartSupportConfig {
        @Bean
        @Primary
        @Scope("prototype")
        public Encoder feignFormEncoder() {
            return new Encoder();
        }
    }
}
