package com.scnuoj.contest.dto.resp.contest;

import com.scnuacm.sdk.problem.model.dto.ProblemPrintDTO;
import com.scnuoj.contest.model.entity.ContestDO;
import lombok.Data;

import java.util.List;


@Data
public class PrintProblemRespDTO {
    ContestDO contest;
    List<ProblemPrintDTO> problems;
}
