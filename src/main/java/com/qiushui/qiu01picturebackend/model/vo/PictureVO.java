package com.qiushui.qiu01picturebackend.model.vo;

import cn.hutool.json.JSONUtil;
import com.qiushui.qiu01picturebackend.model.entity.Picture;
import lombok.Data;
import org.springframework.beans.BeanUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @author qiu
 * @version 1.0
 * @className PictureVO
 * @packageName com.qiushui.qiu01picturebackend.model.vo
 * @Description
 * @date 2025/7/1 15:30
 * @since 1.0
 */
@Data
public class PictureVO {
    /**
     * id
     */
    private Long id;

    /**
     * 所属的空间，如果为null则是公开空间
     */
    private Long spaceId;

    /**
     * 图片 url
     */
    private String url;

    /**
     * 图片缩略图 url
     */
    private String thumbnailUrl;

    /**
     * 图片原图 url
     */
    private String rawUrl;

    /**
     * 图片名称
     */
    private String name;

    /**
     * 简介
     */
    private String introduction;

    /**
     * 分类
     */
    private String category;

    /**
     * 标签（JSON 数组）
     */
    private List<String> tags;

    /**
     * 图片体积
     */
    private Long picSize;

    /**
     * 图片宽度
     */
    private Integer picWidth;

    /**
     * 图片高度
     */
    private Integer picHeight;

    /**
     * 图片宽高比例
     */
    private Double picScale;

    /**
     * 图片格式
     */
    private String picFormat;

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
     * 上传图片的用户信息
     */
    private UserVO user;

    private static final long serialVersionUID = 1L;

    /**
     * 图片主色调
     */
    private String picColor;

    /**
     * 权限列表
     */
    private List<String> permissionList = new ArrayList<>();


    /**
     * 审核状态：0-待审核; 1-通过; 2-拒绝
     */
    private Integer reviewStatus;

    /**
     * 将vo视图转换为完整对象视图
     *
     * @param pictureVO vo视图
     * @return 完整对象
     */
    public static Picture voToObj(PictureVO pictureVO) {
        if (pictureVO == null) {
            return null;
        }

        Picture picture = new Picture();
        BeanUtils.copyProperties(pictureVO, picture);

        // 将标签手动转换
        picture.setTags(JSONUtil.toJsonStr(pictureVO.tags));
        return picture;
    }

    /**
     * 将完整对象转换为视图对象
     *
     * @param picture 完整对象
     * @return 视图对象
     */
    public static PictureVO objToVO(Picture picture) {
        if (picture == null) {
            return null;
        }

        PictureVO pictureVO = new PictureVO();
        BeanUtils.copyProperties(picture, pictureVO);

        // 将标签手动转换
        pictureVO.setTags(JSONUtil.toList(picture.getTags(), String.class));
        return pictureVO;
    }
}