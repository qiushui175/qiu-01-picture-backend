package com.qiushui.qiu01picturebackend.model.dto.space.analyze;

import lombok.Data;

import java.io.Serializable;

/**
 * @author qiu
 * @version 1.0
 * @className SpaceRankAnalyzeRequest
 * @packageName com.qiushui.qiu01picturebackend.model.dto.space.analyze
 * @Description 对空间使用进行排行（仅供管理员使用）
 * @date 2025/9/4 10:32
 * @since 1.0
 */
@Data
public class SpaceRankAnalyzeRequest implements Serializable {

    private Integer topN = 10;

    private static final long serialVersionUID = -2156418904509881860L;
}
