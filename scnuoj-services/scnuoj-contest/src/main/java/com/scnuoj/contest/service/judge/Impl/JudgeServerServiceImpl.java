package com.scnuoj.contest.service.judge.Impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.scnuoj.contest.mapper.JudgeServerMapper;
import com.scnuoj.contest.model.entity.JudgeServerDO;
import com.scnuoj.contest.service.judge.JudgeServerService;
import org.springframework.stereotype.Service;

@Service
public class JudgeServerServiceImpl extends ServiceImpl<JudgeServerMapper, JudgeServerDO> implements JudgeServerService {
}
