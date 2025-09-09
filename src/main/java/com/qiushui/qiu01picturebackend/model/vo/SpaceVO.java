package com.qiushui.qiu01picturebackend.model.vo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.qiushui.qiu01picturebackend.model.entity.Space;
import lombok.Data;
import org.springframework.beans.BeanUtils;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @author qiu
 * @version 1.0
 * @className SpaceVO
 * @packageName com.qiushui.qiu01picturebackend.model.vo
 * @Description
 * @date 2025/7/10 13:00
 * @since 1.0
 */
@Data
public class SpaceVO implements Serializable {
    private static final long serialVersionUID = 2167954837403380596L;


    /**
     * id
     */
//    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 空间名称
     */
    private String spaceName;

    /**
     * 空间级别：0-普通版 1-专业版 2-旗舰版
     */
    private Integer spaceLevel;

    /**
     * 空间图片的最大总大小
     */
    private Long maxSize;

    /**
     * 空间图片的最大数量
     */
    private Long maxCount;

    /**
     * 当前空间下图片的总大小
     */
    private Long totalSize;

    /**
     * 当前空间下的图片数量
     */
    private Long totalCount;

    /**
     * 创建用户 id
     */
    private Long userId;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 编辑时间
     */
    private Date editTime;

    /**
     * 更新时间
     */
    private Date updateTime;

    /**
     * 空间类型, 默认0为私有空间；1为团队空间
     */
    private Integer spaceType;


    /**
     * 创建用户的信息
     */
    private UserVO user;

    /**
     * 权限列表
     */
    private List<String> permissionList = new ArrayList<>();

    /**
     * 将视图对象转换为实体对象
     *
     * @param spaceVO 视图对象
     * @return 实体对象
     */
    public static Space voToObj(SpaceVO spaceVO) {
        if (spaceVO == null) return null;
        Space space = new Space();
        BeanUtils.copyProperties(spaceVO, space);
        return space;
    }

    /**
     * 将实体对象转换为视图对象
     *
     * @param space 空间实体
     * @return 空间视图对象
     */
    public static SpaceVO objToVO(Space space) {
        if (space == null) return null;
        SpaceVO spaceVO = new SpaceVO();
        BeanUtils.copyProperties(space, spaceVO);
        return spaceVO;
    }
}
