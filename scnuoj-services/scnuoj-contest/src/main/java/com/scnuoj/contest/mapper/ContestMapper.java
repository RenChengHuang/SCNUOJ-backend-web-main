package com.scnuoj.contest.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.scnuoj.contest.model.entity.ContestDO;
import com.scnuoj.contest.model.entity.SubmitDO;
import com.scnuoj.contest.model.entity.TeamDO;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface ContestMapper extends BaseMapper<ContestDO> {
    @Select("SELECT * from contest where contest_num=#{contestNum}")
    ContestDO selectByContestNum(Integer contestNum);

    @Select("SELECT * from submit")
    List<SubmitDO> sumbitSelectByContestNum(Integer contestNum);

    @Select("SELECT * from team")
    List<TeamDO> teamSelectByContestNum(Integer contestNum);
}
