package com.scnuoj.contest.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.scnuoj.contest.dto.req.regContest.RegContestSubmissionsReqDTO;
import com.scnuoj.contest.dto.resp.regContest.RegContestSubmissionRespDTO;
import org.apache.ibatis.annotations.Param;

public interface RegContestMapper {
    IPage<RegContestSubmissionRespDTO> querySubmissions(Page<RegContestSubmissionRespDTO> page, @Param("request") RegContestSubmissionsReqDTO request);
}
