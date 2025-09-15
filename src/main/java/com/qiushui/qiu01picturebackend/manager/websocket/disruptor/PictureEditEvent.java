package com.qiushui.qiu01picturebackend.manager.websocket.disruptor;

import com.qiushui.qiu01picturebackend.manager.websocket.model.PictureEditRequestMessage;
import com.qiushui.qiu01picturebackend.model.entity.User;
import lombok.Data;
import org.springframework.web.socket.WebSocketSession;

/**
 * @author qiu
 * @version 1.0
 * @className PictureEditEvent
 * @packageName com.qiushui.qiu01picturebackend.manager.websocket.disruptor
 * @Description
 * @date 2025/9/15 20:46
 * @since 1.0
 */
@Data
public class PictureEditEvent {

    /**
     * 消息
     */
    private PictureEditRequestMessage pictureEditRequestMessage;

    /**
     * 当前用户的 session
     */
    private WebSocketSession session;

    /**
     * 当前用户
     */
    private User user;

    /**
     * 图片 id
     */
    private Long pictureId;

}

