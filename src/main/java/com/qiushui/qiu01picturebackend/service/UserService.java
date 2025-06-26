package com.qiushui.qiu01picturebackend.service;

import com.qiushui.qiu01picturebackend.model.entity.User;
import com.baomidou.mybatisplus.extension.service.IService;

/**
* @author 秋水丶
* @description 针对表【user(用户)】的数据库操作Service
* @createDate 2025-06-25 20:06:34
*/
public interface UserService extends IService<User> {

    long userRegister(String account, String password, String checkPassword);

    String getEncryptPassword(String userPassword);
}
