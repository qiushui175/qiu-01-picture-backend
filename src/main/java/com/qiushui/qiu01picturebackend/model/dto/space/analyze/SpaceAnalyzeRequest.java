package com.qiushui.qiu01picturebackend.model.dto.space.analyze;

import lombok.Data;

import java.io.Serializable;

/**
 * @author qiu
 * @version 1.0
 * @className SpaceAnalyzRequest
 * @packageName com.qiushui.qiu01picturebackend.model.dto.space.analyze
 * @Description 通用空间分析
 * @date 2025/9/3 15:55
 * @since 1.0
 */
@Data
public class SpaceAnalyzeRequest implements Serializable {

    private static final long serialVersionUID = -2985310582745256803L;

    /**
     * 空间id
     */
    private Long spaceId;

    /**
     * 是否是公共空间分析
     */
    private boolean queryPublic;

    /**
     * 是否是全空间分析
     */
    private boolean queryAll;

}
