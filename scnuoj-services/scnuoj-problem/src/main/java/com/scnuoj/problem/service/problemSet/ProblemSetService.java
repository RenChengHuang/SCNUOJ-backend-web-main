package com.scnuoj.problem.service.problemSet;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.scnuoj.problem.dto.req.problemSet.ProblemSetRequestDTO;
import com.scnuoj.problem.dto.resp.problemSet.ProblemSetResponseDTO;

public interface ProblemSetService {
    IPage<ProblemSetResponseDTO> all(ProblemSetRequestDTO requestParam);
}
