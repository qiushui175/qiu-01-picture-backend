package com.qiushui.qiu01picturebackend.service;

import com.qiushui.qiu01picturebackend.model.entity.User;
import com.baomidou.mybatisplus.extension.service.IService;
import com.qiushui.qiu01picturebackend.model.vo.LoginUserVO;

import javax.servlet.http.HttpServletRequest;

/**
* @author 秋水丶
* @description 针对表【user(用户)】的数据库操作Service
* @createDate 2025-06-25 20:06:34
*/
public interface UserService extends IService<User> {

    /**
     * 用户注册
     * @param account 账户
     * @param password 密码
     * @param checkPassword 确认密码
     * @return 新用户id
     */
    long userRegister(String account, String password, String checkPassword);

    /**
     * 密码加密
     * @param userPassword 加密前密码
     * @return 加密后密码
     */
    String getEncryptPassword(String userPassword);

    /**
     * 用户登录接口
     * @param account 账户
     * @param password 密码
     * @param request 请求
     * @return 脱敏后的数据
     */
    LoginUserVO userLogin(String account, String password, HttpServletRequest request);

    /**
     * 获得脱敏后的登录用户信息
     * @param user 用户对象
     * @return 脱敏后的用户对象
     */
    LoginUserVO getLoginUserVo(User user);

    /**
     * 获取当前登录的用户
     * @param request 请求
     * @return 当前登录的用户
     */
    User getLoginUser(HttpServletRequest request);

    /**
     * 退出用户登录
     * @param request 请求
     * @return 退出是否成功
     */
    boolean logout(HttpServletRequest request);
}
