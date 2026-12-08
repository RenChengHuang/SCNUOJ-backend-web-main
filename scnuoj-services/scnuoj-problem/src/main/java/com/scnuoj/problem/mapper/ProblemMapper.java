package com.scnuoj.problem.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.scnuoj.problem.model.entity.ProblemDO;
import com.scnuoj.problem.model.entity.ProblemDescrDO;
import com.scnuoj.problem.model.entity.TestExampleDO;
import org.apache.ibatis.annotations.Select;

import java.util.List;


public interface ProblemMapper extends BaseMapper<ProblemDO> {
//    void createProblem(CreateProblemReqDTO createProblemReqDTO);
    @Select("SELECT * from `scnuoj-problem`.problem where id=#{problemNum}")
    public ProblemDO selectProblemById(Integer problemNum);

    @Select("SELECT * from `scnuoj-problem`.problem_description where id=#{problemNum}")
    public ProblemDescrDO selectProblemDesceById(Integer problemNum);

    @Select("SELECT * from `scnuoj-problem`.test_example where test_example.problem_num=#{problemNum}")
    List<TestExampleDO> selectTestExampleById(Integer problemNum);
}
