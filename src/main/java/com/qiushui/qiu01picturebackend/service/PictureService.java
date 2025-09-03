package com.qiushui.qiu01picturebackend.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.qiushui.qiu01picturebackend.api.aliyunai.model.CreateImageExpansionRequest;
import com.qiushui.qiu01picturebackend.api.aliyunai.model.ImageExpansionQueryResponse;
import com.qiushui.qiu01picturebackend.api.aliyunai.model.ImageExpansionResponse;
import com.qiushui.qiu01picturebackend.model.dto.picture.PictureEditByBatchRequest;
import com.qiushui.qiu01picturebackend.model.dto.picture.PictureExpansionTaskRequest;
import com.qiushui.qiu01picturebackend.model.dto.picture.PictureQueryRequest;
import com.qiushui.qiu01picturebackend.model.dto.picture.PictureReviewRequest;
import com.qiushui.qiu01picturebackend.model.entity.Picture;
import com.qiushui.qiu01picturebackend.model.entity.User;
import com.qiushui.qiu01picturebackend.model.vo.PictureVO;

import java.util.List;

/**
 * @author 秋水丶
 * @description 针对表【picture(图片)】的数据库操作Service
 * @createDate 2025-07-01 15:05:17
 */
public interface PictureService extends IService<Picture> {
    /**
     * 上传图片接口
     *
     * @param pictureSource 文件对象
     * @param pictureId     图片id
     * @param userId        用户id
     * @return 图片视图对象
     */
    PictureVO uploadPicture(Object pictureSource, Long pictureId, Long userId, String setPictureName, Long spaceId);

    /**
     * 获取查询请求的接口
     *
     * @param pictureQueryRequest 查询请求
     * @return 查询请求的包装方法
     */
    LambdaQueryWrapper<Picture> getLambdaQueryWrapper(PictureQueryRequest pictureQueryRequest);

    /**
     * 获取图片视图对象并且补充用户视图信息
     *
     * @param picture 图片信息
     * @return 补充信息后的图片视图对象
     */
    PictureVO getPictureVO(Picture picture);


    /**
     * 获取请求的图片分页
     *
     * @param pictureQueryRequest 查询请求
     * @return 分页对象
     */
    Page<PictureVO> listPictureVOByPage(PictureQueryRequest pictureQueryRequest);

    /**
     * 校验图片参数合法性
     *
     * @param picture 图片
     */
    void validPicture(Picture picture);


    /**
     * 校验当前用户是否有操作图片的权限，只有图片拥有者和管理员拥有操作权限
     *
     * @param pictureId 图片id
     * @param userId    用户id
     * @return 是否有权限进行操作
     */
    boolean hasHandleAuth(Long pictureId, Long userId);

    boolean updatePicture(Picture picture, Long operatorId);

    /**
     * 图片审核
     *
     * @param pictureReviewRequest 图片审核请求
     * @param reviewer             审核人
     */
    void doPictureReview(PictureReviewRequest pictureReviewRequest, User reviewer);

    /**
     * 根据图片和用户id进行审核字段的添加
     *
     * @param picture 图片
     * @param userId  操作用户id
     */
    void fillReviewParams(Picture picture, Long userId);

    /**
     * 通过关键字和条数批量从网络中获取图片
     *
     * @param searchText 关键词
     * @param count      数量
     * @param userId     用户id
     * @return 获取到的实际条数
     */
    Integer uploadPictureByBatch(String searchText, Integer count, Long userId);

    /**
     * 清除在cos中的文件
     *
     * @param oldPicture 图片文件
     */
    void clearCosPictureFile(Picture oldPicture);

    /**
     * 清除在cos中的文件
     *
     * @param pictureId 图片id
     */
    void clearCosPictureFile(Long pictureId);

    /**
     * 检查用户对空间图片的操作权限
     *
     * @param loginUser 登录用户
     * @param picture   空间图片
     */
    void checkSpacePictureAuth(User loginUser, Picture picture);

    /**
     * 检查用户对于空间的权限
     *
     * @param loginUser 登录用户
     * @param spaceId   空间id
     */
    void checkSpaceAuth(User loginUser, Long spaceId);

    /**
     * 删除图片
     *
     * @param loginUser 当前用户
     * @param picId     图片id
     */
    void deletePicture(User loginUser, Long picId);

    /**
     * 查找色调相似的图片
     *
     * @param spaceId   空间id
     * @param picColor  设定的色调
     * @param loginUser 登录用户
     * @return 相似的记录
     */
    List<PictureVO> searchPictureByColor(Long spaceId, String picColor, User loginUser);

    /**
     * 批量修改图片信息
     *
     * @param pictureEditByBatchRequest 图片批量修改请求
     * @param loginUser                 登录用户
     */
    void editPictureByBatch(PictureEditByBatchRequest pictureEditByBatchRequest, User loginUser);

    /**
     * 扩图功能
     *
     * @param pictureExpansionTaskRequest 扩图请求
     * @param loginUser                   登录用户
     * @return 任务记录信息
     */
    ImageExpansionResponse createPictureOutPaintingTask(PictureExpansionTaskRequest pictureExpansionTaskRequest, User loginUser);

    /**
     * 获取任务状态
     * @param taskId 任务id
     * @return 任务信息
     */
    ImageExpansionQueryResponse getPictureOutPaintingTask(String taskId);
}
