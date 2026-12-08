package com.scnuoj.usr.service.privilege;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.scnuoj.usr.dto.req.privilege.AdminPrivilegeListReqDTO;
import com.scnuoj.usr.dto.resp.privilege.AdminPrivilegeListRespDTO;

public interface PrivilegeService {
    IPage<AdminPrivilegeListRespDTO> privilegeList(AdminPrivilegeListReqDTO requestParam);
}
