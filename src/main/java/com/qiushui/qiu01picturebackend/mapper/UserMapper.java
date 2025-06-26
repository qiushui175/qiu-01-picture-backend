package com.qiushui.qiu01picturebackend.mapper;

import com.qiushui.qiu01picturebackend.model.entity.User;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
* @author 秋水丶
* @description 针对表【user(用户)】的数据库操作Mapper
* @createDate 2025-06-25 20:06:34
* @Entity com.qiushui.qiu01picturebackend.model.entity.User
*/
public interface UserMapper extends BaseMapper<User> {
    @Select("select * from user where userAccount = #{account}")
    User selectByUserAccount(@Param("account") String account);
}




