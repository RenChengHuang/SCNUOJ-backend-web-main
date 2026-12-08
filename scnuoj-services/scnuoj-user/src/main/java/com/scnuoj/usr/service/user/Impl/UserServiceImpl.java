package com.scnuoj.usr.service.user.Impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.scnuoj.usr.config.JwtProperties;
import com.scnuoj.usr.dto.req.user.UserInfoUpdateReqDTO;
import com.scnuoj.usr.dto.req.user.RegisterRequest;
import com.scnuoj.usr.dto.req.user.UserLoginReqDTO;
import com.scnuoj.usr.dto.resp.user.UserInfoRespDTO;
import com.scnuoj.usr.dto.resp.user.UserInfoUpdateRespDTO;
import com.scnuoj.usr.dto.resp.user.UserLoginRespDTO;
import com.scnuoj.usr.model.entity.UserDO;
import com.scnuoj.usr.mapper.UserMapper;
import com.scnuoj.usr.service.user.UserService;
import com.scnuoj.usr.utils.JwtTool;
import common.exception.ClientException;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Objects;
import org.springframework.dao.DuplicateKeyException;
import com.scnuoj.usr.utils.UserPasswords;

import static org.scnuoj.common.sdk.convention.errorcode.BaseErrorCode.USER_ACCOUNT_VERIFY_ERROR;
import static org.scnuoj.common.sdk.convention.errorcode.BaseErrorCode.USER_PASSWORD_VERIFY_ERROR;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, UserDO> implements UserService {
    private final StringRedisTemplate stringRedisTemplate;
    private final JwtTool jwtTool;
    private final JwtProperties jwtProperties;

    @Override
    public void register(RegisterRequest request) {
        String account = StrUtil.trim(request.userAccount());
        String name = StrUtil.trim(request.username());
        if (account == null || !account.matches("[A-Za-z0-9_]{4,32}"))
            throw new ClientException("账号需为 4 至 32 位字母、数字或下划线");
        if (name == null || name.isBlank() || name.length() > 40)
            throw new ClientException("昵称需为 1 至 40 个字符");
        UserDO user = UserDO.builder().userAccount(account).username(name)
                .password(UserPasswords.encode(request.password())).role(0).deleteFlag(0).build();
        try {
            baseMapper.insert(user);
        } catch (DuplicateKeyException duplicate) {
            throw new ClientException("该账号已被使用");
        }
    }

    @Override
    public UserLoginRespDTO login(UserLoginReqDTO requestParam, HttpServletResponse response) {
        // TODO 覆盖更多的场景，用户名不存在。等等情形
        LambdaQueryWrapper<UserDO> queryWrapper = Wrappers.lambdaQuery(UserDO.class)
                .eq(UserDO::getUserAccount, requestParam.getUserAccount())
                .eq(UserDO::getDeleteFlag, 0);
        UserDO userDO = baseMapper.selectOne(queryWrapper);
        if (userDO == null) {
            throw new ClientException(USER_ACCOUNT_VERIFY_ERROR);
        }
        if(!UserPasswords.matches(requestParam.getPassword(), userDO.getPassword())){
            throw new ClientException(USER_PASSWORD_VERIFY_ERROR);

        }

        Integer role = userDO.getRole() == null ? 0 : userDO.getRole();
        String token = jwtTool.createToken(userDO.getUserAccount(), role, jwtProperties.getTokenTTL());
        response.addHeader("token", token);
        return new UserLoginRespDTO(userDO.getUserAccount(), userDO.getUsername());
    }

    @Override
    public UserInfoUpdateRespDTO updateInfo(UserInfoUpdateReqDTO requestParam) {
        LambdaQueryWrapper<UserDO> queryWrapper = Wrappers.lambdaQuery(UserDO.class)
                .eq(UserDO::getUserAccount, requestParam.getUserAccount())
                .eq(UserDO::getDeleteFlag, 0);
        UserDO userDO = baseMapper.selectOne(queryWrapper);
        if (userDO == null) {
            throw new ClientException("用户不存在");
        }
        if (StrUtil.isEmpty(requestParam.getPassword())) {
            throw new ClientException("密码不能为空");
        }
        if (!UserPasswords.matches(requestParam.getPassword(), userDO.getPassword())) {
            throw new ClientException("密码错误");
        }

        userDO.setEmail(!StrUtil.isEmpty(requestParam.getEmail()) ? requestParam.getEmail() : userDO.getEmail());
        userDO.setOrganization(!StrUtil.isEmpty(requestParam.getOrganization()) ? requestParam.getOrganization() : userDO.getOrganization());
        userDO.setUsername(!StrUtil.isEmpty(requestParam.getUsername()) ? requestParam.getUsername() : userDO.getUsername());
        if (!StrUtil.isEmpty(requestParam.getNewPassword())) {
            if (!Objects.equals(requestParam.getNewPassword(), requestParam.getVerifyNewPassword())) {
                throw new ClientException("两次密码不一致");
            }
            userDO.setPassword(UserPasswords.encode(requestParam.getNewPassword()));
        }
        LambdaUpdateWrapper<UserDO> updateWrapper = Wrappers.lambdaUpdate(UserDO.class)
                .eq(UserDO::getUserAccount, requestParam.getUserAccount())
                .eq(UserDO::getDeleteFlag, 0);
        baseMapper.update(userDO, updateWrapper);
        return new UserInfoUpdateRespDTO(requestParam.getUserAccount());
    }

    @Override
    public UserInfoRespDTO userInfo(String userAccount) {
        LambdaQueryWrapper<UserDO> queryWrapper = Wrappers.lambdaQuery(UserDO.class)
                .eq(UserDO::getUserAccount, userAccount)
                .eq(UserDO::getDeleteFlag, 0);
        UserDO userDO = baseMapper.selectOne(queryWrapper);
        if(userDO == null){
            throw new ClientException("用户不存在");
        }
        return BeanUtil.toBean(userDO, UserInfoRespDTO.class);
    }

    public static void main(String[] args) {

    }
}
