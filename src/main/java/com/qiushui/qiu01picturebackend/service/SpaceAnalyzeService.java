package com.qiushui.qiu01picturebackend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.qiushui.qiu01picturebackend.model.dto.space.analyze.SpaceCategoryAnalyzeRequest;
import com.qiushui.qiu01picturebackend.model.dto.space.analyze.SpaceSizeAnalyzeRequest;
import com.qiushui.qiu01picturebackend.model.dto.space.analyze.SpaceTagAnalyzeRequest;
import com.qiushui.qiu01picturebackend.model.dto.space.analyze.SpaceUsageAnalyzeRequest;
import com.qiushui.qiu01picturebackend.model.entity.Space;
import com.qiushui.qiu01picturebackend.model.entity.User;
import com.qiushui.qiu01picturebackend.model.vo.space.analyze.SpaceCategoryAnalyzeResponse;
import com.qiushui.qiu01picturebackend.model.vo.space.analyze.SpaceSizeAnalyzeResponse;
import com.qiushui.qiu01picturebackend.model.vo.space.analyze.SpaceTagAnalyzeResponse;
import com.qiushui.qiu01picturebackend.model.vo.space.analyze.SpaceUsageAnalyzeResponse;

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

    List<SpaceSizeAnalyzeResponse> getSpaceSizeAnalyze(SpaceSizeAnalyzeRequest spaceSizeAnalyzeRequest, User loginUser);
}
