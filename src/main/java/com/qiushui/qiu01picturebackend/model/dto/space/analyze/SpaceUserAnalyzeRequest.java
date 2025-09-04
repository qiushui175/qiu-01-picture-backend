package com.qiushui.qiu01picturebackend.model.dto.space.analyze;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author qiu
 * @version 1.0
 * @className SpaceUserAnalyzeRequest
 * @packageName com.qiushui.qiu01picturebackend.model.dto.space.analyze
 * @Description 用户空间上传行为分析请求
 * @date 2025/9/3 21:17
 * @since 1.0
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class SpaceUserAnalyzeRequest extends SpaceAnalyzeRequest{

    private static final long serialVersionUID = -2985310582123256803L;

    /**
     * 用户id
     */
    private Long userId;

    /**
     * 时间维度：day/week/month
     */
    private String timeDimension;
}
