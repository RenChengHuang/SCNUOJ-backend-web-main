package com.scnuoj.usr.service.user;

import com.baomidou.mybatisplus.extension.service.IService;
import com.scnuoj.usr.dto.req.user.UserInfoUpdateReqDTO;
import com.scnuoj.usr.dto.req.user.RegisterRequest;
import com.scnuoj.usr.dto.req.user.UserLoginReqDTO;
import com.scnuoj.usr.dto.resp.user.UserInfoRespDTO;
import com.scnuoj.usr.dto.resp.user.UserInfoUpdateRespDTO;
import com.scnuoj.usr.dto.resp.user.UserLoginRespDTO;
import com.scnuoj.usr.model.entity.UserDO;
import jakarta.servlet.http.HttpServletResponse;


public interface UserService extends IService<UserDO> {
    void register(RegisterRequest request);

    UserLoginRespDTO login(UserLoginReqDTO requestParam,  HttpServletResponse response);

    UserInfoUpdateRespDTO updateInfo(UserInfoUpdateReqDTO requestParam);

    UserInfoRespDTO userInfo(String userAccount);
}
