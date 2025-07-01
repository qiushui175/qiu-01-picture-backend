package com.qiushui.qiu01picturebackend.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qiushui.qiu01picturebackend.exception.ErrorCode;
import com.qiushui.qiu01picturebackend.manager.FileManager;
import com.qiushui.qiu01picturebackend.mapper.PictureMapper;
import com.qiushui.qiu01picturebackend.model.dto.picture.UploadPictureResult;
import com.qiushui.qiu01picturebackend.model.entity.Picture;
import com.qiushui.qiu01picturebackend.model.vo.PictureVO;
import com.qiushui.qiu01picturebackend.service.PictureService;
import com.qiushui.qiu01picturebackend.utils.ThrowUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.util.Date;

import static com.qiushui.qiu01picturebackend.utils.PictureConstant.PICTURE_PROJECT_DIR;
import static com.qiushui.qiu01picturebackend.utils.PictureConstant.PICTURE_PUBLIC_DIR;

/**
 * @author 秋水丶
 * @description 针对表【picture(图片)】的数据库操作Service实现
 * @createDate 2025-07-01 15:05:17
 */
@Service
public class PictureServiceImpl extends ServiceImpl<PictureMapper, Picture>
        implements PictureService {

    @Resource
    private FileManager fileManager;

    @Override
    public PictureVO uploadPicture(MultipartFile multipartFile, Long pictureId, Long userId) {
        ThrowUtils.throwIf(multipartFile == null, ErrorCode.PARAMS_ERROR);
        if (pictureId != null) {
            boolean exists = this.lambdaQuery().eq(Picture::getId, pictureId).exists();
            ThrowUtils.throwIf(!exists, ErrorCode.NOT_FOUND_ERROR, "图片不存在");
        }

        // 上传图片
        String uploadPathPrefix = getUploadPathPrefix(userId);
        UploadPictureResult uploadPictureResult = fileManager.uploadPicture(multipartFile, uploadPathPrefix);

        // 通过结果获取入库图片对象
        Picture picture = getPictureFromUploadPictureResult(uploadPictureResult);
        picture.setUserId(userId);

        // 操作数据库
        if (pictureId != null) {
            // 如果不为空，说明图片已经创建过，需要对其进行补充id和编辑时间
            picture.setId(pictureId);
            picture.setEditTime(new Date());
        }
        boolean saveRes = this.saveOrUpdate(picture);
        ThrowUtils.throwIf(!saveRes, ErrorCode.OPERATION_ERROR, "保存失败");

        return PictureVO.objToVO(picture);
    }

    /**
     * 获取个人文件夹路径前缀
     *
     * @param userId 用户id
     * @return 路径前缀
     */
    private String getUploadPathPrefix(Long userId) {
        String uploadPathPrefix = String.format(
                "%s/%s/%s", PICTURE_PROJECT_DIR, PICTURE_PUBLIC_DIR, userId
        );
        return uploadPathPrefix;
    }

    private Picture getPictureFromUploadPictureResult(UploadPictureResult uploadPictureResult) {
        Picture picture = new Picture();
        picture.setUrl(uploadPictureResult.getUrl());
        picture.setName(uploadPictureResult.getName());
        picture.setPicSize(uploadPictureResult.getPicSize());
        picture.setPicWidth(uploadPictureResult.getPicWidth());
        picture.setPicHeight(uploadPictureResult.getPicHeight());
        picture.setPicScale(uploadPictureResult.getPicScale());
        picture.setPicFormat(uploadPictureResult.getPicFormat());

        return picture;
    }
}




