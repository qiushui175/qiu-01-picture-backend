package com.qiushui.qiu01picturebackend.api.aliyunai;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONUtil;
import com.qiushui.qiu01picturebackend.api.aliyunai.model.CreateImageExpansionRequest;
import com.qiushui.qiu01picturebackend.api.aliyunai.model.ImageExpansionQueryResponse;
import com.qiushui.qiu01picturebackend.api.aliyunai.model.ImageExpansionResponse;
import com.qiushui.qiu01picturebackend.exception.BusinessException;
import com.qiushui.qiu01picturebackend.exception.ErrorCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * @author qiu
 * @version 1.0
 * @className AliYunApi
 * @packageName com.qiushui.qiu01picturebackend.api.aliyunai
 * @Description
 * @date 2025/9/3 11:32
 * @since 1.0
 */
@Slf4j
@Component
public class AliYunApi {

    @Value("${aliYunAi.apikey}")
    private String apiKey;

    @Value("${aliYunAi.task.create.url}")
    private String taskCreateUrl;

    @Value("${aliYunAi.task.query.url}")
    private String taskQueryUrl;

    /**
     * 创建扩图任务
     *
     * @param createImageExpansionRequest
     * @return
     */
    public ImageExpansionResponse createImageExpansionTask(CreateImageExpansionRequest createImageExpansionRequest) {
        if (createImageExpansionRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "扩图参数为空");
        }

        // 发送请求
        // 构建请求头
        Map<String, String> headers = new HashMap<>();
        headers.put("Content-Type", "application/json");
        headers.put("Authorization", "Bearer " + apiKey); // 拼接Bearer认证
        headers.put("X-DashScope-Async", "enable"); // 必须启用异步处理

//        createImageExpansionRequest.setApiKey(apiKey);

        // 将请求对象转换为JSON字符串
        String requestBody = JSONUtil.toJsonStr(createImageExpansionRequest);

        // 发送POST请求并返回响应
        try (HttpResponse response = HttpRequest.post(taskCreateUrl)
                .addHeaders(headers)
                .body(requestBody)
                .execute()) {

            // 检查响应状态码
            if (!response.isOk()) {
                String errorMsg = "请求失败，状态码：" + response.getStatus() + "，响应内容：" + response.body();
                log.error(errorMsg);
                throw new RuntimeException(errorMsg);
            }

            ImageExpansionResponse imageExpansionResponse = JSONUtil.toBean(response.body(), ImageExpansionResponse.class);
            if (imageExpansionResponse.getCode() != null) {
                // 报错情况
                log.error("请求异常:{}", imageExpansionResponse.getMessage());
                throw new RuntimeException("请求异常:" + imageExpansionResponse.getMessage());
            }
            return imageExpansionResponse;
        } catch (Exception e) {
            log.error("发送扩图请求时发生异常", e);
            throw new RuntimeException("发送扩图请求时发生异常", e);
        }
    }


    public ImageExpansionQueryResponse getImageExpansionTaskResult(String taskId) {
        String url = String.format(taskQueryUrl, taskId);
        try (HttpResponse httpResponse = HttpRequest.get(url).header("Authorization", "Bearer " + apiKey).execute()) {
            // 检查响应状态码
            if (!httpResponse.isOk()) {
                String errorMsg = "请求失败，状态码：" + httpResponse.getStatus() + "，响应内容：" + httpResponse.body();
                log.error(errorMsg);
                throw new RuntimeException(errorMsg);
            }

            ImageExpansionQueryResponse expansionQueryResponse = JSONUtil.toBean(httpResponse.body(), ImageExpansionQueryResponse.class);
            return expansionQueryResponse;
        } catch (Exception e) {
            log.error("扩图结果请求异常", e);
            throw new RuntimeException("扩图结果请求异常", e);
        }
    }
}
