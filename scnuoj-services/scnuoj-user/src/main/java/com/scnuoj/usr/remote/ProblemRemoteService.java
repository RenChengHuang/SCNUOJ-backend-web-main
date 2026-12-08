package com.scnuoj.usr.remote;

import com.scnuoj.usr.remote.dto.req.UpdateProblemReqDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.beans.Encoder;

@FeignClient(name = "scnuoj-problem-service",
        configuration = {ProblemRemoteService.MultipartSupportConfig.class})
public interface ProblemRemoteService {

    @PostMapping("/scnuoj/problem/update")
    void updateProblem(@RequestBody UpdateProblemReqDTO requestParam);

    class MultipartSupportConfig {
        @Bean
        @Primary
        @Scope("prototype")
        public Encoder feignFormEncoder() {
            return new Encoder();
        }
    }
}
