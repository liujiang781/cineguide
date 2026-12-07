package com.muyu.cineguide.service;

import com.muyu.cineguide.enums.ACTION;
import com.muyu.cineguide.enums.ROLE;
import com.muyu.cineguide.exception.DietException;
import com.muyu.cineguide.mapper.FeedbackMapper;
import com.muyu.cineguide.mapper.SessionMapper;
import com.muyu.cineguide.model.FeedbackRequest;
import com.muyu.cineguide.model.FeedbackRow;
import com.muyu.cineguide.model.SessionMessageRow;
import org.springframework.stereotype.Service;

@Service
public class FeedbackService {

    private final SessionMapper sessionMapper;
    private final FeedbackMapper feedbackMapper;

    public FeedbackService(SessionMapper sessionMapper, FeedbackMapper feedbackMapper) {
        this.sessionMapper = sessionMapper;
        this.feedbackMapper = feedbackMapper;
    }

    public void feedback(Long userId, FeedbackRequest request){
        //校验参数请求
        if (userId == null || userId <= 0){
            throw new DietException(400,"用户id无效");
        }

        if (request == null) {
            throw new DietException(400, "反馈内容不能为空");
        }

        if (request.sessionId() == null
                || request.sessionId().isBlank()) {
            throw new DietException(400, "sessionId不能为空");
        }

        if (request.messageId() == null
                || request.messageId() <= 0) {
            throw new DietException(400, "messageId必须为正数");
        }

        if (!request.action().equals(ACTION.ADOPT) && !request.action().equals(ACTION.DISLIKE)){
            throw new DietException(
                    400, "action只支持ADOPT或DISLIKE"
            );
        }

        if (request.reason() != null
                && request.reason().length() > 512) {
            throw new DietException(400, "反馈原因不能超过512字符");
        }


        //查询消息，同时校验会话和用户归属
        SessionMessageRow message = sessionMapper.findOwnedMessage(
                request.messageId(),
                userId,
                request.sessionId()
        );

        if (message == null) {
            throw new DietException(404, "消息不存在或无权访问");
        }


        //用户自己发出的消息不予评价
        if (message.getRole() != ROLE.assistant){
            throw new DietException(400, "只能评价助手消息");
        }
        //构造数据库记录

        FeedbackRow row = new FeedbackRow();
        row.setUserId(userId);
        row.setSessionId(message.getSessionId());
        row.setMessageId(message.getId());
        row.setAction(request.action());
        row.setReason(request.reason());

        //保存反馈

        int insertRows = feedbackMapper.insert(row);
        if (insertRows != 1) {
            throw new DietException("保存反馈失败");
        }
    }

}
