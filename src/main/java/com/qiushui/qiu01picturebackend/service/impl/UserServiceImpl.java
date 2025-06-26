package com.qiushui.qiu01picturebackend.service.impl;

import cn.hutool.core.util.ObjUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qiushui.qiu01picturebackend.exception.ErrorCode;
import com.qiushui.qiu01picturebackend.model.entity.User;
import com.qiushui.qiu01picturebackend.model.enums.UserRoleEnum;
import com.qiushui.qiu01picturebackend.service.UserService;
import com.qiushui.qiu01picturebackend.mapper.UserMapper;
import com.qiushui.qiu01picturebackend.utils.ThrowUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.util.UUID;

import static com.qiushui.qiu01picturebackend.utils.ConstUtils.*;

/**
* @author 秋水丶
* @description 针对表【user(用户)】的数据库操作Service实现
* @createDate 2025-06-25 20:06:34
*/
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User>
    implements UserService {

    @Override
    public long userRegister(String account, String password, String checkPassword) {
        // 1.检查数据合法性
        ThrowUtils.throwIf(StrUtil.hasBlank(account, password, checkPassword), ErrorCode.PARAMS_ERROR, "参数为空");
        ThrowUtils.throwIf(account.length() < USER_ACCOUNT_MIN_LEN, ErrorCode.PARAMS_ERROR, "用户名称过短");
        ThrowUtils.throwIf(password.length() < USER_PASSWORD_MIN_LEN, ErrorCode.PARAMS_ERROR, "用户密码过短");
        ThrowUtils.throwIf(!password.equals(checkPassword), ErrorCode.PARAMS_ERROR, "两次输入密码不一致");

        // 2.检查用户账户是否存在
        User user = this.baseMapper.selectByUserAccount(account);
        ThrowUtils.throwIf(ObjUtil.isNotNull(user), ErrorCode.PARAMS_ERROR, "用户已存在");

        // 3.密码加密
        String encryptPassword = getEncryptPassword(password);

        // 4.存储到库
        user = new User();
        user.setUserAccount(account);
        user.setUserPassword(encryptPassword);
        user.setUserName(DEFAULT_USER_NAME_PREFIX + UUID.randomUUID());
        user.setUserRole(UserRoleEnum.USER.getText());
        boolean saveState = this.save(user);
        ThrowUtils.throwIf(!saveState, ErrorCode.SYSTEM_ERROR, "系统错误");

        return user.getId();
    }

    @Override
    public String getEncryptPassword(String userPassword) {
        return DigestUtils.md5DigestAsHex((userPassword + ENCRYPT_SALT).getBytes());
    }
}




