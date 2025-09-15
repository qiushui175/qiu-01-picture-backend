package com.qiushui.qiu01picturebackend.manager.websocket.model;

import com.qiushui.qiu01picturebackend.model.vo.UserVO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author qiu
 * @version 1.0
 * @className PictureEditResponseMessage
 * @packageName com.qiushui.qiu01picturebackend.manager.websocket.model
 * @Description
 * @date 2025/9/15 16:49
 * @since 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PictureEditResponseMessage implements Serializable {

    private static final long serialVersionUID = -7306595257765079294L;
    /**
     * 消息类型，例如 "INFO", "ERROR", "ENTER_EDIT", "EXIT_EDIT", "EDIT_ACTION"
     */
    private String type;

    /**
     * 信息
     */
    private String message;

    /**
     * 执行的编辑动作
     */
    private String editAction;

    /**
     * 用户信息
     */
    private UserVO user;

}
