package com.qiushui.qiu01picturebackend.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qiushui.qiu01picturebackend.model.dto.space.SpaceAddRequest;
import com.qiushui.qiu01picturebackend.model.dto.space.SpaceQueryRequest;
import com.qiushui.qiu01picturebackend.model.entity.Picture;
import com.qiushui.qiu01picturebackend.model.entity.Space;
import com.qiushui.qiu01picturebackend.model.entity.Space;
import com.baomidou.mybatisplus.extension.service.IService;
import com.qiushui.qiu01picturebackend.model.entity.User;
import com.qiushui.qiu01picturebackend.model.vo.SpaceVO;

/**
* @author 秋水丶
* @description 针对表【space(空间)】的数据库操作Service
* @createDate 2025-07-10 12:45:55
*/
public interface SpaceService extends IService<Space> {


    /**
     * 校验空间参数合法性
     *
     * @param space 空间
     */
    void validSpace(Space space, Boolean isAdding);

    /**
     * 获取查询请求的接口
     *
     * @param spaceQueryRequest 查询请求
     * @return 查询请求的包装方法
     */
    LambdaQueryWrapper<Space> getLambdaQueryWrapper(SpaceQueryRequest spaceQueryRequest);

    /**
     * 获取空间视图对象并且补充用户视图信息
     *
     * @param space 空间信息
     * @return 补充信息后的空间视图对象
     */
    SpaceVO getSpaceVO(Space space);


    /**
     * 获取请求的空间分页
     *
     * @param spaceQueryRequest 查询请求
     * @return 分页对象
     */
    Page<SpaceVO> listSpaceVOByPage(SpaceQueryRequest spaceQueryRequest);


    /**
     * 通过空间级别自动填充空间设置
     * @param space 空间
     */
    void fillSpaceBySpaceLevel(Space space);

    /**
     * 权限校验
     * @param spaceId 空间id
     * @param userId 用户id
     * @return 是否有权限操作
     */
    boolean hasHandleAuth(Long spaceId, Long userId);

    /**
     * 权限校验
     *
     * @param spaceId   空间id
     * @param loginUser 用户id
     * @return 是否有权限操作
     */
    boolean hasHandleAuth(Long spaceId, User loginUser);

    /**
     * 更新空间信息
     * @param space 空间
     */
    void updateSpace(Space space);

    long addSpace(SpaceAddRequest spaceAddRequest, Long userId);
}
