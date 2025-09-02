package com.qiushui.qiu01picturebackend.model.dto.picture;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author qiu
 * @version 1.0
 * @className PictureEditByBatchRequest
 * @packageName com.qiushui.qiu01picturebackend.model.dto.picture
 * @Description
 * @date 2025/9/2 12:48
 * @since 1.0
 */
@Data
public class PictureEditByBatchRequest implements Serializable {
    private static final long serialVersionUID = 8184668181668754959L;
    /**
     * 图片id列表
     */
    private List<Long> pictureIdList;

    /**
     * 空间id
     */
    private Long spaceId;

    /**
     * 分类
     */
    private String category;


    /**
     * 标签
     */
    private List<String> tags;

    /**
     * 重命名规则
     */
    private String nameRule;

}
