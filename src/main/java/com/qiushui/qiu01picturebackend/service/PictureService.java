package com.qiushui.qiu01picturebackend.service;

import com.qiushui.qiu01picturebackend.model.dto.picture.PictureUploadRequest;
import com.qiushui.qiu01picturebackend.model.entity.Picture;
import com.baomidou.mybatisplus.extension.service.IService;
import com.qiushui.qiu01picturebackend.model.vo.PictureVO;
import org.springframework.web.multipart.MultipartFile;

/**
* @author 秋水丶
* @description 针对表【picture(图片)】的数据库操作Service
* @createDate 2025-07-01 15:05:17
*/
public interface PictureService extends IService<Picture> {
    public PictureVO uploadPicture(MultipartFile multipartFile, Long pictureId, Long userId);
}
