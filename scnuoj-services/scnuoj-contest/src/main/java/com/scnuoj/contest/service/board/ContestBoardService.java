package com.scnuoj.contest.service.board;

import ch.qos.logback.core.rolling.helper.IntegerTokenConverter;
import com.scnuoj.contest.dto.ContestantPerformanceDTO;
import com.scnuoj.contest.model.pojo.Board;
import com.scnuoj.contest.model.pojo.PersonalScore;
import org.scnuoj.common.sdk.convention.result.Result;

import java.util.List;

public interface ContestBoardService {
    List<ContestantPerformanceDTO> getContestBoard(Integer contestNum, boolean practice);
}
