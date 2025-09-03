package com.qiushui.qiu01picturebackend.model.vo.space.analyze;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author qiu
 * @version 1.0
 * @className SpaceTagAnalyzeResponse
 * @packageName com.qiushui.qiu01picturebackend.model.vo.space.analyze
 * @Description
 * @date 2025/9/3 19:31
 * @since 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SpaceTagAnalyzeResponse implements Serializable {
    private static final long serialVersionUID = 6139258299569406078L;

    /**
     * 标签
     */
    private String tag;

    /**
     * 使用次数
     */
    private Long count;

}
