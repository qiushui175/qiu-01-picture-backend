package com.qiushui.qiu01picturebackend.model.dto.picture;

import lombok.Data;

import java.io.Serializable;

/**
 * @author qiu
 * @version 1.0
 * @className PictureUploadRequest
 * @packageName com.qiushui.qiu01picturebackend.model.dto.picture
 * @Description
 * @date 2025/7/1 16:12
 * @since 1.0
 */
@Data
public class PictureUploadRequest implements Serializable {

    private Long id;

    private String fileUrl;

    private static final long serialVersionUID = 800228947434401278L;
}
