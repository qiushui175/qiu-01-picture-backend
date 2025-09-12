package com.qiushui.qiu01picturebackend.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qiushui.qiu01picturebackend.api.aliyunai.AliYunApi;
import com.qiushui.qiu01picturebackend.api.aliyunai.model.CreateImageExpansionRequest;
import com.qiushui.qiu01picturebackend.api.aliyunai.model.ImageExpansionQueryResponse;
import com.qiushui.qiu01picturebackend.api.aliyunai.model.ImageExpansionResponse;
import com.qiushui.qiu01picturebackend.common.SortOrder;
import com.qiushui.qiu01picturebackend.exception.BusinessException;
import com.qiushui.qiu01picturebackend.exception.ErrorCode;
import com.qiushui.qiu01picturebackend.manager.CosManager;
import com.qiushui.qiu01picturebackend.manager.FileManager;
import com.qiushui.qiu01picturebackend.manager.upload.FilePictureUpload;
import com.qiushui.qiu01picturebackend.manager.upload.PictureUploadTemplate;
import com.qiushui.qiu01picturebackend.manager.upload.UrlPictureUpload;
import com.qiushui.qiu01picturebackend.mapper.PictureMapper;
import com.qiushui.qiu01picturebackend.model.dto.picture.*;
import com.qiushui.qiu01picturebackend.model.entity.Picture;
import com.qiushui.qiu01picturebackend.model.entity.Space;
import com.qiushui.qiu01picturebackend.model.entity.User;
import com.qiushui.qiu01picturebackend.model.enums.PictureReviewStatusEnum;
import com.qiushui.qiu01picturebackend.model.enums.UserRoleEnum;
import com.qiushui.qiu01picturebackend.model.vo.PictureVO;
import com.qiushui.qiu01picturebackend.model.vo.UserVO;
import com.qiushui.qiu01picturebackend.service.PictureService;
import com.qiushui.qiu01picturebackend.service.SpaceService;
import com.qiushui.qiu01picturebackend.service.UserService;
import com.qiushui.qiu01picturebackend.utils.ColorUtils;
import com.qiushui.qiu01picturebackend.utils.ResultUtils;
import com.qiushui.qiu01picturebackend.utils.ThrowUtils;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import javax.annotation.Resource;
import java.awt.*;
import java.io.IOException;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

import static com.qiushui.qiu01picturebackend.utils.PictureConstant.*;

/**
 * @author 秋水丶
 * @description 针对表【picture(图片)】的数据库操作Service实现
 * @createDate 2025-07-01 15:05:17
 */
@Service
@Slf4j
public class PictureServiceImpl extends ServiceImpl<PictureMapper, Picture>
        implements PictureService {

    @Resource
    private FileManager fileManager;

    @Resource
    private UserService userService;

    @Resource
    private FilePictureUpload filePictureUpload;

    @Resource
    private UrlPictureUpload urlPictureUpload;

    @Resource
    private SpaceService spaceService;

    @Resource
    private TransactionTemplate transactionTemplate;

    @Resource
    private AliYunApi aliYunApi;

    @Override
    public PictureVO uploadPicture(Object pictureSource, Long pictureId, Long userId, String setPictureName, Long spaceId) {
        ThrowUtils.throwIf(pictureSource == null, ErrorCode.PARAMS_ERROR);
        Picture cleanInfo = null;
        Picture oldPicture = null;

        if (pictureId != null) {
//            boolean exists = this.lambdaQuery().eq(Picture::getId, pictureId).exists();
            oldPicture = this.getById(pictureId);
            ThrowUtils.throwIf(oldPicture == null, ErrorCode.NOT_FOUND_ERROR, "图片不存在");

            // 否则清理之前的图片对象
            cleanInfo = new Picture();
            BeanUtil.copyProperties(oldPicture, cleanInfo);

            // 校验空间是否相同
            if (spaceId != null && oldPicture.getSpaceId() != null) {
                ThrowUtils.throwIf(ObjUtil.notEqual(spaceId, oldPicture.getSpaceId()), ErrorCode.PARAMS_ERROR, "空间id不一致");
            }
            spaceId = oldPicture.getSpaceId();

        }

        // 校验空间
        if (spaceId != null) {
            // 代表要上传到指定空间
            Space space = spaceService.getById(spaceId);
            ThrowUtils.throwIf(space == null, ErrorCode.PARAMS_ERROR, "空间不存在");
            // 校验权限
//            ThrowUtils.throwIf(!space.getUserId().equals(userId), ErrorCode.NO_AUTH_ERROR);

            // 空间计算
            ThrowUtils.throwIf(
                    space.getMaxCount() <= space.getTotalCount(),
                    ErrorCode.OPERATION_ERROR, "存储数量额度不足"
            );
            ThrowUtils.throwIf(
                    space.getMaxSize() <= space.getTotalSize(),
                    ErrorCode.OPERATION_ERROR, "存储空间额度不足"
            );
        }

        // 上传图片
        String uploadPathPrefix = getUploadPathPrefix(userId, spaceId);

        // 在这里判别使用什么处理方式去处理不同的数据源
        PictureUploadTemplate pictureUploadTemplate = filePictureUpload;
        if (pictureSource instanceof String) {
            pictureUploadTemplate = urlPictureUpload;
        }

        UploadPictureResult uploadPictureResult = pictureUploadTemplate.uploadPicture(pictureSource, uploadPathPrefix, setPictureName);

        // 通过结果获取入库图片对象
        Picture picture = getPictureFromUploadPictureResult(uploadPictureResult);
        picture.setUserId(userId);
        picture.setSpaceId(spaceId);

        // 操作数据库
        if (pictureId != null) {
            // 如果不为空，说明图片已经创建过，需要对其进行补充id和编辑时间
            picture.setId(pictureId);
            picture.setEditTime(new Date());
        }

        // 补充了审核功能
        this.fillReviewParams(picture, userId);
        Picture finalOldPicture = oldPicture;
        transactionTemplate.execute(status -> {
            boolean saveRes = this.saveOrUpdate(picture);
            ThrowUtils.throwIf(!saveRes, ErrorCode.OPERATION_ERROR, "保存失败");
            // 计算空间
            if (picture.getSpaceId() != null) {
                long preSize = finalOldPicture == null ? 0 : finalOldPicture.getPicSize();
                long updateSize = picture.getPicSize() - preSize;
                int updateCount = preSize == 0L ? 1 : 0;
                spaceService.lambdaUpdate()
                        .eq(Space::getId, picture.getSpaceId())
                        .setSql("totalSize = totalSize + " + updateSize)
                        .setSql("totalCount = totalCount + " + updateCount)
                        .update();
            }
            return true;
        });


        if (cleanInfo != null) this.clearCosPictureFile(cleanInfo);

        return getPictureVO(picture);
    }

    /**
     * 获取个人文件夹路径前缀
     *
     * @param userId 用户id
     * @return 路径前缀
     */
    private String getUploadPathPrefix(Long userId) {
        String uploadPathPrefix = String.format(
                "%s/%s/%s", PICTURE_PROJECT_DIR, PICTURE_PUBLIC_DIR, userId
        );
        return uploadPathPrefix;
    }


    /**
     * 传到指定的空间
     *
     * @param userId  用户id
     * @param spaceId 空间id
     * @return 路径前缀
     */
    private String getUploadPathPrefix(Long userId, Long spaceId) {
        if (spaceId == null) return getUploadPathPrefix(userId);
        String uploadPathPrefix = String.format(
                "%s/%s/%s", PICTURE_PROJECT_DIR, PICTURE_PRIVATE_DIR, spaceId
        );
        return uploadPathPrefix;
    }

    private Picture getPictureFromUploadPictureResult(UploadPictureResult uploadPictureResult) {
        Picture picture = new Picture();
        picture.setUrl(uploadPictureResult.getUrl());
        picture.setName(uploadPictureResult.getName());
        picture.setPicSize(uploadPictureResult.getPicSize());
        picture.setPicWidth(uploadPictureResult.getPicWidth());
        picture.setPicHeight(uploadPictureResult.getPicHeight());
        picture.setPicScale(uploadPictureResult.getPicScale());
        picture.setPicFormat(uploadPictureResult.getPicFormat());
        picture.setRawUrl(uploadPictureResult.getRawUrl());

        // 补充缩略图地址
        picture.setThumbnailUrl(uploadPictureResult.getThumbnailUrl());

        // 补充颜色
        picture.setPicColor(ColorUtils.expandHexColor(uploadPictureResult.getPicColor()));

        return picture;
    }

    @Override
    public LambdaQueryWrapper<Picture> getLambdaQueryWrapper(PictureQueryRequest pictureQueryRequest) {
        ThrowUtils.throwIf(ObjUtil.isNull(pictureQueryRequest), ErrorCode.PARAMS_ERROR);

        // 获取全部字段
        Long id = pictureQueryRequest.getId();
        String name = pictureQueryRequest.getName();
        String introduction = pictureQueryRequest.getIntroduction();
        String category = pictureQueryRequest.getCategory();
        List<String> tags = pictureQueryRequest.getTags();
        Long picSize = pictureQueryRequest.getPicSize();
        Integer picWidth = pictureQueryRequest.getPicWidth();
        Integer picHeight = pictureQueryRequest.getPicHeight();
        Double picScale = pictureQueryRequest.getPicScale();
        String picFormat = pictureQueryRequest.getPicFormat();
        String searchText = pictureQueryRequest.getSearchText();
        Long userId = pictureQueryRequest.getUserId();
        String sortField = pictureQueryRequest.getSortField();
        SortOrder sortOrder = pictureQueryRequest.getSortOrder();
        Long spaceId = pictureQueryRequest.getSpaceId();

        // 新增区域查询功能
        Date startTime = pictureQueryRequest.getStartTime();
        Date endTime = pictureQueryRequest.getEndTime();

        // 拼接查询条件
        LambdaQueryWrapper<Picture> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(searchText)) {
            lambdaQueryWrapper.and(
                    qw -> qw.like(Picture::getName, searchText)
                            .or()
                            .like(Picture::getIntroduction, searchText)
            );
        }
        lambdaQueryWrapper.eq(ObjUtil.isNotEmpty(id), Picture::getId, id);
        lambdaQueryWrapper.eq(ObjUtil.isNotEmpty(userId), Picture::getUserId, userId);
        lambdaQueryWrapper.eq(StrUtil.isNotBlank(category), Picture::getCategory, category);
        lambdaQueryWrapper.eq(ObjUtil.isNotEmpty(picWidth), Picture::getPicWidth, picWidth);
        lambdaQueryWrapper.eq(ObjUtil.isNotEmpty(picHeight), Picture::getPicHeight, picHeight);
        lambdaQueryWrapper.eq(ObjUtil.isNotEmpty(picScale), Picture::getPicScale, picScale);
        lambdaQueryWrapper.eq(ObjUtil.isNotEmpty(picSize), Picture::getPicSize, picSize);
        lambdaQueryWrapper.like(StrUtil.isNotBlank(name), Picture::getName, name);
        lambdaQueryWrapper.like(StrUtil.isNotBlank(introduction), Picture::getIntroduction, introduction);
        lambdaQueryWrapper.like(StrUtil.isNotBlank(picFormat), Picture::getPicFormat, picFormat);

        // 空间查询条件
        if (spaceId == null) {
            lambdaQueryWrapper.isNull(Picture::getSpaceId);
        } else {
            lambdaQueryWrapper.eq(Picture::getSpaceId, spaceId);
        }

        // 添加审核相关的查询条件
        String reviewMessage = pictureQueryRequest.getReviewMessage();
        Integer reviewStatus = pictureQueryRequest.getReviewStatus();
        Long reviewerId = pictureQueryRequest.getReviewerId();
        lambdaQueryWrapper.eq(ObjUtil.isNotEmpty(reviewStatus), Picture::getReviewStatus, reviewStatus);
        lambdaQueryWrapper.eq(ObjUtil.isNotEmpty(reviewerId), Picture::getReviewerId, reviewerId);
        lambdaQueryWrapper.like(ObjUtil.isNotEmpty(reviewMessage), Picture::getReviewMessage, reviewMessage);

        // 时间区间
        lambdaQueryWrapper.ge(ObjUtil.isNotEmpty(startTime), Picture::getEditTime, startTime);
        lambdaQueryWrapper.le(ObjUtil.isNotEmpty(endTime), Picture::getEditTime, endTime);

        // 标签相关
        if (CollUtil.isNotEmpty(tags)) {
            for (String tag : tags) {
                lambdaQueryWrapper.like(Picture::getTags, "\"" + tag + "\"");
            }
        }

        // 排序相关
        if (ObjUtil.isNotNull(sortOrder) && StrUtil.isNotBlank(sortField)) {
            boolean isAsc = SortOrder.ASC.equals(sortOrder);

            switch (sortField) {
                case "id": {
                    lambdaQueryWrapper.orderBy(true, isAsc, Picture::getId);
                    break;
                }
                case "name": {
                    lambdaQueryWrapper.orderBy(true, isAsc, Picture::getName);
                    break;
                }
                case "picSize": {
                    lambdaQueryWrapper.orderBy(true, isAsc, Picture::getPicSize);
                    break;
                }
                case "picWidth": {
                    lambdaQueryWrapper.orderBy(true, isAsc, Picture::getPicWidth);
                    break;
                }
                case "picHeight": {
                    lambdaQueryWrapper.orderBy(true, isAsc, Picture::getPicHeight);
                    break;
                }
                case "picScale": {
                    lambdaQueryWrapper.orderBy(true, isAsc, Picture::getPicScale);
                    break;
                }
                case "userId": {
                    lambdaQueryWrapper.orderBy(true, isAsc, Picture::getUserId);
                    break;
                }
                case "createTime": {
                    lambdaQueryWrapper.orderBy(true, isAsc, Picture::getCreateTime);
                    break;
                }
                case "editTime": {
                    lambdaQueryWrapper.orderBy(true, isAsc, Picture::getEditTime);
                    break;
                }
                case "updateTime": {
                    lambdaQueryWrapper.orderBy(true, isAsc, Picture::getUpdateTime);
                    break;
                }
                case "reviewerId": {
                    lambdaQueryWrapper.orderBy(true, isAsc, Picture::getReviewerId);
                    break;
                }
                case "reviewStatus": {
                    lambdaQueryWrapper.orderBy(true, isAsc, Picture::getReviewStatus);
                    break;
                }
            }

        }

        return lambdaQueryWrapper;
    }

    @Override
    public PictureVO getPictureVO(Picture picture) {
        PictureVO pictureVO = PictureVO.objToVO(picture);
        Long userId = pictureVO.getUserId();
        if (userId != null && userId > 0) {
            UserVO userVO = userService.getUserVo(userService.getById(userId));
            pictureVO.setUser(userVO);
        }
        return pictureVO;
    }

    @Override
    public Page<PictureVO> listPictureVOByPage(PictureQueryRequest pictureQueryRequest) {
        ThrowUtils.throwIf(ObjUtil.isNull(pictureQueryRequest), ErrorCode.PARAMS_ERROR);

        long currentPage = pictureQueryRequest.getCurrent();
        long pageSize = pictureQueryRequest.getPageSize();

        // 通过查询条件去查询数据并且分页
        Page<Picture> pageForPicture = this.page(new Page<>(currentPage, pageSize), this.getLambdaQueryWrapper(pictureQueryRequest));
        // 创建新的分页对象
        Page<PictureVO> pageForPictureVo = new Page<>(currentPage, pageSize, pageForPicture.getTotal());
        // 转换对象
        pageForPictureVo.setRecords(this.getPictureVOForList(pageForPicture.getRecords()));

        return pageForPictureVo;
    }

    @Override
    public void validPicture(Picture picture) {
        ThrowUtils.throwIf(picture == null, ErrorCode.PARAMS_ERROR);

        Long pictureId = picture.getId();
        String pictureUrl = picture.getUrl();
        String pictureIntroduction = picture.getIntroduction();

        ThrowUtils.throwIf(ObjUtil.isNull(pictureId), ErrorCode.PARAMS_ERROR, "id不能为空");
        if (StrUtil.isNotBlank(pictureUrl)) {
            ThrowUtils.throwIf(pictureUrl.length() > PICTURE_MAX_URL, ErrorCode.PARAMS_ERROR, "url过长");
        }

        if (StrUtil.isNotBlank(pictureIntroduction)) {
            ThrowUtils.throwIf(pictureIntroduction.length() > PICTURE_MAX_INTRODUCTION, ErrorCode.PARAMS_ERROR, "简介过长");
        }
    }

    @Override
    public boolean hasHandleAuth(Long pictureId, Long userId) {

        if (ObjUtil.hasNull(pictureId, userId)) return false;

        Picture picture = this.getById(pictureId);
        ThrowUtils.throwIf(picture == null, ErrorCode.NOT_FOUND_ERROR, "未找到图片");
        if (ObjUtil.equals(userId, picture.getUserId())) {
            // 表明是所属用户
            return true;
        }
        User user = userService.getById(userId);
        ThrowUtils.throwIf(user == null, ErrorCode.NO_AUTH_ERROR);
        if (UserRoleEnum.ADMIN.equals(UserRoleEnum.getEnumByValue(user.getUserRole()))) {
            // 表明是管理员
            return true;
        }

        return false;
    }

    @Override
    public boolean updatePicture(Picture picture, Long operatorId) {

        // 校验图片
        this.validPicture(picture);

        // 判断是否存在
        long id = picture.getId();
        Picture oldPicture = this.getById(id);
        ThrowUtils.throwIf(oldPicture == null, ErrorCode.NOT_FOUND_ERROR);


        // 补充了审核功能
        this.fillReviewParams(picture, operatorId);

        // 操作数据库
        boolean result = this.updateById(picture);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);

        return true;
    }


    /**
     * 对整个列表中的所有图片进行脱敏并添加用户视图信息
     *
     * @param pictureList 图片列表
     * @return 脱敏并补充信息后的列表
     */
    private List<PictureVO> getPictureVOForList(List<Picture> pictureList) {
        if (CollUtil.isEmpty(pictureList)) return new ArrayList<>();

//        Stream<Picture> pictureStream = pictureList.stream();
        Set<Long> userIdSet = pictureList.stream().map(Picture::getId).collect(Collectors.toSet());
        List<PictureVO> pictureVOList = pictureList.stream().map(PictureVO::objToVO).collect(Collectors.toList());
        List<User> userList = userService.listByIds(userIdSet);
        List<UserVO> userVOList = userService.getUserVoList(userList);
        Map<Long, UserVO> userVOMap = new HashMap<>();
        for (UserVO uVO : userVOList) {
            userVOMap.put(uVO.getId(), uVO);
        }
        for (PictureVO pVO : pictureVOList) {
            UserVO uVO = userVOMap.get(pVO.getUserId());
            pVO.setUser(uVO);
        }
        return pictureVOList;
    }

    @Override
    public void doPictureReview(PictureReviewRequest pictureReviewRequest, User reviewer) {
        // 1.校验参数
        ThrowUtils.throwIf(pictureReviewRequest == null, ErrorCode.PARAMS_ERROR);
        Long id = pictureReviewRequest.getId();
        Integer reviewStatus = pictureReviewRequest.getReviewStatus();
        String reviewMessage = pictureReviewRequest.getReviewMessage();
        PictureReviewStatusEnum enumByValue = PictureReviewStatusEnum.getEnumByValue(reviewStatus);
        ThrowUtils.throwIf(enumByValue == null || id == null || id < 0, ErrorCode.PARAMS_ERROR);
        // 如果修改的状态是审核中，则不允许
        ThrowUtils.throwIf(PictureReviewStatusEnum.REVIEWING.equals(enumByValue), ErrorCode.PARAMS_ERROR);

        // 2.判断图片是否存在
        Picture oldPicture = this.getById(id);
        ThrowUtils.throwIf(oldPicture == null, ErrorCode.NOT_FOUND_ERROR);

        // 3.校验审核是否重复
        ThrowUtils.throwIf(oldPicture.getReviewStatus().equals(reviewStatus), ErrorCode.PARAMS_ERROR, "重复请求！");

        // 4.数据库修改
        // 只更新审核状态提高效率
        Picture updatePicture = new Picture();
        BeanUtil.copyProperties(pictureReviewRequest, updatePicture);
        updatePicture.setReviewerId(reviewer.getId());
        updatePicture.setReviewTime(new Date());
        boolean result = this.updateById(updatePicture);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
    }

    @Override
    public void fillReviewParams(Picture picture, Long userId) {

        ThrowUtils.throwIf(picture == null || userId == null, ErrorCode.PARAMS_ERROR);

        boolean isAdmin = UserRoleEnum.ADMIN.equals(
                UserRoleEnum.getEnumByValue(userService.getById(userId).getUserRole())
        );
        if (isAdmin) {
            // 管理员自动过审
            picture.setReviewStatus(PictureReviewStatusEnum.PASS.getValue());
            picture.setReviewerId(userId);
            picture.setReviewTime(new Date());
            picture.setReviewMessage("管理员自动过审！");
        } else {
            // 其他时候添加待审核状态
            picture.setReviewStatus(PictureReviewStatusEnum.REVIEWING.getValue());
        }
    }

    @Override
    public Integer uploadPictureByBatch(String searchText, Integer count, Long userId) {
        // 参数校验
        ThrowUtils.throwIf(StrUtil.isBlank(searchText), ErrorCode.PARAMS_ERROR, "关键词不能为空");
        ThrowUtils.throwIf(count > PICTURE_BATCH_FETCH_COUNT, ErrorCode.PARAMS_ERROR, "最大抓取数为" + PICTURE_BATCH_FETCH_COUNT);

        // 抓取内容
        List<String> urlList = this.fetchPicturesUrlFromBing(searchText);

        // 依次处理图片并上传
        int successCount = 0;
        for (String fileUrl : urlList) {
            // 处理地址
            if (StrUtil.isBlank(fileUrl)) {
                continue;
            }
            int qMarkIndex = fileUrl.indexOf("?");
            if (qMarkIndex != -1) {
                fileUrl = fileUrl.substring(0, qMarkIndex);
            }

            // 上传
            try {
                PictureVO pictureVO = this.uploadPicture(fileUrl, null, userId,
                        searchText + RandomUtil.randomString(8), null);
                log.info("图片上传成功, id = {}", pictureVO.getId());
            } catch (Exception e) {
                continue;
            }

            ++successCount;
            if (successCount >= count) {
                break;
            }
        }


        return successCount;
    }

    /**
     * 从bing接口中获取图片
     *
     * @param searchText 关键词
     * @return 图片地址列表
     */
    private List<String> fetchPicturesUrlFromBing(String searchText) {
        String fetchUrl = String.format(PICTURE_FETCH_URL_FOR_BING, searchText);
        Document document;
        try {
            document = Jsoup.connect(fetchUrl).get();
        } catch (IOException e) {
            log.error("获取页面失败：" + fetchUrl, e);
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "图片获取接口错误");
        }

        // 解析内容
        Element mainDiv = document.getElementsByClass("dgControl").first();
        if (ObjUtil.isEmpty(mainDiv)) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "图片接口元素获取失败");
        }

        // 这种方法只能获取缩略图
//        Elements imgElements = mainDiv.select("img.mimg");
//        List<String> res = new ArrayList<>();
//        for (Element element : imgElements) {
//            res.add(element.attr("src"));
//        }

        // 高清大图获取
        Elements imgElements = mainDiv.select(".iusc");
        List<String> res = new ArrayList<>();
        for (Element element : imgElements) {
            String url = (String) JSONUtil.toBean(element.attr("m"), HashMap.class).get("murl");
            res.add(url);
        }
        return res;
    }

    @Resource
    private CosManager cosManager;

    @Async
    @Override
    public void clearCosPictureFile(Picture oldPicture) {
        if (oldPicture == null) return;

        String thumbnailUrl = oldPicture.getThumbnailUrl();
        String compressUrl = oldPicture.getUrl();
        String rawUrl = oldPicture.getRawUrl();

        // 判断是否被多条记录引用
        long count_1 = this.lambdaQuery().eq(Picture::getThumbnailUrl, thumbnailUrl).count();
        if (count_1 > 1) {
            return;
        }
        cosManager.deleteObject(extractObjectKey(thumbnailUrl));
        log.info(String.format("图片 %s 已删除", thumbnailUrl));

        long count_2 = this.lambdaQuery().eq(Picture::getUrl, compressUrl).count();
        if (count_2 > 1) {
            return;
        }
        cosManager.deleteObject(extractObjectKey(compressUrl));
        log.info(String.format("图片 %s 已删除", compressUrl));

        long count_3 = this.lambdaQuery().eq(Picture::getRawUrl, rawUrl).count();
        if (count_3 > 1) {
            return;
        }
        cosManager.deleteObject(extractObjectKey(rawUrl));
        log.info(String.format("图片 %s 已删除", rawUrl));

        return;
    }


    @Async
    @Override
    public void clearCosPictureFile(Long pictureId) {
        log.info("delete id: {}", pictureId);
        log.info("delete obj: {}", this.getById(pictureId));
        clearCosPictureFile(this.getById(pictureId));
    }

    @Override
    public void checkSpacePictureAuth(User loginUser, Picture picture) {
        Long spaceId = picture.getSpaceId();
        Long userId = loginUser.getId();

        if (spaceId != null) {
            // 私有空间
            ThrowUtils.throwIf(!picture.getUserId().equals(userId), ErrorCode.NO_AUTH_ERROR);
        } else {
            // 公共空间
            ThrowUtils.throwIf(!picture.getUserId().equals(userId) && !userService.isAdmin(loginUser), ErrorCode.NO_AUTH_ERROR);
        }
    }

    @Override
    public void checkSpaceAuth(User loginUser, Long spaceId) {
        ThrowUtils.throwIf(loginUser == null, ErrorCode.NO_AUTH_ERROR, "用户未登录");

        if (userService.isAdmin(loginUser)) return;

        Space space = spaceService.getById(spaceId);
        ThrowUtils.throwIf(space == null, ErrorCode.PARAMS_ERROR, "空间不存在");
        ThrowUtils.throwIf(!space.getUserId().equals(loginUser.getId()), ErrorCode.NO_AUTH_ERROR);
    }

    @Override
    public void deletePicture(User loginUser, Long picId) {
        // 在这里进行权限校验
//        boolean access = pictureService.hasHandleAuth(picId, userService.getLoginUser(request).getId());
//        ThrowUtils.throwIf(!access, ErrorCode.NO_AUTH_ERROR);
        Picture oldPic = this.getById(picId);
        ThrowUtils.throwIf(oldPic == null, ErrorCode.PARAMS_ERROR, "未找到图片");

//        checkSpacePictureAuth(loginUser, oldPic);

        transactionTemplate.execute(status -> {
            // 在这里进行删除
            boolean deleteRes = this.removeById(picId);
            ThrowUtils.throwIf(!deleteRes, ErrorCode.OPERATION_ERROR);
            // 释放空间
            if (oldPic.getSpaceId() != null) {
                spaceService.lambdaUpdate()
                        .eq(Space::getId, oldPic.getSpaceId())
                        .setSql("totalSize = totalSize - " + oldPic.getPicSize())
                        .setSql("totalCount = totalCount - 1")
                        .update();
            }
            return true;
        });


        // 清除文件
        this.clearCosPictureFile(oldPic);

        return;
    }

    @Override
    public List<PictureVO> searchPictureByColor(Long spaceId, String picColor, User loginUser) {

        // 1.参数校验
        ThrowUtils.throwIf(spaceId == null || StrUtil.isBlank(picColor), ErrorCode.PARAMS_ERROR);
        ThrowUtils.throwIf(loginUser == null, ErrorCode.NO_AUTH_ERROR);

        // 2.空间权限校验
        Space space = spaceService.getById(spaceId);
        ThrowUtils.throwIf(space == null, ErrorCode.NOT_FOUND_ERROR);
//        ThrowUtils.throwIf(space == null || !space.getUserId().equals(loginUser.getId()), ErrorCode.NO_AUTH_ERROR);

        // 3.查询空间下的全部图片
        List<Picture> pictureList = this.lambdaQuery()
                .eq(Picture::getSpaceId, spaceId)
                .isNotNull(Picture::getPicColor)
                .list();

        if (CollUtil.isEmpty(pictureList)) {
            return new ArrayList<>();
        }

        // 4.计算相似度
        // 无阈值版本
//        Color targetColor = Color.decode(picColor);
//        List<Picture> simPictureList = pictureList.stream().sorted(Comparator.comparingDouble(picture -> {
//            String hexColor = picture.getPicColor();
//
//            if (StrUtil.isBlank(hexColor)) {
//                return 1.0;
//            }
//            Color color = Color.decode(hexColor);
//            return 1 - ColorUtils.calculateSimilarity(targetColor, color);
//        })).limit(PICTURE_COLOR_SIMILARITY_COUNT).collect(Collectors.toList());

        // 有阈值版本
        Color targetColor = Color.decode(picColor);
        List<Picture> simPictureList = pictureList.stream()
                .map(picture -> {
                    String hexColor = picture.getPicColor();
                    if (StrUtil.isBlank(hexColor)) {
                        return new AbstractMap.SimpleEntry<>(picture, 0.0);
                    }
                    Color color = Color.decode(hexColor);
                    double similarity = ColorUtils.calculateSimilarity(targetColor, color);
                    return new AbstractMap.SimpleEntry<>(picture, similarity);
                })
                .filter(entry -> entry.getValue() >= PICTURE_COLOR_SIMILARITY_THRESHOLD) // 过滤掉相似度低的
                .sorted(Comparator.comparingDouble(entry -> 1 - entry.getValue())) // 按相似度降序
                .limit(PICTURE_COLOR_SIMILARITY_COUNT)
                .map(AbstractMap.SimpleEntry::getKey)
                .collect(Collectors.toList());

        // FIXME 这里直接使用转化方法会给每张图片添加当前用户，有一定的性能损失，可以通过手动转换解决
        return getPictureVOForList(simPictureList);
    }

    @Override
    public void editPictureByBatch(PictureEditByBatchRequest pictureEditByBatchRequest, User loginUser) {
        // 1.校验参数
        List<Long> pictureIdList = pictureEditByBatchRequest.getPictureIdList();
        Long spaceId = pictureEditByBatchRequest.getSpaceId();
        String category = pictureEditByBatchRequest.getCategory();
        List<String> tags = pictureEditByBatchRequest.getTags();
        String nameRule = pictureEditByBatchRequest.getNameRule();
        ThrowUtils.throwIf(CollUtil.isEmpty(pictureIdList), ErrorCode.PARAMS_ERROR);
        ThrowUtils.throwIf(spaceId == null, ErrorCode.PARAMS_ERROR);
        ThrowUtils.throwIf(loginUser == null, ErrorCode.PARAMS_ERROR);

        // 2.校验权限
        Space space = spaceService.getById(spaceId);
        ThrowUtils.throwIf(space == null, ErrorCode.NOT_FOUND_ERROR, "空间未找到");
//        ThrowUtils.throwIf(!space.getUserId().equals(loginUser.getId()), ErrorCode.NO_AUTH_ERROR);

        // 3.查找指定图片（仅选择需要的字段进行选择和修改，提高效率）
        List<Picture> pictureList = this.lambdaQuery()
                .select(Picture::getId, Picture::getSpaceId)
                .eq(Picture::getSpaceId, spaceId)
                .in(Picture::getId, pictureIdList)
                .list();

        if(CollUtil.isEmpty(pictureList)){
            return;
        }

        // 4.更新内容
        pictureList.forEach(picture -> {
            if (StrUtil.isNotBlank(category)){
                picture.setCategory(category);
            }

            if(CollUtil.isNotEmpty(tags)){
                picture.setTags(JSONUtil.toJsonStr(tags));
            }
        });

        // 批量重命名
        fillPictureWithNameRule(pictureList, nameRule);

        // 5.批量更新数据库
        boolean b = this.updateBatchById(pictureList);
        ThrowUtils.throwIf(!b, ErrorCode.OPERATION_ERROR, "批量编辑失败");
    }

    @Override
    public ImageExpansionResponse createPictureOutPaintingTask(PictureExpansionTaskRequest pictureExpansionTaskRequest, User loginUser) {
        // 1. 参数校验
        ThrowUtils.throwIf(pictureExpansionTaskRequest == null, ErrorCode.PARAMS_ERROR);
        Long pictureId = pictureExpansionTaskRequest.getPictureId();
        ThrowUtils.throwIf(pictureId == null || pictureId < 0, ErrorCode.PARAMS_ERROR);
        ThrowUtils.throwIf(loginUser == null || loginUser.getId() < 0, ErrorCode.PARAMS_ERROR);
        // 2. 权限校验
//        hasHandleAuth(pictureId, loginUser.getId());
        // 3. 构造请求
        Picture picture = this.getById(pictureId);
        String baseUrl = picture.getRawUrl() == null ? picture.getUrl() : picture.getRawUrl();
        CreateImageExpansionRequest createImageExpansionRequest = new CreateImageExpansionRequest();
        CreateImageExpansionRequest.Input input = new CreateImageExpansionRequest.Input();
//        input.setPrompt(pictureExpansionTaskRequest.getPrompt());
//        input.setFunction("expand");
        input.setImageUrl(baseUrl);
        createImageExpansionRequest.setInput(input);
        createImageExpansionRequest.setParameters(pictureExpansionTaskRequest.getParameters());

        ImageExpansionResponse imageExpansionTask = aliYunApi.createImageExpansionTask(createImageExpansionRequest);

        // 4. 返回结果
        return imageExpansionTask;
    }

    @Override
    public ImageExpansionQueryResponse getPictureOutPaintingTask(String taskId) {
        return aliYunApi.getImageExpansionTaskResult(taskId);
    }

    private void fillPictureWithNameRule(List<Picture> pictureList, String nameRule){
        if(StrUtil.isBlank(nameRule) || CollUtil.isEmpty(pictureList)) return;

        long count = 1;
        try {
            for (Picture picture: pictureList){
                String picName = nameRule.replaceAll("\\{序号}", String.valueOf(count++));
                picture.setName(picName);
            }
        }catch (Exception e){
            log.error("命名失败", e);
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "名称解析错误");
        }
    }


    private String extractObjectKey(String url) {
        if (url == null || !url.startsWith("https://")) {
            return url; // 如果不是URL格式，直接返回
        }

        int index = url.indexOf("/", 8); // 从第8个字符开始找第一个斜杠(跳过https://)
        if (index != -1) {
            return url.substring(index + 1); // 截取斜杠后面的部分
        }

        return url;
    }
}




