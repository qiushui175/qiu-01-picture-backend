package com.qiushui.qiu01picturebackend.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qiushui.qiu01picturebackend.common.SortOrder;
import com.qiushui.qiu01picturebackend.exception.ErrorCode;
import com.qiushui.qiu01picturebackend.manager.sharding.DynamicShardingManager;
import com.qiushui.qiu01picturebackend.mapper.SpaceMapper;
import com.qiushui.qiu01picturebackend.model.dto.space.SpaceAddRequest;
import com.qiushui.qiu01picturebackend.model.dto.space.SpaceQueryRequest;
import com.qiushui.qiu01picturebackend.model.entity.Space;
import com.qiushui.qiu01picturebackend.model.entity.SpaceUser;
import com.qiushui.qiu01picturebackend.model.entity.User;
import com.qiushui.qiu01picturebackend.model.enums.SpaceLevelEnum;
import com.qiushui.qiu01picturebackend.model.enums.SpaceTypeEnum;
import com.qiushui.qiu01picturebackend.model.enums.SpaceUserRoleEnum;
import com.qiushui.qiu01picturebackend.model.enums.UserRoleEnum;
import com.qiushui.qiu01picturebackend.model.vo.SpaceVO;
import com.qiushui.qiu01picturebackend.model.vo.UserVO;
import com.qiushui.qiu01picturebackend.service.SpaceService;
import com.qiushui.qiu01picturebackend.service.SpaceUserService;
import com.qiushui.qiu01picturebackend.service.UserService;
import com.qiushui.qiu01picturebackend.utils.ThrowUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;


/**
 * @author 秋水丶
 * @description 针对表【space(空间)】的数据库操作Service实现
 * @createDate 2025-07-10 12:45:55
 */
@Service
public class SpaceServiceImpl extends ServiceImpl<SpaceMapper, Space>
        implements SpaceService {

    @Resource
    private UserService userService;

    @Resource
    private SpaceUserService spaceUserService;

//    @Resource
//    @Lazy
//    private DynamicShardingManager dynamicShardingManager;

    @Override
    public void validSpace(Space space, Boolean isAdding) {
        ThrowUtils.throwIf(space == null, ErrorCode.PARAMS_ERROR);

        Long id = space.getId();
        String spaceName = space.getSpaceName();
        Integer spaceLevel = space.getSpaceLevel();
        SpaceLevelEnum spaceLevelEnum = SpaceLevelEnum.getEnumByValue(spaceLevel);
        SpaceTypeEnum spaceTypeEnum = SpaceTypeEnum.getEnumByValue(space.getSpaceType());

        // 校验
        ThrowUtils.throwIf(StrUtil.isBlank(spaceName), ErrorCode.PARAMS_ERROR, "空间名称不能为空");
        ThrowUtils.throwIf(spaceName.length() > 50, ErrorCode.PARAMS_ERROR, "空间名称过长");
        ThrowUtils.throwIf(spaceLevelEnum == null, ErrorCode.PARAMS_ERROR, "空间级别为空或错误");
        ThrowUtils.throwIf(spaceTypeEnum == null && space.getSpaceType() != null, ErrorCode.PARAMS_ERROR, "空间类型为空或错误");
    }

    @Override
    public LambdaQueryWrapper<Space> getLambdaQueryWrapper(SpaceQueryRequest spaceQueryRequest) {

        Long id = spaceQueryRequest.getId();
        Long userId = spaceQueryRequest.getUserId();
        String spaceName = spaceQueryRequest.getSpaceName();
        Integer spaceLevel = spaceQueryRequest.getSpaceLevel();
        String sortField = spaceQueryRequest.getSortField();
        SortOrder sortOrder = spaceQueryRequest.getSortOrder();
        Integer spaceType = spaceQueryRequest.getSpaceType();


        // 拼接查询条件
        LambdaQueryWrapper<Space> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(ObjUtil.isNotEmpty(id), Space::getId, id);
        lambdaQueryWrapper.eq(ObjUtil.isNotEmpty(userId), Space::getUserId, userId);
        lambdaQueryWrapper.eq(ObjUtil.isNotEmpty(spaceLevel), Space::getSpaceLevel, spaceLevel);
        lambdaQueryWrapper.like(StrUtil.isNotBlank(spaceName), Space::getSpaceName, spaceName);
        lambdaQueryWrapper.eq(ObjUtil.isNotNull(spaceType), Space::getSpaceType, spaceType);

        if (ObjUtil.isNotNull(sortOrder) && StrUtil.isNotBlank(sortField)) {
            boolean isAsc = SortOrder.ASC.equals(sortOrder);

            switch (sortField) {
                case "id": {
                    lambdaQueryWrapper.orderBy(true, isAsc, Space::getId);
                    break;
                }
                case "spaceName": {
                    lambdaQueryWrapper.orderBy(true, isAsc, Space::getSpaceName);
                    break;
                }
                case "spaceLevel": {
                    lambdaQueryWrapper.orderBy(true, isAsc, Space::getSpaceLevel);
                    break;
                }
                case "userId": {
                    lambdaQueryWrapper.orderBy(true, isAsc, Space::getUserId);
                    break;
                }
            }

        }

        return lambdaQueryWrapper;
    }

    @Override
    public SpaceVO getSpaceVO(Space space) {
        SpaceVO spaceVO = SpaceVO.objToVO(space);
        Long userId = spaceVO.getUserId();
        if (userId != null && userId > 0) {
            UserVO userVO = userService.getUserVo(userService.getById(userId));
            spaceVO.setUser(userVO);
        }
        return spaceVO;
    }

    @Override
    public Page<SpaceVO> listSpaceVOByPage(SpaceQueryRequest spaceQueryRequest) {

        // 校验
        ThrowUtils.throwIf(spaceQueryRequest == null, ErrorCode.PARAMS_ERROR, "请求参数为空");

        // 获取请求查询对象
        int current = spaceQueryRequest.getCurrent();
        int pageSize = spaceQueryRequest.getPageSize();

        // 查询
        Page<Space> page = this.page(new Page<>(current, pageSize), this.getLambdaQueryWrapper(spaceQueryRequest));

        // 视图转化
        Page<SpaceVO> voPage = new Page<>(current, pageSize, page.getTotal());
        voPage.setRecords(getSpaceVOForList(page.getRecords()));

        return voPage;
    }

    @Override
    public void fillSpaceBySpaceLevel(Space space) {
        SpaceLevelEnum spaceLevelEnum = SpaceLevelEnum.getEnumByValue(space.getSpaceLevel());
        ThrowUtils.throwIf(spaceLevelEnum == null, ErrorCode.PARAMS_ERROR, "空间级别未知");

        Long maxSize = space.getMaxSize();
        if (maxSize == null) {
            space.setMaxSize(spaceLevelEnum.getMaxSize());
        }

        Long maxCount = space.getMaxCount();
        if (maxCount == null) {
            space.setMaxCount(spaceLevelEnum.getMaxCount());
        }
    }

    @Override
    public boolean hasHandleAuth(Long spaceId, Long userId) {
        return hasHandleAuth(spaceId, userService.getById(userId));
    }

    @Override
    public boolean hasHandleAuth(Long spaceId, User loginUser) {
        if (ObjUtil.hasNull(spaceId, loginUser)) return false;

        Space space = this.getById(spaceId);
        ThrowUtils.throwIf(space == null, ErrorCode.NOT_FOUND_ERROR, "未找到空间");
        if (ObjUtil.equals(loginUser.getId(), space.getUserId())) {
            // 表明是所属用户
            return true;
        }

        if (userService.isAdmin(loginUser)) {
            // 表明是管理员
            return true;
        }
        return false;
    }

    @Override
    public void updateSpace(Space space) {
        // 校验图片
        this.validSpace(space, false);

        // 自动填充数据
        this.fillSpaceBySpaceLevel(space);

        // 判断是否存在
        long id = space.getId();
        Space oldSpace = this.getById(id);
        ThrowUtils.throwIf(oldSpace == null, ErrorCode.NOT_FOUND_ERROR);

        // 操作数据库
        boolean result = this.updateById(space);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
    }


    /**
     * spring提供的编程式事务控制
     */
    @Resource
    private TransactionTemplate transactionTemplate;

    @Override
    public long addSpace(SpaceAddRequest spaceAddRequest, Long userId) {
        ThrowUtils.throwIf(spaceAddRequest == null, ErrorCode.PARAMS_ERROR);

        Space space = new Space();
        BeanUtils.copyProperties(spaceAddRequest, space);

        // 为新建空间添加默认名字
        if (StrUtil.isBlank(space.getSpaceName())) {
            space.setSpaceName("默认空间");
        }

        // 设置默认的普通空间等级
        if (space.getSpaceLevel() == null) {
            space.setSpaceLevel(SpaceLevelEnum.COMMON.getValue());
        }

        // 设置默认的普通空间类型
        if (space.getSpaceType() == null) {
            space.setSpaceType(SpaceTypeEnum.PRIVATE.getValue());
        }

        // 填充容量和大小
        this.fillSpaceBySpaceLevel(space);

        // 校验
        this.validSpace(space, true);

        // 权限校验，非管理员只能创建普通权限
        space.setUserId(userId);
        ThrowUtils.throwIf(
                SpaceLevelEnum.COMMON.getValue() != space.getSpaceLevel() && !userService.isAdmin(userId),
                ErrorCode.NO_AUTH_ERROR, "无权限创建指定级别的空间"
        );

        // 重点！要对用户的操作进行加锁
        String lock = String.valueOf(userId).intern();
        synchronized (lock) {
            // 使用spring控制事务
            Long spaceId = transactionTemplate.execute(status -> {
                // 判断是否已有空间
                boolean exists = this.lambdaQuery().eq(Space::getUserId, userId)
                        .eq(Space::getSpaceType, space.getSpaceType())
                        .exists();
                ThrowUtils.throwIf(exists, ErrorCode.OPERATION_ERROR, "重复创建空间，当前只允许创建一个空间");

                // 创建
                boolean save = this.save(space);
                ThrowUtils.throwIf(!save, ErrorCode.OPERATION_ERROR, "操作失败");

                // 如果是团队空间，还要自动添加一条记录信息
                if (SpaceTypeEnum.TEAM.getValue() == space.getSpaceType()) {
                    SpaceUser spaceUser = new SpaceUser();
                    spaceUser.setSpaceId(space.getId());
                    spaceUser.setUserId(userId);
                    spaceUser.setSpaceRole(SpaceUserRoleEnum.ADMIN.getValue());

                    boolean save2 = spaceUserService.save(spaceUser);
                    ThrowUtils.throwIf(!save2, ErrorCode.OPERATION_ERROR, "团队空间信息创建失败");
                }

                // 动态添加分库分表
                // 暂时不用
//                dynamicShardingManager.createSpacePictureTable(space);

                return space.getId();
            });

            return Optional.ofNullable(spaceId).orElse(-1L);

        }
    }

    /**
     * 将实体列表转换为视图列表
     *
     * @param records 实体列表
     * @return 记录列表
     */
    private List<SpaceVO> getSpaceVOForList(List<Space> records) {
        // 空处理
        if (CollUtil.isEmpty(records)) return new ArrayList<>();

        // 列出用户集合
        Set<Long> userSet = records.stream().map(Space::getUserId).collect(Collectors.toSet());
        // 查询并匹配
        Map<Long, UserVO> userVOMap = new HashMap<>();
        for (Long userId : userSet) {
            userVOMap.put(userId, userService.getUserVo(userService.getById(userId)));
        }
        List<SpaceVO> voList = records.stream().map(SpaceVO::objToVO).collect(Collectors.toList());
        voList.forEach(e -> e.setUser(userVOMap.get(e.getUserId())));
        return voList;
    }


}




