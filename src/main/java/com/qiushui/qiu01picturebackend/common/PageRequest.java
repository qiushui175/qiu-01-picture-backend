package com.qiushui.qiu01picturebackend.common;

import lombok.Data;

/**
 * @author qiu
 * @version 1.0
 * @className PageRequest
 * @packageName com.qiushui.qiu01picturebackend.common
 * @Description
 * @date 2025/6/24 22:07
 * @since 1.0
 */
@Data
public class PageRequest {
    // 当前页码
    private int current = 1;
    // 页面大小
    private int pageSize = 10;
    // 排序字段
    private String sortField;
    // 排序方式
    private SortOrder sortOrder = SortOrder.ASC;

}