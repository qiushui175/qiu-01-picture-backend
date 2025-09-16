package com.qiushui.qiu01picturebackend.manager.websocket;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.json.JSONUtil;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.qiushui.qiu01picturebackend.manager.websocket.disruptor.PictureEditEventProducer;
import com.qiushui.qiu01picturebackend.manager.websocket.enums.PictureEditActionEnum;
import com.qiushui.qiu01picturebackend.manager.websocket.enums.PictureEditMessageTypeEnum;
import com.qiushui.qiu01picturebackend.manager.websocket.model.PictureEditRequestMessage;
import com.qiushui.qiu01picturebackend.manager.websocket.model.PictureEditResponseMessage;
import com.qiushui.qiu01picturebackend.model.entity.User;
import com.qiushui.qiu01picturebackend.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author qiu
 * @version 1.0
 * @className PictureEditHandler
 * @packageName com.qiushui.qiu01picturebackend.manager.websocket
 * @Description
 * @date 2025/9/15 16:41
 * @since 1.0
 */
@Slf4j
@Component
public class PictureEditHandler extends TextWebSocketHandler {

    // 因为当前设置的业务是只允许一个用户进行编辑
    // 用于保存每张图片的编辑状态，key:pictureId   value:正在编辑的userId
    private final Map<Long, Long> pictureEditingUsersMap = new ConcurrentHashMap<>();

    // 用于保存所有的连接会话，key:pictureId   value:用户会话集合
    private final Map<Long, Set<WebSocketSession>> pictureSessionMap = new ConcurrentHashMap<>();

    @Resource
    private UserService userService;


    @Resource
    private PictureEditEventProducer pictureEditEventProducer;

    /**
     * 建立连接后
     *
     * @param session 会话
     * @throws Exception
     */
    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        super.afterConnectionEstablished(session);

        // 保存会话到集合中
        User user = (User) session.getAttributes().get("user");
        Long pictureId = (Long) session.getAttributes().get("pictureId");
        pictureSessionMap.putIfAbsent(pictureId, ConcurrentHashMap.newKeySet());
        pictureSessionMap.get(pictureId).add(session);

        // 构造通知
        PictureEditResponseMessage pictureEditResponseMessage = new PictureEditResponseMessage();
        pictureEditResponseMessage.setType(PictureEditMessageTypeEnum.INFO.getValue());
        String message = String.format("用户 %s 加入编辑", user.getUserName());
        pictureEditResponseMessage.setMessage(message);
        pictureEditResponseMessage.setUser(userService.getUserVo(user));

        // 广播
        broadcastToAllUser(pictureId, pictureEditResponseMessage);
    }

    /**
     * @param session 会话
     * @param message 前端传递的消息
     * @throws Exception
     */
    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        super.handleTextMessage(session, message);

        // 将消息转化
        PictureEditRequestMessage pictureEditRequestMessage = JSONUtil.toBean(message.getPayload(), PictureEditRequestMessage.class);
        String type = pictureEditRequestMessage.getType();
        PictureEditMessageTypeEnum typeEnum = PictureEditMessageTypeEnum.getEnumByValue(type);
        User user = (User) session.getAttributes().get("user");
        Long pictureId = (Long) session.getAttributes().get("pictureId");


        // 不同类型操作
//        switch (typeEnum) {
//            case ENTER_EDIT:
//                handleEnterEditMessage(pictureEditRequestMessage, session, user, pictureId);
//                break;
//            case EXIT_EDIT:
//                handleExitEditMessage(pictureEditRequestMessage, session, user, pictureId);
//                break;
//            case EDIT_ACTION:
//                handleEditActionMessage(pictureEditRequestMessage, session, user, pictureId);
//                break;
//            default:
//                // 其他消息返回错误调用提醒
//                PictureEditResponseMessage pictureEditResponseMessage = new PictureEditResponseMessage();
//                pictureEditResponseMessage.setType(PictureEditMessageTypeEnum.ERROR.getValue());
//                pictureEditResponseMessage.setMessage("消息类型错误");
//                pictureEditResponseMessage.setUser(userService.getUserVo(user));
//                session.sendMessage(new TextMessage(JSONUtil.toJsonStr(pictureEditResponseMessage)));
//                break;
//        }

        // 使用disruptor实现时间发布
        pictureEditEventProducer.publishEvent(pictureEditRequestMessage, session, user, pictureId);

    }

    /**
     * 编辑操作
     *
     * @param pictureEditRequestMessage 编辑请求
     * @param session                   会话
     * @param user                      用户
     * @param pictureId                 图片id
     */
    public void handleEditActionMessage(PictureEditRequestMessage pictureEditRequestMessage, WebSocketSession session, User user, Long pictureId) {
        // 校验当前用户和正在编辑用户是否一致
        Long editingUserId = pictureEditingUsersMap.get(pictureId);
        if (editingUserId == null || !editingUserId.equals(user.getId())) {
            log.error("非法用户编辑");
            return;
        }

        // 操作
        PictureEditActionEnum actionEnum = PictureEditActionEnum.getEnumByValue(pictureEditRequestMessage.getEditAction());
        if (actionEnum == null) {
            log.error("非法操作");
            return;
        }


        // 发送消息
        PictureEditResponseMessage pictureEditResponseMessage = new PictureEditResponseMessage();
        pictureEditResponseMessage.setType(PictureEditMessageTypeEnum.EDIT_ACTION.getValue());
        pictureEditResponseMessage.setMessage(String.format("%s 执行 %s", user.getUserName(), actionEnum.getText()));
        pictureEditResponseMessage.setEditAction(actionEnum.getValue());
        pictureEditResponseMessage.setUser(userService.getUserVo(user));

        broadcastToAllUser(pictureId, pictureEditResponseMessage, session);
    }

    /**
     * 退出编辑状态
     *
     * @param pictureEditRequestMessage 编辑请求
     * @param session                   会话
     * @param user                      用户
     * @param pictureId                 图片id
     */
    public void handleExitEditMessage(PictureEditRequestMessage pictureEditRequestMessage, WebSocketSession session, User user, Long pictureId) {
        // 确认用户
        Long editingUserId = pictureEditingUsersMap.get(pictureId);
        if (editingUserId == null || !editingUserId.equals(user.getId())) {
            log.error("非法用户编辑");
            return;
        }

        // 去锁
        pictureEditingUsersMap.remove(pictureId);

        // 发布消息
        PictureEditResponseMessage pictureEditResponseMessage = new PictureEditResponseMessage();
        pictureEditResponseMessage.setType(PictureEditMessageTypeEnum.EXIT_EDIT.getValue());
        String message = String.format("用户 %s 结束编辑", user.getUserName());
        pictureEditResponseMessage.setMessage(message);
        pictureEditResponseMessage.setUser(userService.getUserVo(user));

        broadcastToAllUser(pictureId, pictureEditResponseMessage);
    }

    /**
     * 进入编辑操作
     *
     * @param pictureEditRequestMessage 编辑请求
     * @param session                   会话
     * @param user                      用户
     * @param pictureId                 图片id
     */
    public void handleEnterEditMessage(PictureEditRequestMessage pictureEditRequestMessage, WebSocketSession session, User user, Long pictureId) {
        // 当前的逻辑是只允许一个用户编辑
        if (pictureEditingUsersMap.containsKey(pictureId)) {
            return;
        }

        // 加锁
        pictureEditingUsersMap.put(pictureId, user.getId());

        // 消息处理
        PictureEditResponseMessage pictureEditResponseMessage = new PictureEditResponseMessage();
        pictureEditResponseMessage.setType(PictureEditMessageTypeEnum.ENTER_EDIT.getValue());
        String message = String.format("用户 %s 正在编辑", user.getUserName());
        pictureEditResponseMessage.setMessage(message);
        pictureEditResponseMessage.setUser(userService.getUserVo(user));

        broadcastToAllUser(pictureId, pictureEditResponseMessage);
    }

    /**
     * 连接关闭后处理
     *
     * @param session
     * @param status
     * @throws Exception
     */
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        super.afterConnectionClosed(session, status);

        User user = (User) session.getAttributes().get("user");
        Long pictureId = (Long) session.getAttributes().get("pictureId");
        handleExitEditMessage(null, session, user, pictureId);

        Set<WebSocketSession> nowPictureEditSessionSet = pictureSessionMap.get(pictureId);
        if (nowPictureEditSessionSet == null) return;

        nowPictureEditSessionSet.remove(session);
        if (nowPictureEditSessionSet.isEmpty()) {
            pictureSessionMap.remove(pictureId);
        }

        PictureEditResponseMessage pictureEditResponseMessage = new PictureEditResponseMessage();
        pictureEditResponseMessage.setType(PictureEditMessageTypeEnum.INFO.getValue());
        String message = String.format("用户 %s 离开编辑", user.getUserName());
        pictureEditResponseMessage.setMessage(message);
        pictureEditResponseMessage.setUser(userService.getUserVo(user));

        broadcastToAllUser(pictureId, pictureEditResponseMessage);
    }

    /**
     * 广播操作给当前图片编辑的全部用户
     *
     * @param pictureId                  图片id
     * @param pictureEditResponseMessage 广播信息
     */
    private void broadcastToAllUser(Long pictureId, PictureEditResponseMessage pictureEditResponseMessage) {
        broadcastToAllUser(pictureId, pictureEditResponseMessage, null);
    }

    /**
     * 广播操作给当前图片编辑的全部用户
     *
     * @param pictureId                  图片id
     * @param pictureEditResponseMessage 广播信息
     * @param excludeSession             排除的会话
     */
    private void broadcastToAllUser(Long pictureId, PictureEditResponseMessage pictureEditResponseMessage, WebSocketSession excludeSession) {
        Set<WebSocketSession> webSocketSessions = pictureSessionMap.get(pictureId);
        if (CollUtil.isNotEmpty(webSocketSessions)) {
//            String str = JSONUtil.toJsonStr(pictureEditResponseMessage);

            ObjectMapper objectMapper = new ObjectMapper();
            SimpleModule module = new SimpleModule();
            module.addSerializer(Long.class, ToStringSerializer.instance);
            module.addSerializer(Long.TYPE, ToStringSerializer.instance);
            objectMapper.registerModule(module);
            String str = null;
            try {
                str = objectMapper.writeValueAsString(pictureEditResponseMessage);
            } catch (JsonProcessingException e) {
                throw new RuntimeException(e);
            }

            TextMessage textMessage = new TextMessage(str);
            for (WebSocketSession session : webSocketSessions) {
                if (excludeSession != null && session.equals(excludeSession)) continue;
                if (session.isOpen()) {
                    try {
                        session.sendMessage(textMessage);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }
            }
        }
    }
}
