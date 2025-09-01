package com.qiushui.qiu01picturebackend.api.imageSearch;

import com.qiushui.qiu01picturebackend.api.imageSearch.model.ImageSearchResult;
import com.qiushui.qiu01picturebackend.api.imageSearch.sub.GetImagePageUrlApi;

import java.util.List;

/**
 * @author qiu
 * @version 1.0
 * @className ImageSearchApiFacade
 * @packageName com.qiushui.qiu01picturebackend.api.imageSearch
 * @Description
 * @date 2025/9/1 15:36
 * @since 1.0
 */
public class ImageSearchApiFacade {

    public static List<ImageSearchResult> searchImage(String imageUrl){
        String imagePageUrl = GetImagePageUrlApi.getImagePageUrl(imageUrl);
        String firstUrl = GetImagePageUrlApi.extractFirstUrl(imagePageUrl);
        List<ImageSearchResult> imageSearchResults = GetImagePageUrlApi.parseImageResults(firstUrl);
        return imageSearchResults;
    }

    public static void main(String[] args) {
        List<ImageSearchResult> imageSearchResults = searchImage("https://mms2.baidu.com/it/u=2224072828,2498710805&fm=253&app=138&f=PNG?w=373&h=87");
        System.out.println(imageSearchResults.get(0));
    }
}
