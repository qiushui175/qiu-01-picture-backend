package com.qiushui.qiu01picturebackend.api.aliyunai.model;

import cn.hutool.core.annotation.Alias;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @author qiu
 * @version 1.0
 * @className ImageExpansionQueryResponse
 * @packageName com.qiushui.qiu01picturebackend.api.aliyunai.model
 * @Description
 * @date 2025/9/3 11:26
 * @since 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ImageExpansionQueryResponse implements Serializable {

    private static final long serialVersionUID = 8390733849842123945L;


    /**
     * 请求唯一标识，用于溯源和排查问题
     */
    @Alias("request_id")
    private String requestId;

    /**
     * 任务输出信息对象
     */
    @Alias("output")
    private Output output;

    /**
     * 输出信息统计，只对成功结果计数
     */
    @Alias("usage")
    private Usage usage;

    /**
     * 任务输出信息内部类
     */
    @Data
    public static class Output implements Serializable {

        private static final long serialVersionUID = 9154166407929981283L;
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

        /**
         * 任务提交时间
         */
        @Alias("submit_time")
        private String submitTime;

        /**
         * 任务执行时间
         */
        @Alias("scheduled_time")
        private String scheduledTime;

        /**
         * 任务完成时间
         */
        @Alias("end_time")
        private String endTime;

        /**
         * 任务结果
         */
        @Alias("output_image_url")
        private String outputImageUrl ;

        /**
         * 任务结果统计
         */
        @Alias("task_metrics")
        private TaskMetrics taskMetrics;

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
    }

    /**
     * 任务结果统计内部类
     */
    @Data
    public static class TaskMetrics implements Serializable {

        private static final long serialVersionUID = 5924412049612014443L;
        /**
         * 总的任务数
         */
        @Alias("TOTAL")
        private Integer total;

        /**
         * 成功的任务数
         */
        @Alias("SUCCEEDED")
        private Integer succeeded;

        /**
         * 失败的任务数
         */
        @Alias("FAILED")
        private Integer failed;
    }

    /**
     * 输出信息统计内部类
     */
    @Data
    public static class Usage {
        /**
         * 模型生成图片的数量
         */
        @Alias("image_count")
        private Integer imageCount;
    }
}
