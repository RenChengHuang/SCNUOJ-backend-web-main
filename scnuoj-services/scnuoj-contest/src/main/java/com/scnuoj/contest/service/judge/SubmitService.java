package com.scnuoj.contest.service.judge;

import com.baomidou.mybatisplus.extension.service.IService;
import com.scnuoj.contest.model.entity.SubmitDO;
import com.scnuacm.sdk.contest.model.dto.SubmitRemoteDTO;

public interface SubmitService extends IService<SubmitDO> {
    /**
     * 根据submitId 查询提交对象实体
     */
    SubmitDO getSubmitDO(Integer submitId);

    /**
     * 根据id更新 SubmitDO
     */
    boolean updateSubmitDO(SubmitRemoteDTO requestParam);

    String getCode(Integer submitId);
}
