package com.scnuoj.problem.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.scnuoj.problem.dto.req.problemSet.ProblemSetRequestDTO;
import com.scnuoj.problem.dto.resp.problemSet.ProblemSetResponseDTO;
import com.scnuoj.problem.service.problemSet.ProblemSetService;
import org.scnuoj.common.sdk.convention.result.Result;
import org.scnuoj.common.sdk.convention.result.Results;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/scnuoj-problem/problemset")
public class ProblemSetController {
    private final ProblemSetService problemSetService;
    @GetMapping("")
    public Result<IPage<ProblemSetResponseDTO>> all(ProblemSetRequestDTO requestParam){
        return Results.success(problemSetService.all(requestParam));
    }
}
