package com.qiushui.qiu01picturebackend.model.vo.space.analyze;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author qiu
 * @version 1.0
 * @className SpaceCategoryAnalyzeResponse
 * @packageName com.qiushui.qiu01picturebackend.model.vo.space.analyze
 * @Description 分类分析结果
 * @date 2025/9/3 19:14
 * @since 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SpaceCategoryAnalyzeResponse implements Serializable {


    private static final long serialVersionUID = -6050290847679362345L;

    /**
     * 分类
     */
    private String category;

    /**
     * 数量
     */
    private Long count;

    /**
     * 总大小
     */
    private Long totalSize;
}
