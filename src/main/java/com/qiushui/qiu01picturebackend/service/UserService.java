package com.qiushui.qiu01picturebackend.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qiushui.qiu01picturebackend.model.dto.user.UserQueryRequest;
import com.qiushui.qiu01picturebackend.model.entity.User;
import com.baomidou.mybatisplus.extension.service.IService;
import com.qiushui.qiu01picturebackend.model.vo.LoginUserVO;
import com.qiushui.qiu01picturebackend.model.vo.UserVO;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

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
     * 获得脱敏后的用户信息
     *
     * @param user 用户对象
     * @return 脱敏后的用户对象
     */
    UserVO getUserVo(User user);

    /**
     * 通过用户列表获取脱敏后的用户信息表
     *
     * @param userList 用户列表
     * @return 脱敏后的信息
     */
    List<UserVO> getUserVoList(List<User> userList);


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

    /**
     * 添加一个新用户
     *
     * @param user 用户
     * @return 新用户
     */
    User addUser(User user);

    /**
     * 获取随机的用户名
     *
     * @return 随机用户名
     */
    String getRandomUserName();

    /**
     * 更新用户信息
     * @param user 需要更新的用户信息
     * @return 更新状态
     */
    boolean updateUserById(User user);

    /**
     * 通过查询请求返回查询条件
     * @param userQueryRequest 查询请求
     * @return 查询条件
     */
    LambdaQueryWrapper<User> getLambdaQueryWrapper(UserQueryRequest userQueryRequest);

    /**
     * 通过查询条件去查询用户的数据并且分页
     * @param userQueryRequest 查询请求
     * @return 对应用户的分页数据
     */
    Page<UserVO> listUserVOByPage(UserQueryRequest userQueryRequest);

    boolean isAdmin(User user);

    boolean isAdmin(Long userId);
}
