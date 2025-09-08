package com.qiushui.qiu01picturebackend.model.vo;

import com.qiushui.qiu01picturebackend.model.entity.SpaceUser;
import lombok.Data;
import org.springframework.beans.BeanUtils;

import java.io.Serializable;
import java.util.Date;

/**
 *
 */
@Data
public class SpaceUserVO implements Serializable {
    private static final long serialVersionUID = 1533117724615535438L;

    /**
     * id
     */
    private Long id;

    /**
     * 空间 id
     */
    private Long spaceId;

    /**
     * 用户 id
     */
    private Long userId;

    /**
     * 空间角色：viewer/editor/admin
     */
    private String spaceRole;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;

    /**
     * 用户信息
     */
    private UserVO userVO;

    /**
     * 空间信息
     */
    private SpaceVO spaceVO;


    /**
     * 视图转实体类
     *
     * @param spaceUserVO 视图
     * @return 实体
     */
    public static SpaceUser voToObj(SpaceUserVO spaceUserVO) {
        if (spaceUserVO == null) return null;
        SpaceUser spaceUser = new SpaceUser();
        BeanUtils.copyProperties(spaceUserVO, spaceUser);
        return spaceUser;
    }

    /**
     * 实体转视图
     *
     * @param spaceUser 实体
     * @return 视图
     */
    public static SpaceUserVO objToVO(SpaceUser spaceUser) {
        if (spaceUser == null) return null;
        SpaceUserVO spaceUserVO = new SpaceUserVO();
        BeanUtils.copyProperties(spaceUser, spaceUserVO);
        return spaceUserVO;
    }
}
