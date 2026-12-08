package com.scnuoj.problem.dto.req.problemSet;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.scnuoj.problem.model.entity.ProblemDO;
import lombok.Data;

@Data
public class ProblemSetRequestDTO extends Page<ProblemDO> {
    /**
     * 关键字
     */
    private String search;

    /**
     * 排序
     */
    private String order;


}
