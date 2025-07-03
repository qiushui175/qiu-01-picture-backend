package com.qiushui.qiu01picturebackend.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qiushui.qiu01picturebackend.model.dto.picture.PictureQueryRequest;
import com.qiushui.qiu01picturebackend.model.dto.picture.PictureReviewRequest;
import com.qiushui.qiu01picturebackend.model.dto.picture.PictureUploadRequest;
import com.qiushui.qiu01picturebackend.model.entity.Picture;
import com.baomidou.mybatisplus.extension.service.IService;
import com.qiushui.qiu01picturebackend.model.entity.User;
import com.qiushui.qiu01picturebackend.model.vo.PictureVO;
import org.springframework.web.multipart.MultipartFile;

/**
* @author 秋水丶
* @description 针对表【picture(图片)】的数据库操作Service
* @createDate 2025-07-01 15:05:17
*/
public interface PictureService extends IService<Picture> {
    /**
     * 上传图片接口
     *
     * @param multipartFile 文件对象
     * @param pictureId     图片id
     * @param userId        用户id
     * @return 图片视图对象
     */
    PictureVO uploadPicture(MultipartFile multipartFile, Long pictureId, Long userId);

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
     * 校验当前用户是否有操作图片的权限
     *
     * @param pictureId 图片id
     * @param userId    用户id
     * @return 是否有权限进行操作
     */
    boolean hasHandleAuth(Long pictureId, Long userId);

    boolean updatePicture(Picture picture, Long operatorId);

    /**
     * 图片审核
     * @param pictureReviewRequest 图片审核请求
     * @param reviewer 审核人
     */
    void doPictureReview(PictureReviewRequest pictureReviewRequest, User reviewer);

    void fillReviewParams(Picture picture, Long userId);
}
