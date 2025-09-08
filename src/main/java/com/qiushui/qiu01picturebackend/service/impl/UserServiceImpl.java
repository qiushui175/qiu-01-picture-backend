package com.qiushui.qiu01picturebackend.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qiushui.qiu01picturebackend.common.SortOrder;
import com.qiushui.qiu01picturebackend.exception.ErrorCode;
import com.qiushui.qiu01picturebackend.manager.auth.StpKit;
import com.qiushui.qiu01picturebackend.mapper.UserMapper;
import com.qiushui.qiu01picturebackend.model.dto.user.UserQueryRequest;
import com.qiushui.qiu01picturebackend.model.entity.User;
import com.qiushui.qiu01picturebackend.model.enums.UserRoleEnum;
import com.qiushui.qiu01picturebackend.model.vo.LoginUserVO;
import com.qiushui.qiu01picturebackend.model.vo.UserVO;
import com.qiushui.qiu01picturebackend.service.UserService;
import com.qiushui.qiu01picturebackend.utils.ThrowUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;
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
     *
     * @param account       账户
     * @param password      密码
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
        user.setUserName(getRandomUserName());
        user.setUserRole(UserRoleEnum.USER.getValue());
        boolean saveState = this.save(user);
        ThrowUtils.throwIf(!saveState, ErrorCode.SYSTEM_ERROR, "系统错误");

        return user.getId();
    }

    /**
     * 密码加密
     *
     * @param userPassword 加密前密码
     * @return 加密后密码
     */
    @Override
    public String getEncryptPassword(String userPassword) {
        return DigestUtils.md5DigestAsHex((userPassword + ENCRYPT_SALT).getBytes());
    }

    /**
     * 用户登录接口
     *
     * @param account  账户
     * @param password 密码
     * @param request  请求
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
        try {
            ThrowUtils.throwIf(ObjUtil.isNull(user), ErrorCode.PARAMS_ERROR, "用户名或密码错误");
        } catch (Exception e) {
            log.info("user login failed");
            throw e;
        }

        // 4.保存用户登录状态
        request.getSession().setAttribute(USER_LOGIN_STATE_SESSION_KEY, user);

        // 将用户信息保存到sa-token中
        StpKit.SPACE.login(user.getId());
        StpKit.SPACE.getSession().set(USER_LOGIN_STATE_SESSION_KEY, user);

        return this.getLoginUserVo(user);
    }

    /**
     * 获得脱敏后的登录用户信息
     *
     * @param user 用户对象
     * @return 脱敏后的用户对象
     */
    @Override
    public LoginUserVO getLoginUserVo(User user) {
        ThrowUtils.throwIf(user == null, ErrorCode.PARAMS_ERROR, "未知用户");
        LoginUserVO loginUserVO = new LoginUserVO();
        BeanUtil.copyProperties(user, loginUserVO);
        return loginUserVO;
    }

    @Override
    public UserVO getUserVo(User user) {
        ThrowUtils.throwIf(user == null, ErrorCode.PARAMS_ERROR, "未知用户");
        UserVO userVO = new UserVO();
        BeanUtil.copyProperties(user, userVO);
        return userVO;
    }

    @Override
    public List<UserVO> getUserVoList(List<User> userList) {
        if (CollUtil.isEmpty(userList)) return new ArrayList<>();
        List<UserVO> res = new ArrayList<>();
        for (User user : userList) {
            res.add(getUserVo(user));
        }
        return res;
    }

    /**
     * 检查当前请求中的用户登录状态
     *
     * @param request 请求
     * @return 用户对象
     */
    private User checkLoginState(HttpServletRequest request) {
        Object userObj = request.getSession().getAttribute(USER_LOGIN_STATE_SESSION_KEY);
        ThrowUtils.throwIf(ObjUtil.isNull(userObj) || ((User) userObj).getId() == null, ErrorCode.NOT_LOGIN_ERROR);
        return (User) userObj;
    }

    /**
     * 更新当前域中的用户对象
     *
     * @param request 请求
     * @param user    用户
     * @return 新用户信息更新
     */
    private User updateLoginState(HttpServletRequest request, User user) {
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

    @Override
    public User addUser(User user) {
        if (StrUtil.isBlank(user.getUserName())) user.setUserName(getRandomUserName());

        // 给用户设置默认的密码
        String encryptPassword = getEncryptPassword(USER_DEFAULT_PASSWORD);
        user.setUserPassword(encryptPassword);

        // 插入到数据库中
        boolean result = this.save(user);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);

        return user;
    }

    @Override
    public String getRandomUserName() {
        return DEFAULT_USER_NAME_PREFIX + UUID.randomUUID().toString().substring(0, 8);
    }

    @Override
    public boolean updateUserById(User user) {
        ThrowUtils.throwIf(ObjUtil.isNull(user) || user.getId() == null || user.getId() <= 0, ErrorCode.PARAMS_ERROR);

        boolean res = this.updateById(user);
        ThrowUtils.throwIf(!res, ErrorCode.OPERATION_ERROR);
        return true;
    }

    @Override
    public LambdaQueryWrapper<User> getLambdaQueryWrapper(UserQueryRequest userQueryRequest) {
        ThrowUtils.throwIf(ObjUtil.isNull(userQueryRequest), ErrorCode.PARAMS_ERROR);

        // 获取全部字段
        Long id = userQueryRequest.getId();
        String userAccount = userQueryRequest.getUserAccount();
        String userName = userQueryRequest.getUserName();
        String userProfile = userQueryRequest.getUserProfile();
        String userRole = userQueryRequest.getUserRole();
        String sortField = userQueryRequest.getSortField();
        SortOrder sortOrder = userQueryRequest.getSortOrder();

        LambdaQueryWrapper<User> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(ObjUtil.isNotNull(id), User::getId, id);
        lambdaQueryWrapper.eq(StrUtil.isNotBlank(userRole), User::getUserRole, userRole);
        lambdaQueryWrapper.like(StrUtil.isNotBlank(userAccount), User::getUserAccount, userAccount);
        lambdaQueryWrapper.like(StrUtil.isNotBlank(userName), User::getUserName, userName);
        lambdaQueryWrapper.like(StrUtil.isNotBlank(userProfile), User::getUserProfile, userProfile);

        // 处理排序
        if (ObjUtil.isNotNull(sortOrder) && StrUtil.isNotBlank(sortField)) {
            boolean isAsc = SortOrder.ASC.equals(sortOrder);

            switch (sortField) {
                case "id": {
                    lambdaQueryWrapper.orderBy(true, isAsc, User::getId);
                    break;
                }
                case "userAccount": {
                    lambdaQueryWrapper.orderBy(true, isAsc, User::getUserAccount);
                    break;
                }
                case "userName": {
                    lambdaQueryWrapper.orderBy(true, isAsc, User::getUserName);
                    break;
                }
                case "userRole": {
                    lambdaQueryWrapper.orderBy(true, isAsc, User::getUserRole);
                    break;
                }
                case "createTime": {
                    lambdaQueryWrapper.orderBy(true, isAsc, User::getCreateTime);
                    break;
                }
                case "editTime": {
                    lambdaQueryWrapper.orderBy(true, isAsc, User::getEditTime);
                    break;
                }
                case "updateTime": {
                    lambdaQueryWrapper.orderBy(true, isAsc, User::getUpdateTime);
                    break;
                }
            }
        }

        return lambdaQueryWrapper;
    }

    @Override
    public Page<UserVO> listUserVOByPage(UserQueryRequest userQueryRequest) {
        ThrowUtils.throwIf(ObjUtil.isNull(userQueryRequest), ErrorCode.PARAMS_ERROR);

        long currentPage = userQueryRequest.getCurrent();
        long pageSize = userQueryRequest.getPageSize();

        // 通过查询条件去查询用户的数据并且分页
        Page<User> pageForUser = this.page(new Page<>(currentPage, pageSize), this.getLambdaQueryWrapper(userQueryRequest));
        // 创建新的分页对象
        Page<UserVO> pageForUserVo = new Page<>(currentPage, pageSize, pageForUser.getTotal());
        // 转换对象
        pageForUserVo.setRecords(this.getUserVoList(pageForUser.getRecords()));

        return pageForUserVo;
    }

    @Override
    public boolean isAdmin(User user) {
        if (user == null) return false;
        return UserRoleEnum.ADMIN.getValue().equals(user.getUserRole());
    }

    @Override
    public boolean isAdmin(Long userId) {
        if (userId == null) return false;
        return isAdmin(this.getById(userId));
    }
}




