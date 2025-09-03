package com.qiushui.qiu01picturebackend.model.vo.space.analyze;

import com.qiushui.qiu01picturebackend.model.dto.space.analyze.SpaceAnalyzeRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * @author qiu
 * @version 1.0
 * @className SpaceUsageAnalyzeResponse
 * @packageName com.qiushui.qiu01picturebackend.model.vo.space.analyze
 * @Description 空间使用分析结果
 * @date 2025/9/3 16:28
 * @since 1.0
 */
@Data
public class SpaceUsageAnalyzeResponse implements Serializable {

    private static final long serialVersionUID = 4118293627847402383L;
    /**
     * 已使用大小
     */
    private Long usedSize;

    /**
     * 总大小
     */
    private Long maxSize;

    /**
     * 空间使用比例
     */
    private Double sizeUsageRatio;

    /**
     * 当前图片数量
     */
    private Long usedCount;

    /**
     * 最大图片数量
     */
    private Long maxCount;

    /**
     * 图片数量占比
     */
    private Double countUsageRatio;
}
