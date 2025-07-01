package com.qiushui.qiu01picturebackend.model.dto.picture;

import com.qiushui.qiu01picturebackend.model.vo.UserVO;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @author qiu
 * @version 1.0
 * @className PictureUploadRequest
 * @packageName com.qiushui.qiu01picturebackend.model.dto.picture
 * @Description 提供给管理员的更新接口
 * @date 2025/7/1 16:12
 * @since 1.0
 */
@Data
public class PictureUpdateRequest implements Serializable {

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

    private static final long serialVersionUID = -3468146000999401978L;
}
