package com.qiushui.qiu01picturebackend.manager.websocket.disruptor;

import com.lmax.disruptor.RingBuffer;
import com.lmax.disruptor.dsl.Disruptor;
import com.qiushui.qiu01picturebackend.manager.websocket.model.PictureEditRequestMessage;
import com.qiushui.qiu01picturebackend.model.entity.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketSession;

import javax.annotation.PreDestroy;
import javax.annotation.Resource;

/**
 * @author qiu
 * @version 1.0
 * @className PictureEditEventProducer
 * @packageName com.qiushui.qiu01picturebackend.manager.websocket.disruptor
 * @Description
 * @date 2025/9/15 21:05
 * @since 1.0
 */
@Component
@Slf4j
public class PictureEditEventProducer {

    @Resource
    private Disruptor<PictureEditEvent> pictureEditEventDisruptor;

    /**
     * 发布一个事件
     * @param pictureEditRequestMessage 请求消息
     * @param session 会话
     * @param user 用户
     * @param pictureId 图片id
     */
    public void publishEvent(PictureEditRequestMessage pictureEditRequestMessage, WebSocketSession session, User user, Long pictureId) {
        RingBuffer<PictureEditEvent> ringBuffer = pictureEditEventDisruptor.getRingBuffer();
        long next = ringBuffer.next();
        PictureEditEvent pictureEditEvent = ringBuffer.get(next);

        pictureEditEvent.setPictureEditRequestMessage(pictureEditRequestMessage);
        pictureEditEvent.setSession(session);
        pictureEditEvent.setUser(user);
        pictureEditEvent.setPictureId(pictureId);

        ringBuffer.publish(next);
    }

    /**
     * 优雅停机
     */
    @PreDestroy
    public void destroy(){
        pictureEditEventDisruptor.shutdown();
    }
}
