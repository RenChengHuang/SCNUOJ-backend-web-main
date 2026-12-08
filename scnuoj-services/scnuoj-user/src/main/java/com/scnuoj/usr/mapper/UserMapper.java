package com.scnuoj.usr.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.scnuoj.usr.dto.req.privilege.AdminPrivilegeListReqDTO;
import com.scnuoj.usr.model.entity.UserDO;


public interface UserMapper extends BaseMapper<UserDO> {
//    IPage<UserDO> pageUser(AdminUserListReqDTO requestParam);

    IPage<UserDO> pageUserPrivilege(AdminPrivilegeListReqDTO requestParam);
}
