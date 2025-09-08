package com.qiushui.qiu01picturebackend.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qiushui.qiu01picturebackend.model.dto.space.SpaceQueryRequest;
import com.qiushui.qiu01picturebackend.model.dto.spaceuser.SpaceUserAddRequest;
import com.qiushui.qiu01picturebackend.model.dto.spaceuser.SpaceUserQueryRequest;
import com.qiushui.qiu01picturebackend.model.entity.Space;
import com.qiushui.qiu01picturebackend.model.entity.SpaceUser;
import com.baomidou.mybatisplus.extension.service.IService;
import com.qiushui.qiu01picturebackend.model.entity.User;
import com.qiushui.qiu01picturebackend.model.vo.SpaceUserVO;
import com.qiushui.qiu01picturebackend.model.vo.SpaceVO;

/**
* @author 秋水丶
* @description 针对表【space_user(空间用户关联)】的数据库操作Service
* @createDate 2025-09-08 10:50:23
*/
public interface SpaceUserService extends IService<SpaceUser> {
    /**
     * 添加空间成员
     * @param spaceUserAddRequest 添加请求
     * @return 添加的记录id
     */
    long addSpaceUser(SpaceUserAddRequest spaceUserAddRequest);

    /**
     * 校验
     * @param spaceUser 记录
     * @param isAdding 是否是添加时校验
     */
    void validSpaceUser(SpaceUser spaceUser, Boolean isAdding);

    /**
     * 通过实体类获取视图对象
     * @param spaceUser 实体
     * @return 视图
     */
    SpaceUserVO getSpaceUserVO(SpaceUser spaceUser);

    /**
     * 列出空间用户
     * @param spaceUserQueryRequest 请求
     * @return 结果
     */
    Page<SpaceUserVO> listSpaceUserVOByPage(SpaceUserQueryRequest spaceUserQueryRequest);

    /**
     * 获取查询信息对象
     * @param spaceUserQueryRequest 查询请求
     * @return 数据库操作
     */
    LambdaQueryWrapper<SpaceUser> getLambdaQueryWrapper(SpaceUserQueryRequest spaceUserQueryRequest);
}
