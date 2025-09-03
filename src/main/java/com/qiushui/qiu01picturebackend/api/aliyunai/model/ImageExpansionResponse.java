package com.qiushui.qiu01picturebackend.api.aliyunai.model;

import cn.hutool.core.annotation.Alias;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author qiu
 * @version 1.0
 * @className ImageExpansionResponse
 * @packageName com.qiushui.qiu01picturebackend.api.aliyunai.model
 * @Description
 * @date 2025/9/3 11:19
 * @since 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ImageExpansionResponse implements Serializable {
    private static final long serialVersionUID = -7022191627805745963L;

    /**
     * 任务输出信息对象
     */
    @Alias("output")
    private Output output;

    /**
     * 请求唯一标识，用于溯源和排查问题
     */
    @Alias("request_id")
    private String requestId;

    /**
     * 请求失败的错误码，成功时不返回
     */
    @Alias("code")
    private String code;

    /**
     * 请求失败的详细信息，成功时不返回
     */
    @Alias("message")
    private String message;

    /**
     * 任务输出信息内部类
     */
    @Data
    public static class Output implements Serializable {

        private static final long serialVersionUID = -2353124862354636257L;
        /**
         * 任务ID
         */
        @Alias("task_id")
        private String taskId;

        /**
         * 任务状态
         * 枚举值：PENDING(排队中)、RUNNING(处理中)、SUCCEEDED(成功)、FAILED(失败)、CANCELED(已取消)、UNKNOWN(未知)
         */
        @Alias("task_status")
        private String taskStatus;
    }
}
