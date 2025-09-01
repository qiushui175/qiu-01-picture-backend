package com.qiushui.qiu01picturebackend.api.imageSearch.sub;

import cn.hutool.core.util.StrUtil;
import cn.hutool.core.util.URLUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpStatus;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.qiushui.qiu01picturebackend.api.imageSearch.model.ImageSearchResult;
import com.qiushui.qiu01picturebackend.exception.BusinessException;
import com.qiushui.qiu01picturebackend.exception.ErrorCode;
import io.swagger.models.auth.In;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author qiu
 * @version 1.0
 * @className GetImagePageUrlApi
 * @packageName com.qiushui.qiu01picturebackend.api.imageSearch.sub
 * @Description
 * @date 2025/9/1 14:06
 * @since 1.0
 */
@Slf4j
public class GetImagePageUrlApi {

    /**
     * 获取以图搜图的结果地址(百度识图)
     *
     * @param imageUrl
     * @return
     */
    public static String getImagePageUrl(String imageUrl) {
        // image: https....
        // tn: pc
        // from: pc
        // image_source: PC_UPLOAD_URL
        // sdkParams:

        try {
            // 1. 准备参数
            Map<String, Object> reqMap = new HashMap<>();
            reqMap.put("image", imageUrl);
            reqMap.put("tn", "pc");
            reqMap.put("from", "pc");
            reqMap.put("image_source", "PC_UPLOAD_URL");


            // 时间戳
            long uptime = System.currentTimeMillis();
            String acsToken = "1756700423729_" + uptime +
                    "_gCZVIVbsatKKGAEQOu67l/b5zGzaOIZzL3ssfBOr1G9mKOHGxxM3thgv3u0xL3trc8rhcvbHJ/qOkqcGPK1eiqiXmUi2l1FoANQQCepddobEV40g13HYOxN6U/2bodBkOEV9sZIzAtW28r0i6nJEgQJqG732Ng1ExfHmRAcVHjCXy09GJdYkmIRx2vhiNP6uj8mcSVYACpnzLBOjoxShSETHwLcYnP3A/F0E7mvqceqC5IySiKZj72iLMC7y9DpUPoMDK/xMcnAc0Lo55wG7wvsfun9wwlvzPlSlUZKCNZtiCuPlzisU4nAjsaz++hpmO5BztKveb2FL2oiVZgampqrMfApl7c31G0IB0QgWd6gUe9nkGYMtpy1WT8RuMmGUJO9kgmTfksJjxwm6jQKRC5rH1n9+5WHfoLkgLt3knG+jkYX45oMddRD68BAurj0CHq3JeBAo/OCwScTprV8tjdORnoceDDcI/QUBLINizZE=";

            // 请求地址
            String reqUrl = "https://graph.baidu.com/upload?uptime=" + uptime;

            // 2. 发送请求
            HttpResponse httpResponse = HttpRequest
                    .post(reqUrl)
                    .form(reqMap)
                    .header("Acs-Token", acsToken)
                    .timeout(10 * 1000)
                    .execute();
            if (httpResponse.getStatus() != HttpStatus.HTTP_OK) {
                throw new BusinessException(ErrorCode.OPERATION_ERROR, "百度接口调用失败");
            }

            // 3. 解析响应
            String body = httpResponse.body();
            Map<String, Object> result = JSONUtil.toBean(body, Map.class);

            if (result == null || !Integer.valueOf(0).equals(result.get("status"))) {
                throw new BusinessException(ErrorCode.OPERATION_ERROR, "百度接口调用失败");
            }

            Map<String, Object> data = (Map<String, Object>) result.get("data");
            String targetUrl = URLUtil.decode((String) data.get("url"), StandardCharsets.UTF_8);

            if (StrUtil.isBlank(targetUrl)) {
                throw new BusinessException(ErrorCode.OPERATION_ERROR, "接口调用失败，未返回有效地址");
            }
            return targetUrl;
        } catch (Exception e) {
            log.error(String.valueOf(e));
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "百度接口调用失败");
        }
    }

    // 核心正则：匹配 "firstUrl":"https://xxx..." 格式，捕获URL值
    // 解释：
    // "firstUrl" → 匹配固定键名
    // \s*:\s*   → 允许键名和冒号之间有任意空格（如 "firstUrl" : "xxx"）
    // "([^"]+)" → 捕获双引号内的URL（[^"]+ 表示“非双引号的任意字符”，避免多匹配）
    private static final Pattern FIRST_URL_PATTERN = Pattern.compile(
            "\"firstUrl\"\\s*:\\s*\"([^\"]+)\"",
            Pattern.CASE_INSENSITIVE  // 可选：忽略大小写（如"FirstUrl"，实际一般用小写）
    );

    /**
     * 静态方法：传入网址，直接正则匹配firstUrl
     * @param url 目标网址
     * @return firstUrl值（未找到返回null）
     */
    public static String extractFirstUrl(String url) {
        try {
            // 1. Jsoup发送请求，获取网页完整内容（一行代码）
            String pageContent = Jsoup.connect(url)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/116.0.0.0 Safari/537.36")
                    .timeout((int) TimeUnit.SECONDS.toMillis(15))
                    .get()
                    .html();  // 获取完整HTML内容

            // 2. 正则匹配firstUrl
            Matcher matcher = FIRST_URL_PATTERN.matcher(pageContent);
            if (matcher.find()) {
                // group(1)：获取正则中()捕获的内容（即URL值）
                return unescapeUrl(matcher.group(1));
            } else {
                System.err.println("未匹配到firstUrl");
                return null;
            }

        } catch (IOException e) {
            System.err.println("请求或解析失败：" + e.getMessage());
            return null;
        }
    }

    // 正则：匹配URL中的反斜杠转义（如 \/ 转 /，\" 转 " 等）
    // 原理：匹配所有"反斜杠+任意字符"，只保留后面的字符（去掉反斜杠）
    private static final Pattern ESCAPE_PATTERN = Pattern.compile("\\\\(.)");

    /**
     * 去除URL中的转义字符（主要是反斜杠）
     * @param escapedUrl 包含转义字符的URL（如 https:\/\/xxx.com\/path）
     * @return 处理后的URL（如 https://xxx.com/path）
     */
    public static String unescapeUrl(String escapedUrl) {
        if (escapedUrl == null || escapedUrl.isEmpty()) {
            return escapedUrl;
        }
        // 替换所有 "\x" 为 "x"（x为任意字符，如 \/ → /，\" → "）
        return ESCAPE_PATTERN.matcher(escapedUrl).replaceAll("$1");
    }

    /**
     * 解析URL返回的JSON，提取list为ImageSearchResult列表
     * @param url 包含JSON数据的目标网址
     * @return ImageSearchResult对象列表（解析失败返回空列表）
     */
    public static List<ImageSearchResult> parseImageResults(String url) {
        List<ImageSearchResult> resultList = new ArrayList<>();
        try {
            // 1. 发送HTTP请求获取JSON响应
            String jsonResponse = Jsoup.connect(url)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/116.0.0.0 Safari/537.36")
                    .timeout((int) TimeUnit.SECONDS.toMillis(15))
                    .ignoreContentType(true)  // 关键：忽略内容类型，避免Jsoup解析HTML
                    .execute()
                    .body();

            // 2. 解析JSON根节点
            Map<String, Object> resMap = JSONUtil.toBean(jsonResponse.toString(), Map.class);

            // 3. 检查状态码（0表示成功）
            if (resMap.containsKey("status") && (Integer) resMap.get("status") == 0) {
                // 4. 获取data节点下的list数组
                Map<String, Object> dataMap = JSONUtil.toBean((JSONObject) resMap.get("data"), Map.class);
                JSONArray jsonArray = (JSONArray) dataMap.get("list");
                for (Object o: jsonArray){
                    JSONObject bean = (JSONObject) o;
                    ImageSearchResult imageSearchResult = new ImageSearchResult();
                    imageSearchResult.setThumbUrl(bean.get("thumbUrl").toString());
                    imageSearchResult.setFromUrl(bean.get("fromUrl").toString());
                    imageSearchResult.setObjUrl(bean.get("objUrl").toString());
                    resultList.add(imageSearchResult);
                }

            } else {
                System.err.println("接口返回非成功状态");
            }

        } catch (IOException e) {
            System.err.println("请求或解析失败：" + e.getMessage());
        }
        return resultList;
    }

    public static void main(String[] args) {
//        String imageUrl = "https://i0.hdslb.com/bfs/banner/10d83bb1e0993725350574c00194bedc5bc45997.png";
//        String searchResultUrl = getImagePageUrl(imageUrl);
//        System.out.println(searchResultUrl);
//        String resUrl = extractFirstUrl(searchResultUrl);
//        System.out.println(resUrl);
        parseImageResults("https://graph.baidu.com/ajax/pcsimi?carousel=503&entrance=GENERAL&extUiData%5BisLogoShow%5D=1&inspire=general_pc&limit=30&next=2&render_type=card&session_id=10424096943158206384&sign=126d2445a20624c656a1201756709962&tk=1020d&tpl_from=pc");
    }
}
