package com.qiushui.qiu01picturebackend.controller;

import cn.hutool.core.util.ObjUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.qiushui.qiu01picturebackend.annotation.UserAuthCheck;
import com.qiushui.qiu01picturebackend.api.aliyunai.model.ImageExpansionQueryResponse;
import com.qiushui.qiu01picturebackend.api.aliyunai.model.ImageExpansionResponse;
import com.qiushui.qiu01picturebackend.api.imageSearch.ImageSearchApiFacade;
import com.qiushui.qiu01picturebackend.api.imageSearch.model.ImageSearchResult;
import com.qiushui.qiu01picturebackend.common.BaseResponse;
import com.qiushui.qiu01picturebackend.exception.BusinessException;
import com.qiushui.qiu01picturebackend.exception.ErrorCode;
import com.qiushui.qiu01picturebackend.manager.auth.SpaceUserAuthManager;
import com.qiushui.qiu01picturebackend.manager.auth.StpKit;
import com.qiushui.qiu01picturebackend.manager.auth.annotation.SaSpacePictureCheckPermission;
import com.qiushui.qiu01picturebackend.manager.auth.model.SpaceUserPermissionConstant;
import com.qiushui.qiu01picturebackend.manager.cache.LocalCacheStringManager;
import com.qiushui.qiu01picturebackend.manager.cache.RedisStringManager;
import com.qiushui.qiu01picturebackend.model.dto.DeleteRequest;
import com.qiushui.qiu01picturebackend.model.dto.picture.*;
import com.qiushui.qiu01picturebackend.model.entity.Picture;
import com.qiushui.qiu01picturebackend.model.entity.Space;
import com.qiushui.qiu01picturebackend.model.entity.User;
import com.qiushui.qiu01picturebackend.model.enums.PictureReviewStatusEnum;
import com.qiushui.qiu01picturebackend.model.enums.UserRoleEnum;
import com.qiushui.qiu01picturebackend.model.vo.PictureTagCategory;
import com.qiushui.qiu01picturebackend.model.vo.PictureVO;
import com.qiushui.qiu01picturebackend.service.PictureService;
import com.qiushui.qiu01picturebackend.service.SpaceService;
import com.qiushui.qiu01picturebackend.service.UserService;
import com.qiushui.qiu01picturebackend.utils.ResultUtils;
import com.qiushui.qiu01picturebackend.utils.ThrowUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.util.DigestUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static com.qiushui.qiu01picturebackend.utils.PictureConstant.*;
import static com.qiushui.qiu01picturebackend.utils.UserConstant.ADMIN_ROLE_STR;

/**
 * @author qiu
 * @version 1.0
 * @className FileController
 * @packageName com.qiushui.qiu01picturebackend.controller
 * @Description
 * @date 2025/6/30 19:30
 * @since 1.0
 */
@RestController
@RequestMapping("/picture")
@Slf4j
public class PictureController {

    /**
     * 空间服务
     */
    @Resource
    private SpaceService spaceService;

    /**
     * 用户服务
     */
    @Resource
    private UserService userService;

    /**
     * 图片服务
     */
    @Resource
    private PictureService pictureService;

    /**
     * 空间权限管理
     */
    @Resource
    private SpaceUserAuthManager spaceUserAuthManager;

    /**
     * redis
     */
    @Resource
    private StringRedisTemplate stringRedisTemplate;

    /**
     * 本地缓存构造
     */
    private final Cache<String, String> LOCAL_CACHE = Caffeine.newBuilder()
            .initialCapacity(1024) // 初始容量
            .maximumSize(10_000L) // 最大条数
            .expireAfterWrite(Duration.ofMinutes(5)) // 过期时间
            .build();

    /**
     * [管理员] 上传图片
     *
     * @param multipartFile        文件流
     * @param pictureUploadRequest 文件上传信息
     * @param request              网络请求
     * @return 请求结果
     */
//    @UserAuthCheck(needRole = ADMIN_ROLE_STR)
    @SaSpacePictureCheckPermission(value = SpaceUserPermissionConstant.PICTURE_UPLOAD)
    @PostMapping("/upload")
    public BaseResponse<PictureVO> uploadPicture(@RequestPart("file") MultipartFile multipartFile, PictureUploadRequest pictureUploadRequest, HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        ThrowUtils.throwIf(ObjUtil.hasNull(multipartFile, pictureUploadRequest, loginUser), ErrorCode.PARAMS_ERROR);

        PictureVO pictureVO = pictureService.uploadPicture(multipartFile,
                pictureUploadRequest.getId(), loginUser.getId(), null, pictureUploadRequest.getSpaceId());
        return ResultUtils.success(pictureVO);
    }


    /**
     * 通过url上传文件
     *
     * @param pictureUploadRequest 上传请求
     * @param request              网络请求
     * @return 请求结果
     */
    @SaSpacePictureCheckPermission(value = SpaceUserPermissionConstant.PICTURE_UPLOAD)
    @PostMapping("/upload/url")
    public BaseResponse<PictureVO> uploadPictureByUrl(@RequestBody PictureUploadRequest pictureUploadRequest, HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        ThrowUtils.throwIf(ObjUtil.hasNull(pictureUploadRequest, loginUser), ErrorCode.PARAMS_ERROR);

        PictureVO pictureVO = pictureService.uploadPicture(pictureUploadRequest.getFileUrl(),
                pictureUploadRequest.getId(), loginUser.getId(), null, pictureUploadRequest.getSpaceId());
        return ResultUtils.success(pictureVO);
    }

    /**
     * 删除图片
     *
     * @param deleteRequest 删除请求
     * @param request       请求对象
     * @return 是否删除成功
     */
    @SaSpacePictureCheckPermission(value = SpaceUserPermissionConstant.PICTURE_DELETE)
    @PostMapping("/delete")
    public BaseResponse<Boolean> deletePicture(@RequestBody DeleteRequest deleteRequest, HttpServletRequest request) {
        Long picId = deleteRequest.getId();
        ThrowUtils.throwIf(deleteRequest == null || picId == null || picId <= 0, ErrorCode.PARAMS_ERROR);

        pictureService.deletePicture(userService.getLoginUser(request), picId);

        return ResultUtils.success(true);
    }

    /**
     * [管理员]更新图片参数
     *
     * @param updateRequest 更新请求
     * @return 是否成功
     */
    @UserAuthCheck(needRole = ADMIN_ROLE_STR)
    @PostMapping("/update")
    public BaseResponse<Boolean> updatePicture(@RequestBody PictureUpdateRequest updateRequest, HttpServletRequest request) {
        ThrowUtils.throwIf(updateRequest == null || updateRequest.getId() <= 0, ErrorCode.PARAMS_ERROR);

        // 转换参数
        Picture picture = new Picture();
        BeanUtils.copyProperties(updateRequest, picture);
        // 转换tag
        picture.setTags(JSONUtil.toJsonStr(updateRequest.getTags()));

        pictureService.updatePicture(picture, userService.getLoginUser(request).getId());

        return ResultUtils.success(true);
    }

    /**
     * [管理员]获取图片
     *
     * @param id 图片id
     * @return 图片对象
     */
    @GetMapping("/get")
    @UserAuthCheck(needRole = ADMIN_ROLE_STR)
    public BaseResponse<Picture> getPictureById(Long id) {
        ThrowUtils.throwIf(id == null || id <= 0, ErrorCode.PARAMS_ERROR);

        Picture picture = pictureService.getById(id);
        ThrowUtils.throwIf(picture == null, ErrorCode.NOT_FOUND_ERROR);

        return ResultUtils.success(picture);
    }

    /**
     * 获取图片
     *
     * @param id      图片id
     * @param request 请求
     * @return 图片对象
     */
    @GetMapping("/get/vo")
    public BaseResponse<PictureVO> getPictureVOById(Long id, HttpServletRequest request) {
        ThrowUtils.throwIf(id == null || id <= 0, ErrorCode.PARAMS_ERROR);

        Picture picture = pictureService.getById(id);
        ThrowUtils.throwIf(picture == null, ErrorCode.NOT_FOUND_ERROR);

        // 普通用户无法获取到未过审的图片
        boolean reviewCondition = PictureReviewStatusEnum.PASS.equals(PictureReviewStatusEnum.getEnumByValue(picture.getReviewStatus()));
        boolean authCondition = false;
        User loginUser = userService.getLoginUser(request);
        try {
            authCondition = UserRoleEnum.ADMIN.equals(UserRoleEnum.getEnumByValue(loginUser.getUserRole()));
        } catch (BusinessException e) {
            // 未登录但是不拦截
        }

        // 空间权限校验
        if (picture.getSpaceId() != null) {
            // 自己的空间可以在未审核的情况下查看图片
//            pictureService.checkSpacePictureAuth(loginUser, picture);
            // FIX在这里使用sa-token进行权限改造
            boolean hasPermission = StpKit.SPACE.hasPermission(SpaceUserPermissionConstant.PICTURE_VIEW);
            ThrowUtils.throwIf(!hasPermission, ErrorCode.NO_AUTH_ERROR);
        } else {
            // 公共图库必须通过审核或者有管理员权限
            ThrowUtils.throwIf(!reviewCondition && !authCondition, ErrorCode.NO_AUTH_ERROR, "请等待图片审核通过");
        }

        // 添加权限参数
        PictureVO pictureVO = pictureService.getPictureVO(picture);
        Space space = spaceService.getById(picture.getSpaceId());
        pictureVO.setPermissionList(spaceUserAuthManager.getPermissionList(space, loginUser));

        return ResultUtils.success(pictureVO);
    }


    /**
     * [管理员] 查询图片信息并分页
     *
     * @param pictureQueryRequest 查询条件
     * @return 查询到的分页
     */
    @PostMapping("/list/page")
    @UserAuthCheck(needRole = ADMIN_ROLE_STR)
    public BaseResponse<Page<Picture>> listPictureByPage(@RequestBody PictureQueryRequest pictureQueryRequest) {
        ThrowUtils.throwIf(pictureQueryRequest == null, ErrorCode.PARAMS_ERROR);

        long currentPage = pictureQueryRequest.getCurrent();
        long pageSize = pictureQueryRequest.getPageSize();

        ThrowUtils.throwIf(currentPage < 0 || pageSize <= 0, ErrorCode.PARAMS_ERROR);
        Page<Picture> pageForPicture = pictureService.page(new Page<>(currentPage, pageSize),
                pictureService.getLambdaQueryWrapper(pictureQueryRequest));

        return ResultUtils.success(pageForPicture);
    }

    /**
     * 查询图片信息并分页(添加redis缓存)
     *
     * @param pictureQueryRequest 查询条件
     * @return 查询到的分页
     */
    @PostMapping("/list/page/vo/cache")
    public BaseResponse<Page<PictureVO>> listPictureVOByPageUsingCache(@RequestBody PictureQueryRequest pictureQueryRequest) {
        ThrowUtils.throwIf(pictureQueryRequest == null, ErrorCode.PARAMS_ERROR);

        long currentPage = pictureQueryRequest.getCurrent();
        long pageSize = pictureQueryRequest.getPageSize();
        ThrowUtils.throwIf(currentPage < 0 || pageSize <= 0, ErrorCode.PARAMS_ERROR);

        // 限制爬虫
        ThrowUtils.throwIf(pageSize > 20, ErrorCode.PARAMS_ERROR);

        // 重要！给普通用户添加只查看审核通过的信息限制
        pictureQueryRequest.setReviewStatus(PictureReviewStatusEnum.PASS.getValue());


        // 构建缓存查询
        String queryCondition = JSONUtil.toJsonStr(pictureQueryRequest);
        String hashKey = DigestUtils.md5DigestAsHex(queryCondition.getBytes());
        String redisKey = String.format(PICTURE_KEY_PREFIX_IN_REDIS + "listPictureVOByPage:%s", hashKey);
        // 操作redis
        ValueOperations<String, String> opsForValue = stringRedisTemplate.opsForValue();
        String cacheValue = opsForValue.get(redisKey);
        if (cacheValue != null) {
            // 缓存命中
            Page cachePage = JSONUtil.toBean(cacheValue, Page.class);
            return ResultUtils.success(cachePage);
        }

        // 数据库查询
        Page<PictureVO> pictureVOPage = pictureService.listPictureVOByPage(pictureQueryRequest);

        // 缓存未命中时
        String newCacheValue = JSONUtil.toJsonStr(pictureVOPage);
        long cacheExpireTime = PICTURE_KEY_EXPIRE_IN_REDIS + RandomUtil.randomLong(0, PICTURE_KEY_EXPIRE_IN_REDIS);
        opsForValue.set(redisKey, newCacheValue, cacheExpireTime, TimeUnit.SECONDS);

        return ResultUtils.success(pictureVOPage);
    }

    /**
     * 本地缓存优化
     *
     * @param pictureQueryRequest 查询请求
     * @return 分页结果
     */
    @PostMapping("/list/page/vo/local_cache")
    public BaseResponse<Page<PictureVO>> listPictureVOByPageUsingLocalCache(@RequestBody PictureQueryRequest pictureQueryRequest) {
        ThrowUtils.throwIf(pictureQueryRequest == null, ErrorCode.PARAMS_ERROR);

        long currentPage = pictureQueryRequest.getCurrent();
        long pageSize = pictureQueryRequest.getPageSize();
        ThrowUtils.throwIf(currentPage < 0 || pageSize <= 0, ErrorCode.PARAMS_ERROR);

        // 限制爬虫
        ThrowUtils.throwIf(pageSize > 20, ErrorCode.PARAMS_ERROR);

        // 重要！给普通用户添加只查看审核通过的信息限制
        pictureQueryRequest.setReviewStatus(PictureReviewStatusEnum.PASS.getValue());


        // 构建缓存查询
        String queryCondition = JSONUtil.toJsonStr(pictureQueryRequest);
        String hashKey = DigestUtils.md5DigestAsHex(queryCondition.getBytes());
        String localCacheKey = String.format("listPictureVOByPage:%s", hashKey);
        // 操作本地缓存
        String cacheValue = LOCAL_CACHE.getIfPresent(localCacheKey);
        if (cacheValue != null) {
            // 缓存命中
            Page cachePage = JSONUtil.toBean(cacheValue, Page.class);
            return ResultUtils.success(cachePage);
        }

        // 数据库查询
        Page<PictureVO> pictureVOPage = pictureService.listPictureVOByPage(pictureQueryRequest);

        // 缓存未命中时
        String newCacheValue = JSONUtil.toJsonStr(pictureVOPage);
        LOCAL_CACHE.put(localCacheKey, newCacheValue);

        return ResultUtils.success(pictureVOPage);
    }

    @Resource
    private RedisStringManager<PictureQueryRequest, Page> redisStringManagerForListPicture;

    @PostMapping("/list/page/vo/new_redis")
    public BaseResponse<Page<PictureVO>> listPictureVOByPageUsingNewRedis(@RequestBody PictureQueryRequest pictureQueryRequest) {
        ThrowUtils.throwIf(pictureQueryRequest == null, ErrorCode.PARAMS_ERROR);

        long currentPage = pictureQueryRequest.getCurrent();
        long pageSize = pictureQueryRequest.getPageSize();
        ThrowUtils.throwIf(currentPage < 0 || pageSize <= 0, ErrorCode.PARAMS_ERROR);

        // 限制爬虫
        ThrowUtils.throwIf(pageSize > 20, ErrorCode.PARAMS_ERROR);

        // 重要！给普通用户添加只查看审核通过的信息限制
        pictureQueryRequest.setReviewStatus(PictureReviewStatusEnum.PASS.getValue());

        // 构建缓存查询
        Page<PictureVO> pictureVOPage = redisStringManagerForListPicture.get(
                pictureQueryRequest, pictureService::listPictureVOByPage, Page.class);

        return ResultUtils.success(pictureVOPage);
    }


    @Resource
    private LocalCacheStringManager<PictureQueryRequest, Page> localCacheStringManagerForListPicture;

    @PostMapping("/list/page/vo/new_local")
    public BaseResponse<Page<PictureVO>> listPictureVOByPageUsingNewLocal(@RequestBody PictureQueryRequest pictureQueryRequest) {
        ThrowUtils.throwIf(pictureQueryRequest == null, ErrorCode.PARAMS_ERROR);

        long currentPage = pictureQueryRequest.getCurrent();
        long pageSize = pictureQueryRequest.getPageSize();
        ThrowUtils.throwIf(currentPage < 0 || pageSize <= 0, ErrorCode.PARAMS_ERROR);

        // 限制爬虫
        ThrowUtils.throwIf(pageSize > 20, ErrorCode.PARAMS_ERROR);

        // 重要！给普通用户添加只查看审核通过的信息限制
        pictureQueryRequest.setReviewStatus(PictureReviewStatusEnum.PASS.getValue());

        // 构建缓存查询
        Page<PictureVO> pictureVOPage = localCacheStringManagerForListPicture.get(
                pictureQueryRequest, pictureService::listPictureVOByPage, Page.class);

        return ResultUtils.success(pictureVOPage);
    }


    /**
     * 查询图片信息并分页
     *
     * @param pictureQueryRequest 查询条件
     * @return 查询到的分页
     */
    @PostMapping("/list/page/vo")
    public BaseResponse<Page<PictureVO>> listPictureVOByPage(@RequestBody PictureQueryRequest pictureQueryRequest, HttpServletRequest request) {
        ThrowUtils.throwIf(pictureQueryRequest == null, ErrorCode.PARAMS_ERROR);

        long currentPage = pictureQueryRequest.getCurrent();
        long pageSize = pictureQueryRequest.getPageSize();
        ThrowUtils.throwIf(currentPage < 0 || pageSize <= 0, ErrorCode.PARAMS_ERROR);

        // 限制爬虫
        ThrowUtils.throwIf(pageSize > 20, ErrorCode.PARAMS_ERROR);

        if (pictureQueryRequest.getSpaceId() == null) {
            // 重要！给普通用户添加只查看审核通过的信息限制
            pictureQueryRequest.setReviewStatus(PictureReviewStatusEnum.PASS.getValue());
        } else {
            // 校验指定查询空间的权限
//            pictureService.checkSpaceAuth(userService.getLoginUser(request), pictureQueryRequest.getSpaceId());


            // 这里要用sa-token实现权限校验
            boolean hasPermission = StpKit.SPACE.hasPermission(SpaceUserPermissionConstant.PICTURE_VIEW);
            ThrowUtils.throwIf(!hasPermission, ErrorCode.NO_AUTH_ERROR);
        }

        Page<PictureVO> pictureVOPage = pictureService.listPictureVOByPage(pictureQueryRequest);

        return ResultUtils.success(pictureVOPage);
    }


    /**
     * 用户编辑图片的接口
     *
     * @param pictureEditRequest 请求参数
     * @param request            请求
     * @return 是否成功
     */
    @SaSpacePictureCheckPermission(value = SpaceUserPermissionConstant.PICTURE_EDIT)
    @PostMapping("/edit")
    public BaseResponse<Boolean> editPicture(@RequestBody PictureEditRequest pictureEditRequest, HttpServletRequest request) {
        ThrowUtils.throwIf(pictureEditRequest == null, ErrorCode.PARAMS_ERROR);


        // 转换参数
        Picture picture = new Picture();
        BeanUtils.copyProperties(pictureEditRequest, picture);
        // 转换tag
        picture.setTags(JSONUtil.toJsonStr(pictureEditRequest.getTags()));

        // 权限校验
        User operator = userService.getLoginUser(request);
//        boolean access = pictureService.hasHandleAuth(pictureEditRequest.getId(), operator.getId());
//        ThrowUtils.throwIf(!access, ErrorCode.NO_AUTH_ERROR);
        // 修改
//        pictureService.checkSpacePictureAuth(operator, pictureService.getById(picture.getId()));

        pictureService.updatePicture(picture, operator.getId());

        return ResultUtils.success(true);
    }

    /**
     * 首页展示的标签和分类
     *
     * @return 标签和分类信息对象
     */
    @PostMapping("/tag_category")
    public BaseResponse<PictureTagCategory> listPictureTagCategory() {
        PictureTagCategory pictureTagCategory = new PictureTagCategory();
        List<String> tagList = PICTURE_TAG_LIST;
        List<String> categoryList = PICTURE_CATEGORY_LIST;
        pictureTagCategory.setTagList(tagList);
        pictureTagCategory.setCategoryList(categoryList);
        return ResultUtils.success(pictureTagCategory);
    }

    /**
     * 管理员审核图片
     *
     * @param pictureReviewRequest 审核结果更新请求
     * @param request              网络请求
     * @return 请求结果
     */
    @UserAuthCheck(needRole = ADMIN_ROLE_STR)
    @PostMapping("/review")
    public BaseResponse<Boolean> pictureReview(@RequestBody PictureReviewRequest pictureReviewRequest, HttpServletRequest request) {
        ThrowUtils.throwIf(pictureReviewRequest == null, ErrorCode.PARAMS_ERROR);
        User reviewer = userService.getLoginUser(request);
        pictureService.doPictureReview(pictureReviewRequest, reviewer);
        return ResultUtils.success(true);
    }

    /**
     * 批量添加图片
     *
     * @param pictureUploadRequest 包含关键字和条数的请求
     * @param request              网络请求
     * @return 成功添加的条数
     */
    @UserAuthCheck(needRole = ADMIN_ROLE_STR)
    @PostMapping("/upload/batch")
    public BaseResponse<Integer> uploadPictureByBatch(@RequestBody PictureUploadByBatchRequest pictureUploadRequest, HttpServletRequest request) {
        ThrowUtils.throwIf(pictureUploadRequest == null, ErrorCode.PARAMS_ERROR);

        int successCount = pictureService.uploadPictureByBatch(
                pictureUploadRequest.getSearchText(),
                pictureUploadRequest.getCount(),
                userService.getLoginUser(request).getId()
        );

        return ResultUtils.success(successCount);
    }

    /**
     * 以图搜图
     *
     * @param searchPictureByPictureRequest 搜图请求
     * @param httpServletRequest            网络请求
     * @return 搜到的图片
     */
    @PostMapping("/search/picture")
    public BaseResponse<List<ImageSearchResult>> searchPictureByPicture(
            @RequestBody SearchPictureByPictureRequest searchPictureByPictureRequest,
            HttpServletRequest httpServletRequest) {
        ThrowUtils.throwIf(ObjUtil.isEmpty(searchPictureByPictureRequest), ErrorCode.PARAMS_ERROR);

        Long id = searchPictureByPictureRequest.getPictureId();
        ThrowUtils.throwIf(ObjUtil.isNull(id) || id < 0, ErrorCode.PARAMS_ERROR);

        Picture picture = pictureService.getById(id);
        ThrowUtils.throwIf(ObjUtil.isNull(picture), ErrorCode.NOT_FOUND_ERROR);

        String searchUrl = StrUtil.isBlank(picture.getThumbnailUrl()) ? picture.getUrl() : picture.getThumbnailUrl();
        List<ImageSearchResult> imageSearchResults = ImageSearchApiFacade.searchImage(searchUrl);
        return ResultUtils.success(imageSearchResults);
    }

    @PostMapping("/search/color")
    @SaSpacePictureCheckPermission(value = SpaceUserPermissionConstant.PICTURE_VIEW)
    public BaseResponse<List<PictureVO>> searchPictureByColor(
            @RequestBody SearchPictureByColorRequest searchPictureByColorRequest,
            HttpServletRequest httpServletRequest) {
        ThrowUtils.throwIf(ObjUtil.isEmpty(searchPictureByColorRequest), ErrorCode.PARAMS_ERROR);

        Long spaceId = searchPictureByColorRequest.getSpaceId();
        ThrowUtils.throwIf(ObjUtil.isNull(spaceId) || spaceId < 0, ErrorCode.PARAMS_ERROR);

        List<PictureVO> pictureVOList = pictureService.searchPictureByColor(spaceId,
                searchPictureByColorRequest.getPicColor(), userService.getLoginUser(httpServletRequest));
        return ResultUtils.success(pictureVOList);
    }

    /**
     * 批量编辑照片
     *
     * @param pictureEditByBatchRequest
     * @param httpServletRequest
     * @return
     */
    @PostMapping("/edit/batch")
    @SaSpacePictureCheckPermission(value = SpaceUserPermissionConstant.PICTURE_EDIT)
    public BaseResponse<Boolean> editPictureByBatch(
            @RequestBody PictureEditByBatchRequest pictureEditByBatchRequest,
            HttpServletRequest httpServletRequest) {
        ThrowUtils.throwIf(ObjUtil.isNull(pictureEditByBatchRequest), ErrorCode.PARAMS_ERROR);

        pictureService.editPictureByBatch(pictureEditByBatchRequest, userService.getLoginUser(httpServletRequest));

        return ResultUtils.success(true);
    }

    /**
     * 创建扩图任务
     * @param pictureExpansionTaskRequest
     * @param httpServletRequest
     * @return
     */
    @PostMapping("/ai/out_painting/create_task")
    @SaSpacePictureCheckPermission(value = SpaceUserPermissionConstant.PICTURE_EDIT)
    public BaseResponse<ImageExpansionResponse> outPaintingCreateTask(
            @RequestBody PictureExpansionTaskRequest pictureExpansionTaskRequest,
            HttpServletRequest httpServletRequest) {
        ThrowUtils.throwIf(ObjUtil.isNull(pictureExpansionTaskRequest), ErrorCode.PARAMS_ERROR);

        ImageExpansionResponse pictureOutPaintingTask = pictureService.createPictureOutPaintingTask(
                pictureExpansionTaskRequest, userService.getLoginUser(httpServletRequest));

        return ResultUtils.success(pictureOutPaintingTask);
    }

    /**
     * 获取扩图任务
     * @param taskId 任务id
     * @param httpServletRequest
     * @return
     */
    @GetMapping("/ai/out_painting/get_task")
    @SaSpacePictureCheckPermission(value = SpaceUserPermissionConstant.PICTURE_EDIT)
    public BaseResponse<ImageExpansionQueryResponse> getOutPaintingTask(
            String taskId,
            HttpServletRequest httpServletRequest) {
        ThrowUtils.throwIf(ObjUtil.isNull(taskId), ErrorCode.PARAMS_ERROR);

        ImageExpansionQueryResponse pictureOutPaintingTask = pictureService.getPictureOutPaintingTask(taskId);

        return ResultUtils.success(pictureOutPaintingTask);
    }
}
