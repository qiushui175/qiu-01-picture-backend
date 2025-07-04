package com.qiushui.qiu01picturebackend.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qiushui.qiu01picturebackend.common.SortOrder;
import com.qiushui.qiu01picturebackend.exception.ErrorCode;
import com.qiushui.qiu01picturebackend.manager.FileManager;
import com.qiushui.qiu01picturebackend.manager.upload.FilePictureUpload;
import com.qiushui.qiu01picturebackend.manager.upload.PictureUploadTemplate;
import com.qiushui.qiu01picturebackend.manager.upload.UrlPictureUpload;
import com.qiushui.qiu01picturebackend.mapper.PictureMapper;
import com.qiushui.qiu01picturebackend.model.dto.picture.PictureQueryRequest;
import com.qiushui.qiu01picturebackend.model.dto.picture.PictureReviewRequest;
import com.qiushui.qiu01picturebackend.model.dto.picture.UploadPictureResult;
import com.qiushui.qiu01picturebackend.model.entity.Picture;
import com.qiushui.qiu01picturebackend.model.entity.User;
import com.qiushui.qiu01picturebackend.model.enums.PictureReviewStatusEnum;
import com.qiushui.qiu01picturebackend.model.enums.UserRoleEnum;
import com.qiushui.qiu01picturebackend.model.vo.PictureVO;
import com.qiushui.qiu01picturebackend.model.vo.UserVO;
import com.qiushui.qiu01picturebackend.service.PictureService;
import com.qiushui.qiu01picturebackend.service.UserService;
import com.qiushui.qiu01picturebackend.utils.ThrowUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

import static com.qiushui.qiu01picturebackend.utils.PictureConstant.*;

/**
 * @author 秋水丶
 * @description 针对表【picture(图片)】的数据库操作Service实现
 * @createDate 2025-07-01 15:05:17
 */
@Service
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

    @Override
    public PictureVO uploadPicture(Object pictureSource, Long pictureId, Long userId) {
        ThrowUtils.throwIf(pictureSource == null, ErrorCode.PARAMS_ERROR);
        if (pictureId != null) {
            boolean exists = this.lambdaQuery().eq(Picture::getId, pictureId).exists();
            ThrowUtils.throwIf(!exists, ErrorCode.NOT_FOUND_ERROR, "图片不存在");
        }

        // 上传图片
        String uploadPathPrefix = getUploadPathPrefix(userId);

        // 在这里判别使用什么处理方式去处理不同的数据源
        PictureUploadTemplate pictureUploadTemplate = filePictureUpload;
        if(pictureSource instanceof String){
            pictureUploadTemplate = urlPictureUpload;
        }

        UploadPictureResult uploadPictureResult = pictureUploadTemplate.uploadPicture(pictureSource, uploadPathPrefix);

        // 通过结果获取入库图片对象
        Picture picture = getPictureFromUploadPictureResult(uploadPictureResult);
        picture.setUserId(userId);

        // 操作数据库
        if (pictureId != null) {
            // 如果不为空，说明图片已经创建过，需要对其进行补充id和编辑时间
            picture.setId(pictureId);
            picture.setEditTime(new Date());
        }

        // 补充了审核功能
        this.fillReviewParams(picture, userId);

        boolean saveRes = this.saveOrUpdate(picture);
        ThrowUtils.throwIf(!saveRes, ErrorCode.OPERATION_ERROR, "保存失败");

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

    private Picture getPictureFromUploadPictureResult(UploadPictureResult uploadPictureResult) {
        Picture picture = new Picture();
        picture.setUrl(uploadPictureResult.getUrl());
        picture.setName(uploadPictureResult.getName());
        picture.setPicSize(uploadPictureResult.getPicSize());
        picture.setPicWidth(uploadPictureResult.getPicWidth());
        picture.setPicHeight(uploadPictureResult.getPicHeight());
        picture.setPicScale(uploadPictureResult.getPicScale());
        picture.setPicFormat(uploadPictureResult.getPicFormat());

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

        // 添加审核相关的查询条件
        String reviewMessage = pictureQueryRequest.getReviewMessage();
        Integer reviewStatus = pictureQueryRequest.getReviewStatus();
        Long reviewerId = pictureQueryRequest.getReviewerId();
        lambdaQueryWrapper.eq(ObjUtil.isNotEmpty(reviewStatus), Picture::getReviewStatus, reviewStatus);
        lambdaQueryWrapper.eq(ObjUtil.isNotEmpty(reviewerId), Picture::getReviewerId, reviewerId);
        lambdaQueryWrapper.like(ObjUtil.isNotEmpty(reviewMessage), Picture::getReviewMessage, reviewMessage);


        if (CollUtil.isNotEmpty(tags)) {
            for (String tag : tags) {
                lambdaQueryWrapper.like(Picture::getTags, "\"" + tag + "\"");
            }
        }

        if (ObjUtil.isNotNull(sortOrder) && StrUtil.isNotBlank(sortField)) {
            boolean isAsc = SortOrder.ASC.equals(sortOrder);

            switch (sortField) {
                case "id":{
                    lambdaQueryWrapper.orderBy(true, isAsc, Picture::getId);
                    break;
                }
                case "name":{
                    lambdaQueryWrapper.orderBy(true, isAsc, Picture::getName);
                    break;
                }
                case "picSize":{
                    lambdaQueryWrapper.orderBy(true, isAsc, Picture::getPicSize);
                    break;
                }
                case "picWidth":{
                    lambdaQueryWrapper.orderBy(true, isAsc, Picture::getPicWidth);
                    break;
                }
                case "picHeight":{
                    lambdaQueryWrapper.orderBy(true, isAsc, Picture::getPicHeight);
                    break;
                }
                case "picScale":{
                    lambdaQueryWrapper.orderBy(true, isAsc, Picture::getPicScale);
                    break;
                }
                case "userId":{
                    lambdaQueryWrapper.orderBy(true, isAsc, Picture::getUserId);
                    break;
                }
                case "createTime":{
                    lambdaQueryWrapper.orderBy(true, isAsc, Picture::getCreateTime);
                    break;
                }
                case "editTime":{
                    lambdaQueryWrapper.orderBy(true, isAsc, Picture::getEditTime);
                    break;
                }
                case "updateTime":{
                    lambdaQueryWrapper.orderBy(true, isAsc, Picture::getUpdateTime);
                    break;
                }
                case "reviewerId":{
                    lambdaQueryWrapper.orderBy(true, isAsc, Picture::getReviewerId);
                    break;
                }
                case "reviewStatus":{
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
    public void fillReviewParams(Picture picture, Long userId){

        ThrowUtils.throwIf(picture == null || userId == null, ErrorCode.PARAMS_ERROR);

        boolean isAdmin = UserRoleEnum.ADMIN.equals(
                UserRoleEnum.getEnumByValue(userService.getById(userId).getUserRole())
        );
        if(isAdmin){
            // 管理员自动过审
            picture.setReviewStatus(PictureReviewStatusEnum.PASS.getValue());
            picture.setReviewerId(userId);
            picture.setReviewTime(new Date());
            picture.setReviewMessage("管理员自动过审！");
        } else{
            // 其他时候添加待审核状态
            picture.setReviewStatus(PictureReviewStatusEnum.REVIEWING.getValue());
        }
    }
}




