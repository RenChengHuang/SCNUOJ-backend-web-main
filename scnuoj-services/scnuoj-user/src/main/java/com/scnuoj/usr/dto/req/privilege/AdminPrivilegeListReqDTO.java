package com.scnuoj.usr.dto.req.privilege;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.scnuoj.usr.model.entity.UserDO;
import lombok.Data;

@Data
public class AdminPrivilegeListReqDTO extends Page<UserDO> {
    private String search;
}
