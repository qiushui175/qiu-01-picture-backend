package com.qiushui.qiu01picturebackend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.qiushui.qiu01picturebackend.model.dto.space.analyze.*;
import com.qiushui.qiu01picturebackend.model.entity.Space;
import com.qiushui.qiu01picturebackend.model.entity.User;
import com.qiushui.qiu01picturebackend.model.vo.space.analyze.*;

import java.util.List;

/**
 * @author qiu
 * @version 1.0
 * @className SpaceAnalyzeService
 * @packageName com.qiushui.qiu01picturebackend.service
 * @Description
 * @date 2025/9/3 15:58
 * @since 1.0
 */
public interface SpaceAnalyzeService extends IService<Space> {
    /**
     * 进行使用空间分析
     *
     * @param spaceUsageAnalyzeRequest 使用分析请求
     * @param loginUser                登录用户
     * @return 空间使用结果数据
     */
    SpaceUsageAnalyzeResponse getSpaceUsageAnalyze(SpaceUsageAnalyzeRequest spaceUsageAnalyzeRequest, User loginUser);

    /**
     * 查询每个分类的分析结果
     *
     * @param spaceCategoryAnalyzeRequest 分类分析请求
     * @param loginUser                   登录用户
     * @return 分类分析结果
     */
    List<SpaceCategoryAnalyzeResponse> getSpaceCategoryAnalyze(SpaceCategoryAnalyzeRequest spaceCategoryAnalyzeRequest, User loginUser);

    /**
     * 查询每个标签的分析结果
     *
     * @param spaceTagAnalyzeRequest 标签分析请求
     * @param loginUser              登录用户
     * @return 标签分析结果
     */
    List<SpaceTagAnalyzeResponse> getSpaceTagAnalyze(SpaceTagAnalyzeRequest spaceTagAnalyzeRequest, User loginUser);

    /**
     * 查询图片大小的区间统计
     * @param spaceSizeAnalyzeRequest 大小分析请求
     * @param loginUser 登录用户
     * @return 图片大小区间统计信息
     */
    List<SpaceSizeAnalyzeResponse> getSpaceSizeAnalyze(SpaceSizeAnalyzeRequest spaceSizeAnalyzeRequest, User loginUser);

    /**
     * 获取用户空间上传行为分析
     * @param spaceUserAnalyzeRequest 用户空间上传行为分析请求
     * @param loginUser 登录用户
     * @return 用户空间上传行为分析结果
     */
    List<SpaceUserAnalyzeResponse> getSpaceUserAnalyze(SpaceUserAnalyzeRequest spaceUserAnalyzeRequest, User loginUser);

    /**
     * 获取用户空间使用排名
     * @param spaceRankAnalyzeRequest 空间使用排名请求
     * @param loginUser 登录用户
     * @return
     */
    List<Space> getSpaceRankAnalyze(SpaceRankAnalyzeRequest spaceRankAnalyzeRequest, User loginUser);
}
