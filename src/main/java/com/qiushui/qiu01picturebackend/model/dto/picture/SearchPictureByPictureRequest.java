package com.qiushui.qiu01picturebackend.model.dto.picture;

import lombok.Data;

import java.io.Serializable;

/**
 * @author qiu
 * @version 1.0
 * @className SearchPictureByPictureRequest
 * @packageName com.qiushui.qiu01picturebackend.model.dto.picture
 * @Description
 * @date 2025/9/1 15:41
 * @since 1.0
 */
@Data
public class SearchPictureByPictureRequest implements Serializable {


    private static final long serialVersionUID = -8470043183277323436L;

    /**
     * 图片id
     */
    private Long pictureId;
}
