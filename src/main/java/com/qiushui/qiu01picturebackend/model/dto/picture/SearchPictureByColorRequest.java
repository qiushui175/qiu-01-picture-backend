package com.qiushui.qiu01picturebackend.model.dto.picture;

import com.qiushui.qiu01picturebackend.model.entity.Space;
import lombok.Data;

import java.io.Serializable;

/**
 * @author qiu
 * @version 1.0
 * @className SearchPictureByColorRequest
 * @packageName com.qiushui.qiu01picturebackend.model.dto.picture
 * @Description
 * @date 2025/9/1 19:59
 * @since 1.0
 */
@Data
public class SearchPictureByColorRequest implements Serializable {


    private static final long serialVersionUID = -4472635276573845830L;

    /**
     * 色调
     */
    private String picColor;

    /**
     * 查找空间
     */
    private Long SpaceId;
}
