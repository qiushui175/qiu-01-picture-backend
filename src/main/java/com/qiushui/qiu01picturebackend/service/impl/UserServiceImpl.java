package com.qiushui.qiu01picturebackend.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qiushui.qiu01picturebackend.exception.ErrorCode;
import com.qiushui.qiu01picturebackend.model.entity.User;
import com.qiushui.qiu01picturebackend.model.enums.UserRoleEnum;
import com.qiushui.qiu01picturebackend.model.vo.LoginUserVO;
import com.qiushui.qiu01picturebackend.service.UserService;
import com.qiushui.qiu01picturebackend.mapper.UserMapper;
import com.qiushui.qiu01picturebackend.utils.ThrowUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import javax.servlet.http.HttpServletRequest;
import java.util.UUID;

import static com.qiushui.qiu01picturebackend.utils.UserConstant.*;

/**
* @author 秋水丶
* @description 针对表【user(用户)】的数据库操作Service实现
* @createDate 2025-06-25 20:06:34
*/
@Service
@Slf4j
public class UserServiceImpl extends ServiceImpl<UserMapper, User>
    implements UserService {

    /**
     * 用户注册
     * @param account 账户
     * @param password 密码
     * @param checkPassword 确认密码
     * @return 新用户id
     */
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
        user.setUserRole(UserRoleEnum.USER.getValue());
        boolean saveState = this.save(user);
        ThrowUtils.throwIf(!saveState, ErrorCode.SYSTEM_ERROR, "系统错误");

        return user.getId();
    }

    /**
     * 密码加密
     * @param userPassword 加密前密码
     * @return 加密后密码
     */
    @Override
    public String getEncryptPassword(String userPassword) {
        return DigestUtils.md5DigestAsHex((userPassword + ENCRYPT_SALT).getBytes());
    }

    /**
     * 用户登录接口
     * @param account 账户
     * @param password 密码
     * @param request 请求
     * @return 脱敏后的数据
     */
    @Override
    public LoginUserVO userLogin(String account, String password, HttpServletRequest request) {
        // 1.校验数据
        ThrowUtils.throwIf(StrUtil.hasBlank(account, password), ErrorCode.PARAMS_ERROR, "参数为空");

        // 2.对密码进行加密
        String encryptPassword = getEncryptPassword(password);

        // 3.查询是否存在
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUserAccount, account);
        queryWrapper.eq(User::getUserPassword, encryptPassword);
        User user = this.baseMapper.selectOne(queryWrapper);
        try{
            ThrowUtils.throwIf(ObjUtil.isNull(user), ErrorCode.PARAMS_ERROR, "用户名或密码错误");
        }catch (Exception e){
            log.info("user login failed");
            throw e;
        }

        // 4.保存用户登录状态
        request.getSession().setAttribute(USER_LOGIN_STATE_SESSION_KEY, user);

        return this.getLoginUserVo(user);
    }

    /**
     * 获得脱敏后的登录用户信息
     * @param user 用户对象
     * @return 脱敏后的用户对象
     */
    @Override
    public LoginUserVO getLoginUserVo(User user) {
        LoginUserVO loginUserVO = new LoginUserVO();
        BeanUtil.copyProperties(user, loginUserVO);
        return loginUserVO;
    }

    /**
     * 检查当前请求中的用户登录状态
     * @param request 请求
     * @return 用户对象
     */
    private User checkLoginState(HttpServletRequest request){
        Object userObj = request.getSession().getAttribute(USER_LOGIN_STATE_SESSION_KEY);
        ThrowUtils.throwIf(ObjUtil.isNull(userObj) || ((User) userObj).getId() == null, ErrorCode.NOT_LOGIN_ERROR);
        return (User) userObj;
    }

    /**
     * 更新当前域中的用户对象
     * @param request 请求
     * @param user 用户
     * @return 新用户信息更新
     */
    private User updateLoginState(HttpServletRequest request, User user){
        ThrowUtils.throwIf(ObjUtil.isNull(user) || user.getId() == null, ErrorCode.NOT_LOGIN_ERROR);
        User newUser = this.getById(user.getId());

        // 如果在更新时出现异常
        ThrowUtils.throwIf(ObjUtil.isNull(user) || user.getId() == null, ErrorCode.NOT_LOGIN_ERROR);

        request.getSession().setAttribute(USER_LOGIN_STATE_SESSION_KEY, newUser);
        return newUser;
    }

    @Override
    public User getLoginUser(HttpServletRequest request) {
        // 检查登录状态
        User user = checkLoginState(request);

        // 更新状态（如果有性能需求的话可以省略这一步
        user = updateLoginState(request, user);

        return user;
    }

    @Override
    public boolean logout(HttpServletRequest request) {
        // 检查登录状态
        checkLoginState(request);

        // 移除登录状态
        request.getSession().removeAttribute(USER_LOGIN_STATE_SESSION_KEY);

        return true;
    }
}




