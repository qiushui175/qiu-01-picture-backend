package com.qiushui.qiu01picturebackend.service.impl;

import cn.hutool.core.util.ObjUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qiushui.qiu01picturebackend.exception.BusinessException;
import com.qiushui.qiu01picturebackend.exception.ErrorCode;
import com.qiushui.qiu01picturebackend.manager.auth.StpKit;
import com.qiushui.qiu01picturebackend.manager.auth.model.SpaceUserPermissionConstant;
import com.qiushui.qiu01picturebackend.mapper.SpaceMapper;
import com.qiushui.qiu01picturebackend.model.dto.space.analyze.*;
import com.qiushui.qiu01picturebackend.model.entity.Picture;
import com.qiushui.qiu01picturebackend.model.entity.Space;
import com.qiushui.qiu01picturebackend.model.entity.User;
import com.qiushui.qiu01picturebackend.model.vo.space.analyze.*;
import com.qiushui.qiu01picturebackend.service.PictureService;
import com.qiushui.qiu01picturebackend.service.SpaceAnalyzeService;
import com.qiushui.qiu01picturebackend.service.SpaceService;
import com.qiushui.qiu01picturebackend.service.UserService;
import com.qiushui.qiu01picturebackend.utils.ThrowUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author qiu
 * @version 1.0
 * @className SpaceAnalyzeServiceImpl
 * @packageName com.qiushui.qiu01picturebackend.service.impl
 * @Description
 * @date 2025/9/3 15:59
 * @since 1.0
 */

@Service
public class SpaceAnalyzeServiceImpl extends ServiceImpl<SpaceMapper, Space> implements SpaceAnalyzeService {
    @Resource
    private UserService userService;

    @Resource
    private SpaceService spaceService;

    @Resource
    private PictureService pictureService;

    /**
     * 校验空间权限
     *
     * @param spaceAnalyzeRequest 请求
     * @param loginUser           登录用户
     */
    private void checkSpaceAnalyzeAuth(SpaceAnalyzeRequest spaceAnalyzeRequest, User loginUser) {
        ThrowUtils.throwIf(spaceAnalyzeRequest == null || loginUser == null, ErrorCode.PARAMS_ERROR);

        Long spaceId = spaceAnalyzeRequest.getSpaceId();
        boolean queryPublic = spaceAnalyzeRequest.isQueryPublic();
        boolean queryAll = spaceAnalyzeRequest.isQueryAll();
        boolean isAdmin = userService.isAdmin(loginUser);
        if (isAdmin) return;
        if (queryAll || queryPublic) {
            // 全空间分析要管理员权限
            ThrowUtils.throwIf(!isAdmin, ErrorCode.NO_AUTH_ERROR);
        } else {
            // 独立空间分析要空间权限或者管理员权限
            boolean hasPermission = StpKit.SPACE.hasPermission(SpaceUserPermissionConstant.PICTURE_EDIT);
            ThrowUtils.throwIf(!hasPermission, ErrorCode.NO_AUTH_ERROR);
//            ThrowUtils.throwIf(!spaceService.hasHandleAuth(spaceId, loginUser), ErrorCode.NO_AUTH_ERROR);
        }
    }

    private void fillAnalyzeQueryWrapper(SpaceAnalyzeRequest spaceAnalyzeRequest, QueryWrapper<Picture> queryWrapper) {
        // 全空间分析
        boolean queryAll = spaceAnalyzeRequest.isQueryAll();
        if (queryAll) {
            return;
        }

        // 分析公共空间
        boolean queryPublic = spaceAnalyzeRequest.isQueryPublic();
        if (queryPublic) {
            queryWrapper.isNull("spaceId");
            return;
        }

        // 分析特定空间
        Long spaceId = spaceAnalyzeRequest.getSpaceId();
        if (spaceId != null) {
            queryWrapper.eq("spaceId", spaceId);
            return;
        }
        throw new BusinessException(ErrorCode.PARAMS_ERROR, "未指定空间");
    }

    @Override
    public SpaceUsageAnalyzeResponse getSpaceUsageAnalyze(SpaceUsageAnalyzeRequest spaceUsageAnalyzeRequest, User loginUser) {

        // 1. 参数校验
        ThrowUtils.throwIf(spaceUsageAnalyzeRequest == null || loginUser == null, ErrorCode.PARAMS_ERROR);

        // 2.权限校验
        checkSpaceAnalyzeAuth(spaceUsageAnalyzeRequest, loginUser);

        Long spaceId = spaceUsageAnalyzeRequest.getSpaceId();
        boolean queryPublic = spaceUsageAnalyzeRequest.isQueryPublic();
        boolean queryAll = spaceUsageAnalyzeRequest.isQueryAll();

        SpaceUsageAnalyzeResponse result = new SpaceUsageAnalyzeResponse();

        // 如果是全部空间或者公共图库，则要查询picture表
        if (queryPublic || queryAll) {
            QueryWrapper<Picture> queryWrapper = new QueryWrapper<>();
            queryWrapper.select("picSize");
            // 补充查询条件
            fillAnalyzeQueryWrapper(spaceUsageAnalyzeRequest, queryWrapper);
            // 获取结果值而不是获取结果对象,优化资源使用
            List<Object> objects = pictureService.getBaseMapper().selectObjs(queryWrapper);
            long userCount = objects.size();
            long usedSize = objects.stream().mapToLong(e -> (Long) e).sum();

            // 封装结果
            result.setUsedSize(usedSize);
            result.setUsedCount(userCount);
        } else {
            // 特定空间
            Space space = spaceService.getById(spaceId);

            result.setUsedSize(space.getTotalSize());
            result.setMaxSize(space.getMaxSize());
            result.setUsedCount(space.getTotalCount());
            result.setMaxCount(space.getMaxCount());

            result.setSizeUsageRatio(space.getTotalSize() * 1.0 / space.getMaxSize());
            result.setCountUsageRatio(space.getTotalCount() * 1.0 / space.getMaxCount());
        }

        return result;
    }

    @Override
    public List<SpaceCategoryAnalyzeResponse> getSpaceCategoryAnalyze(SpaceCategoryAnalyzeRequest spaceCategoryAnalyzeRequest, User loginUser) {
        // 前置检查和条件获取
        QueryWrapper<Picture> queryWrapper = preCheckAndGetQueryWrapper(spaceCategoryAnalyzeRequest, loginUser);

        queryWrapper.select("category", "count(*) as count", "sum(picSize) as totalSize")
                .groupBy("category");

        // 4.查询
        List<SpaceCategoryAnalyzeResponse> analyzeResponseList = pictureService.getBaseMapper().selectMaps(queryWrapper)
                .stream().map(
                        result -> {
                            String category = (String) result.get("category");
                            Long count = ((Number) result.get("count")).longValue();
                            Long totalSize = ((Number) result.get("totalSize")).longValue();
                            return new SpaceCategoryAnalyzeResponse(category, count, totalSize);
                        }
                ).collect(Collectors.toList());

        return analyzeResponseList;
    }

    @Override
    public List<SpaceTagAnalyzeResponse> getSpaceTagAnalyze(SpaceTagAnalyzeRequest spaceTagAnalyzeRequest, User loginUser) {

        // 前置检查和条件获取
        QueryWrapper<Picture> queryWrapper = preCheckAndGetQueryWrapper(spaceTagAnalyzeRequest, loginUser);

        queryWrapper.select("tags");
        List<String> tagJsonList = pictureService.getBaseMapper().selectObjs(queryWrapper)
                .stream()
                .filter(ObjUtil::isNotNull)
                .map(Object::toString)
                .collect(Collectors.toList());

        Map<String, Long> collect = tagJsonList.stream()
                .flatMap(jsonStr -> JSONUtil.toList(jsonStr, String.class).stream())
                .collect(Collectors.groupingBy(tag -> tag, Collectors.counting()));

        return collect.entrySet().stream()
                .sorted((e1, e2) -> Long.compare(e1.getValue(), e2.getValue())) // 升序
                .map(entry -> new SpaceTagAnalyzeResponse(entry.getKey(), entry.getValue()))
                .collect(Collectors.toList());
    }

    @Override
    public List<SpaceSizeAnalyzeResponse> getSpaceSizeAnalyze(SpaceSizeAnalyzeRequest spaceSizeAnalyzeRequest, User loginUser) {
        // 前置检查和条件获取
        QueryWrapper<Picture> queryWrapper = preCheckAndGetQueryWrapper(spaceSizeAnalyzeRequest, loginUser);

        queryWrapper.select("picSize");
        List<Long> picSizeList = pictureService.getBaseMapper().selectObjs(queryWrapper)
                .stream()
                .filter(ObjUtil::isNotNull)
                .map(size -> (Long) size)
                .collect(Collectors.toList());
        Map<String, Long> resultMap = splitSizeRange(picSizeList);

        return resultMap.entrySet().stream().map(e -> new SpaceSizeAnalyzeResponse(e.getKey(), e.getValue())).collect(Collectors.toList());
    }

    @Override
    public List<SpaceUserAnalyzeResponse> getSpaceUserAnalyze(SpaceUserAnalyzeRequest spaceUserAnalyzeRequest, User loginUser) {

        // 前置检查和条件获取
        QueryWrapper<Picture> queryWrapper = preCheckAndGetQueryWrapper(spaceUserAnalyzeRequest, loginUser);

        // 是否对特定用户分析
        Long analyzeUserId = spaceUserAnalyzeRequest.getUserId();
        queryWrapper.eq(ObjUtil.isNotNull(analyzeUserId), "userId", analyzeUserId);

        // 分析时段
        String timeDimension = spaceUserAnalyzeRequest.getTimeDimension();
        switch (timeDimension) {
            case "day":
                queryWrapper.select("DATE_FORMAT(createTime, '%Y-%m-%d') as period", "count(*) as count");
                break;
            case "week":
                queryWrapper.select("DATE_FORMAT(createTime, '%Y-%u') as period", "count(*) as count");
                break;
            case "month":
                queryWrapper.select("DATE_FORMAT(createTime, '%Y-%m') as period", "count(*) as count");
                break;
            default:
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "不支持的时间维度");
        }
        // 分组排序
        queryWrapper.groupBy("period").orderByAsc("period");

        List<Map<String, Object>> queryResults = pictureService.getBaseMapper().selectMaps(queryWrapper);

        return queryResults
                .stream()
                .map(oneRecord ->
                        new SpaceUserAnalyzeResponse(
                                (String) oneRecord.get("period"), ((Number) oneRecord.get("count")).longValue()
                        ))
                .collect(Collectors.toList());
    }

    @Override
    public List<Space> getSpaceRankAnalyze(SpaceRankAnalyzeRequest spaceRankAnalyzeRequest, User loginUser) {
        // 1. 参数校验
        ThrowUtils.throwIf(spaceRankAnalyzeRequest == null || loginUser == null, ErrorCode.PARAMS_ERROR);

        // 2.权限校验
        ThrowUtils.throwIf(!userService.isAdmin(loginUser), ErrorCode.NO_AUTH_ERROR);

        // 查询
        QueryWrapper<Space> queryWrapper = new QueryWrapper<>();
        queryWrapper.select("id", "spaceName", "userId", "totalSize")
                .orderByDesc("totalSize")
                .last("limit " + spaceRankAnalyzeRequest.getTopN());

        // 查询并封装
        return spaceService.list(queryWrapper);
    }

    /**
     * 前置校验和获取补全后的QueryWrapper
     *
     * @param spaceAnalyzeRequest 分析请求
     * @param loginUser           登录用户
     * @return 补全信息的QueryWrapper
     */
    private QueryWrapper<Picture> preCheckAndGetQueryWrapper(SpaceAnalyzeRequest spaceAnalyzeRequest, User loginUser) {
        // 1. 参数校验
        ThrowUtils.throwIf(spaceAnalyzeRequest == null || loginUser == null, ErrorCode.PARAMS_ERROR);

        // 2.权限校验
        checkSpaceAnalyzeAuth(spaceAnalyzeRequest, loginUser);

        // 3.构造查询条件
        QueryWrapper<Picture> queryWrapper = new QueryWrapper<>();
        fillAnalyzeQueryWrapper(spaceAnalyzeRequest, queryWrapper);

        return queryWrapper;
    }

    private Map<String, Long> splitSizeRange(List<Long> picSizeList) {
        Map<String, Long> result = new LinkedHashMap<>();

        result.put("<100KB", picSizeList.stream().filter(size -> size < 100 * 1024).count());
        result.put("100KB-500KB", picSizeList.stream().filter(size -> size >= 100 * 1024 && size < 500 * 1024).count());
        result.put("500KB-1MB", picSizeList.stream().filter(size -> size >= 500 * 1024 && size < 1 * 1024 * 1024).count());
        result.put(">1MB", picSizeList.stream().filter(size -> size >= 1 * 1024 * 1024).count());

        return result;
    }
}
