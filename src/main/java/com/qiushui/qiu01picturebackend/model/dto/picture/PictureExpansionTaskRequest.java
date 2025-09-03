package com.qiushui.qiu01picturebackend.model.dto.picture;

import com.qiushui.qiu01picturebackend.api.aliyunai.model.CreateImageExpansionRequest;
import lombok.Data;

import java.io.Serializable;

/**
 * @author qiu
 * @version 1.0
 * @className CreateImageExpansionTaskRequest
 * @packageName com.qiushui.qiu01picturebackend.model.dto.picture
 * @Description
 * @date 2025/9/3 12:00
 * @since 1.0
 */
@Data
public class PictureExpansionTaskRequest implements Serializable {

    /**
     * 图片id
     */
    private Long pictureId;

    /**
     * 扩图信息
     */
    private String prompt;

    /**
     * 扩图参数
     */
    private CreateImageExpansionRequest.Parameters parameters;

    private static final long serialVersionUID = 888120392577377489L;
}
