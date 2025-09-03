package com.qiushui.qiu01picturebackend.model.vo.space.analyze;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author qiu
 * @version 1.0
 * @className SpaceSizeAnalyzeResponse
 * @packageName com.qiushui.qiu01picturebackend.model.vo.space.analyze
 * @Description
 * @date 2025/9/3 19:54
 * @since 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SpaceSizeAnalyzeResponse implements Serializable {
    private static final long serialVersionUID = -3159962803908103830L;

    /**
     * 图片大小范围
     */
    private String sizeRange;

    /**
     * 数量
     */
    private Long count;
}
