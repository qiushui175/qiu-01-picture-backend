package com.qiushui.qiu01picturebackend.model.vo.space.analyze;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author qiu
 * @version 1.0
 * @className SpaceUserAnalyzeResponse
 * @packageName com.qiushui.qiu01picturebackend.model.vo.space.analyze
 * @Description 用户空间上传行为分析
 * @date 2025/9/3 21:21
 * @since 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SpaceUserAnalyzeResponse implements Serializable {


    private static final long serialVersionUID = -2985310129123256803L;

    /**
     * 时间区间
     */
    private String period;

    /**
     * 数量
     */
    private Long count;

}
