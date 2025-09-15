package com.qiushui.qiu01picturebackend.manager.websocket.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author qiu
 * @version 1.0
 * @className PictureEditRequestMessage
 * @packageName com.qiushui.qiu01picturebackend.manager.websocket.model
 * @Description
 * @date 2025/9/15 16:09
 * @since 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PictureEditRequestMessage implements Serializable {

    private static final long serialVersionUID = 3973511308731090875L;
    /**
     * 消息类型，例如 "ENTER_EDIT", "EXIT_EDIT", "EDIT_ACTION"
     */
    private String type;

    /**
     * 执行的编辑动作
     */
    private String editAction;
}
