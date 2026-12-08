package com.scnuoj.usr.service.admin;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.scnuoj.usr.dto.req.admin.AdminChangeStatusReqDTO;
import com.scnuoj.usr.dto.req.admin.AdminFileManagerReqDTO;
import com.scnuoj.usr.dto.req.admin.AdminUserGenReqDTO;
import com.scnuoj.usr.dto.req.admin.AdminUserListReqDTO;
import com.scnuoj.usr.dto.resp.admin.AdminUserGenRespDTO;
import com.scnuoj.usr.dto.resp.admin.AdminUserListRespDTO;
import com.scnuoj.usr.model.entity.UserDO;

import java.util.List;

public interface AdminService extends IService<UserDO> {

    IPage<AdminUserListRespDTO> userManagerList(AdminUserListReqDTO requestParam);

    void deleteUser(String userAccount);

    List<AdminUserGenRespDTO> userGen(AdminUserGenReqDTO requestParam);

    void changeStatus(AdminChangeStatusReqDTO requestParam);

    Void fileManager(AdminFileManagerReqDTO requestParam);
}
