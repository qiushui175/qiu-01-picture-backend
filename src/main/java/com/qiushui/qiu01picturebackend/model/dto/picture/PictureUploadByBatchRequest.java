package com.qiushui.qiu01picturebackend.model.dto.picture;

import lombok.Data;

import java.io.Serializable;

/**
 * @author qiu
 * @version 1.0
 * @className PictureUploadByBatchRequest
 * @packageName com.qiushui.qiu01picturebackend.model.dto.picture
 * @Description
 * @date 2025/7/4 11:12
 * @since 1.0
 */
@Data
public class PictureUploadByBatchRequest implements Serializable {

    /**
     * 查询词
     */
    private String searchText;

    /**
     * 查询条数
     */
    private Integer count = 10;

    private static final long serialVersionUID = 704192175316306041L;
}
