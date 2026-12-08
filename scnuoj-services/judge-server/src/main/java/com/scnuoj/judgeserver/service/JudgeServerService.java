package com.scnuoj.judgeserver.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.scnuoj.judgeserver.model.entity.JudgeServerDO;
import com.scnuoj.judgeserver.model.entity.SubmitDO;

import java.util.HashMap;

public interface JudgeServerService extends IService<JudgeServerDO> {
    HashMap<String, Object> getJudgeServerInfo();

    void judge(SubmitDO submitDO);
}
