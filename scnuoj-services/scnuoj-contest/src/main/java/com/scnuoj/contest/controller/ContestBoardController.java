package com.scnuoj.contest.controller;


import com.scnuoj.contest.dto.ContestantPerformanceDTO;
import com.scnuoj.contest.dto.req.board.BoardViewReq;
import com.scnuoj.contest.model.pojo.PersonalScore;
import com.scnuoj.contest.service.board.ContestBoardService;
import lombok.RequiredArgsConstructor;
import org.scnuoj.common.sdk.convention.result.Result;
import org.scnuoj.common.sdk.convention.result.Results;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/scnuoj-contest/board")
public class ContestBoardController {

    private final ContestBoardService contestBoardService;

    @PostMapping("/show")
    public Result<List<ContestantPerformanceDTO>> boardViewWithLimit(@RequestBody BoardViewReq boardViewReq) {
        return Results.success(contestBoardService.getContestBoard(boardViewReq.getContestNum(), boardViewReq.isPractice()));
    }
    private final com.scnuoj.contest.service.board.BoardEvents events;

    @org.springframework.web.bind.annotation.GetMapping(value="/events", produces="text/event-stream")
    public org.springframework.web.servlet.mvc.method.annotation.SseEmitter subscribe(@org.springframework.web.bind.annotation.RequestParam Integer contestNum) {
        contestBoardService.getContestBoard(contestNum, false);
        return events.open(contestNum);
    }
}
