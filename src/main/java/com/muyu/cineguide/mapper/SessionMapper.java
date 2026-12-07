package com.muyu.cineguide.mapper;

import com.muyu.cineguide.model.SessionMessageRow;
import com.muyu.cineguide.model.SessionRow;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface SessionMapper {

    int createSession(SessionRow sessionRow);

    SessionRow findSession(String id, Long userId);

    int createMessage(SessionMessageRow sessionMessageRow);

    int updateSessionSlots(SessionRow sessionRow);

    int updateRecommend(String sessionId, Long userId, String recommendationsJson);

    SessionMessageRow findOwnedMessage(Long messageId, Long userId,String sessionId);

    List<SessionMessageRow> findRecentMessages(String sessionId, Long userId, int limit);
}
