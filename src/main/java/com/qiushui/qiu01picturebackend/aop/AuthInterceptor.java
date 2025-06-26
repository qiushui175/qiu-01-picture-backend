package com.qiushui.qiu01picturebackend.aop;

import com.qiushui.qiu01picturebackend.annotation.UserAuthCheck;
import com.qiushui.qiu01picturebackend.exception.ErrorCode;
import com.qiushui.qiu01picturebackend.model.entity.User;
import com.qiushui.qiu01picturebackend.model.enums.UserRoleEnum;
import com.qiushui.qiu01picturebackend.service.UserService;
import com.qiushui.qiu01picturebackend.utils.ThrowUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

/**
 * @author qiu
 * @version 1.0
 * @className AuthInterceptor
 * @packageName com.qiushui.qiu01picturebackend.aop
 * @Description
 * @date 2025/6/26 16:31
 * @since 1.0
 */
@Aspect // 切面注解
@Component // 纳入spring管理，一定要加
public class AuthInterceptor {
    @Resource
    private UserService userService;

    // 注意，这里绑定的是参数名称而不是类名，参数名指的是下方注入的参数名称
    @Around("@annotation(userAuthCheck)")
    public Object doInterceptor(ProceedingJoinPoint joinPoint, UserAuthCheck userAuthCheck) throws Throwable {
        // 获取指定的权限注解信息
        String needRole = userAuthCheck.needRole();

        // 获取请求的全局上下文信息
        RequestAttributes requestAttributes = RequestContextHolder.currentRequestAttributes();
        HttpServletRequest request = ((ServletRequestAttributes) requestAttributes).getRequest();
        // 通过服务获取当前登录的用户信息
        User loginUser = userService.getLoginUser(request);
        UserRoleEnum needRoleEnum = UserRoleEnum.getEnumByValue(needRole);
        if (needRoleEnum == null){
            // 如果当前方法不需要权限则直接放行
            return joinPoint.proceed();
        }
        // 如果需要权限
        UserRoleEnum userRoleEnum = UserRoleEnum.getEnumByValue(loginUser.getUserRole());
        // 用户权限为空
        ThrowUtils.throwIf(userRoleEnum == null, ErrorCode.NO_AUTH_ERROR);
        // 如果用户权限级别不够
        ThrowUtils.throwIf(
                UserRoleEnum.ADMIN.equals(needRoleEnum) && !UserRoleEnum.ADMIN.equals(userRoleEnum),
                ErrorCode.NO_AUTH_ERROR
        );

        // 权限校验通过之后才会执行
        return joinPoint.proceed();
    }

}
