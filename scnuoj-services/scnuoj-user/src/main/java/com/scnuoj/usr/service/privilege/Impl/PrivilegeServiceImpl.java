package com.scnuoj.usr.service.privilege.Impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.scnuoj.usr.dto.req.privilege.AdminPrivilegeListReqDTO;
import com.scnuoj.usr.dto.resp.privilege.AdminPrivilegeListRespDTO;
import com.scnuoj.usr.mapper.UserMapper;
import com.scnuoj.usr.model.entity.UserDO;
import com.scnuoj.usr.service.privilege.PrivilegeService;
import com.scnuoj.usr.utils.RoleUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PrivilegeServiceImpl implements PrivilegeService {

    private final UserMapper userMapper;

    @Override
    public IPage<AdminPrivilegeListRespDTO> privilegeList(AdminPrivilegeListReqDTO requestParam) {
        IPage<UserDO> resultPage = userMapper.pageUserPrivilege(requestParam);
        return resultPage.convert(each -> {
            AdminPrivilegeListRespDTO bean = BeanUtil.toBean(each, AdminPrivilegeListRespDTO.class);
            bean.setRole(RoleUtil.getRoleName(each.getRole()));
            return bean;
        });
    }
}
