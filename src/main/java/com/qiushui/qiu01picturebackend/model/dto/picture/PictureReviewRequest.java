package com.qiushui.qiu01picturebackend.model.dto.picture;

import lombok.Data;

import java.io.Serializable;

/**
 * @author qiu
 * @version 1.0
 * @className PictureReviewRequest
 * @packageName com.qiushui.qiu01picturebackend.model.dto.picture
 * @Description
 * @date 2025/7/3 17:41
 * @since 1.0
 */

@Data
public class PictureReviewRequest implements Serializable {
    private static final long serialVersionUID = 798905199104354905L;

    /**
     * 图片id
     */
    private Long id;

    /**
     * 审核状态：0-待审核; 1-通过; 2-拒绝
     */
    private Integer reviewStatus;

    /**
     * 审核信息
     */
    private String reviewMessage;
}
