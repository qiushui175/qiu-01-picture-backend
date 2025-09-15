package com.qiushui.qiu01picturebackend.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qiushui.qiu01picturebackend.common.SortOrder;
import com.qiushui.qiu01picturebackend.exception.BusinessException;
import com.qiushui.qiu01picturebackend.exception.ErrorCode;
import com.qiushui.qiu01picturebackend.mapper.SpaceUserMapper;
import com.qiushui.qiu01picturebackend.model.dto.spaceuser.SpaceUserAddRequest;
import com.qiushui.qiu01picturebackend.model.dto.spaceuser.SpaceUserQueryRequest;
import com.qiushui.qiu01picturebackend.model.entity.Space;
import com.qiushui.qiu01picturebackend.model.entity.SpaceUser;
import com.qiushui.qiu01picturebackend.model.entity.User;
import com.qiushui.qiu01picturebackend.model.enums.SpaceTypeEnum;
import com.qiushui.qiu01picturebackend.model.enums.SpaceUserRoleEnum;
import com.qiushui.qiu01picturebackend.model.vo.SpaceUserVO;
import com.qiushui.qiu01picturebackend.model.vo.SpaceVO;
import com.qiushui.qiu01picturebackend.model.vo.UserVO;
import com.qiushui.qiu01picturebackend.service.SpaceService;
import com.qiushui.qiu01picturebackend.service.SpaceUserService;
import com.qiushui.qiu01picturebackend.service.UserService;
import com.qiushui.qiu01picturebackend.utils.ThrowUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

/**
 * @author qiu
 * @version 1.0
 * @className SpaceUserServiceImpl
 * @packageName com.qiushui.qiu01picturebackend.service.impl
 * @Description
 * @date 2025/9/8 11:47
 * @since 1.0
 */
@Service
public class SpaceUserServiceImpl extends ServiceImpl<SpaceUserMapper, SpaceUser> implements SpaceUserService {

    @Resource
    private UserService userService;

    @Resource
    @Lazy
    private SpaceService spaceService;

    @Override
    public long addSpaceUser(SpaceUserAddRequest spaceUserAddRequest) {
        // 校验参数
        ThrowUtils.throwIf(spaceUserAddRequest == null, ErrorCode.PARAMS_ERROR);
        SpaceUser spaceUser = new SpaceUser();
        BeanUtil.copyProperties(spaceUserAddRequest, spaceUser);
        validSpaceUser(spaceUser, true);

        boolean res = this.save(spaceUser);
        ThrowUtils.throwIf(!res, ErrorCode.OPERATION_ERROR);

        return spaceUser.getId();
    }

    @Override
    public void validSpaceUser(SpaceUser spaceUser, Boolean isAdding) {
        ThrowUtils.throwIf(spaceUser == null, ErrorCode.PARAMS_ERROR);

        Long spaceId = spaceUser.getSpaceId();
        Long userId = spaceUser.getUserId();

        if (isAdding) {
            ThrowUtils.throwIf(ObjUtil.hasEmpty(spaceId, userId), ErrorCode.PARAMS_ERROR);
            User user = userService.getById(userId);
            ThrowUtils.throwIf(user == null, ErrorCode.NOT_FOUND_ERROR, "用户不存在");
            Space space = spaceService.getById(spaceId);
            ThrowUtils.throwIf(space == null, ErrorCode.NOT_FOUND_ERROR, "空间不存在");
            ThrowUtils.throwIf(space.getSpaceType() != SpaceTypeEnum.TEAM.getValue(), ErrorCode.NOT_FOUND_ERROR, "非团队空间不可添加成员");
        }

        // 校验空间角色
        String spaceUserRole = spaceUser.getSpaceRole();
        SpaceUserRoleEnum spaceUserRoleEnum = SpaceUserRoleEnum.getEnumByValue(spaceUserRole);
        if (spaceUserRole != null && spaceUserRoleEnum == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "空间角色不存在");
        }
    }

    @Override
    public SpaceUserVO getSpaceUserVO(SpaceUser spaceUser) {
        // 转换封装
        SpaceUserVO spaceUserVO = SpaceUserVO.objToVO(spaceUser);

        // 查询关联信息
        Long userId = spaceUser.getUserId();
        if (userId != null && userId > 0) {
            User user = userService.getById(userId);
            UserVO userVo = userService.getUserVo(user);
            spaceUserVO.setUserVO(userVo);
        }

        Long spaceId = spaceUser.getSpaceId();
        if (spaceId != null && spaceId > 0) {
            Space space = spaceService.getById(spaceId);
            SpaceVO spaceVO = spaceService.getSpaceVO(space);
            spaceUserVO.setSpaceVO(spaceVO);
        }

        return spaceUserVO;
    }

    @Override
    public Page<SpaceUserVO> listSpaceUserVOByPage(SpaceUserQueryRequest spaceUserQueryRequest) {
        // 校验
        ThrowUtils.throwIf(spaceUserQueryRequest == null, ErrorCode.PARAMS_ERROR, "请求参数为空");

        // 获取请求查询对象
        int current = spaceUserQueryRequest.getCurrent();
        int pageSize = spaceUserQueryRequest.getPageSize();

        // 查询
        ThrowUtils.throwIf(current < 0 || pageSize <= 0, ErrorCode.PARAMS_ERROR);
        Page<SpaceUser> page = this.page(new Page<>(current, pageSize), this.getLambdaQueryWrapper(spaceUserQueryRequest));

        // 视图转化
        Page<SpaceUserVO> voPage = new Page<>(current, pageSize, page.getTotal());
        voPage.setRecords(getSpaceUserVOForList(page.getRecords()));

        return voPage;
    }

    @Override
    public LambdaQueryWrapper<SpaceUser> getLambdaQueryWrapper(SpaceUserQueryRequest spaceUserQueryRequest) {

        Long id = spaceUserQueryRequest.getId();
        Long spaceId = spaceUserQueryRequest.getSpaceId();
        Long userId = spaceUserQueryRequest.getUserId();
        String spaceRole = spaceUserQueryRequest.getSpaceRole();

        String sortField = spaceUserQueryRequest.getSortField();
        SortOrder sortOrder = spaceUserQueryRequest.getSortOrder();

        // 拼接查询条件
        LambdaQueryWrapper<SpaceUser> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(ObjUtil.isNotEmpty(id), SpaceUser::getId, id);
        lambdaQueryWrapper.eq(ObjUtil.isNotEmpty(userId), SpaceUser::getUserId, userId);
        lambdaQueryWrapper.eq(ObjUtil.isNotEmpty(spaceId), SpaceUser::getSpaceId, spaceId);
        lambdaQueryWrapper.eq(ObjUtil.isNotEmpty(spaceRole), SpaceUser::getSpaceRole, spaceRole);

        // FIXME 暂时不做排序处理

        return lambdaQueryWrapper;
    }

    private List<SpaceUserVO> getSpaceUserVOForList(List<SpaceUser> spaceUserList) {
        // 判断参数
        if (CollUtil.isEmpty(spaceUserList)) {
            return Collections.emptyList();
        }

        // 批量查询用户和空间
        Map<Long, UserVO> userMap = new HashMap<>();
        Map<Long, SpaceVO> spaceMap = new HashMap<>();

        List<SpaceUserVO> spaceUserVOList = new ArrayList<>();

        for (SpaceUser spaceUser : spaceUserList) {
            Long userId = spaceUser.getUserId();
            Long spaceId = spaceUser.getSpaceId();

            UserVO uvo = null;
            SpaceVO svo = null;

            if (!userMap.containsKey(userId)) {
                uvo = userService.getUserVo(userService.getById(userId));
                userMap.put(userId, uvo);
            } else {
                userMap.get(userId);
            }

            if (!spaceMap.containsKey(spaceId)) {
                svo = spaceService.getSpaceVO(spaceService.getById(spaceId));
                spaceMap.put(spaceId, svo);
            } else {
                spaceMap.get(spaceId);
            }

            SpaceUserVO spaceUserVO = SpaceUserVO.objToVO(spaceUser);
            spaceUserVO.setUserVO(uvo);
            spaceUserVO.setSpaceVO(svo);
            spaceUserVOList.add(spaceUserVO);
        }

        return spaceUserVOList;
    }
}
