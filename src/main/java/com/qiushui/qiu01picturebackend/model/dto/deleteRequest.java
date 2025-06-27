package com.qiushui.qiu01picturebackend.model.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * @author qiu
 * @version 1.0
 * @className deleteRequest
 * @packageName com.qiushui.qiu01picturebackend.model.dto
 * @Description
 * @date 2025/6/26 17:12
 * @since 1.0
 */
@Data
public class deleteRequest implements Serializable {

    private static final long serialVersionUID = 3693209750839349752L;

    private Long id;
}
