package com.qiushui.qiu01picturebackend.model.dto.picture;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.qiushui.qiu01picturebackend.common.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @author qiu
 * @version 1.0
 * @className PictureUploadRequest
 * @packageName com.qiushui.qiu01picturebackend.model.dto.picture
 * @Description 提供给用户的编辑接口
 * @date 2025/7/1 16:12
 * @since 1.0
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class PictureQueryRequest extends PageRequest implements Serializable {

    /**
     * id
     */
    private Long id;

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
     * 用于同时搜索名称和简介
     */
    private String searchText;

    /**
     * 审核状态：0-待审核; 1-通过; 2-拒绝
     */
    private Integer reviewStatus;

    /**
     * 审核信息
     */
    private String reviewMessage;

    /**
     * 审核人 ID
     */
    private Long reviewerId;

    /**
     * 审核时间
     */
    private Date reviewTime;
    /**
     * 创建用户 id
     */
    private Long userId;

    /**
     * 所要查询的空间id
     */
    private Long spaceId;

    /**
     * 范围查询起始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date startTime;

    /**
     * 范围查询结束时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endTime;

    private static final long serialVersionUID = 1842796365125485311L;
}
