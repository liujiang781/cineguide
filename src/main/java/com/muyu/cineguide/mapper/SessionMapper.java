package com.muyu.cineguide.mapper;

import com.muyu.cineguide.model.SessionMessageRow;
import com.muyu.cineguide.model.SessionRow;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SessionMapper {

    int createSession(SessionRow sessionRow);

    SessionRow findSession(String id, Long userId);

    int CreateMessage(SessionMessageRow sessionMessageRow);

    int updateSessionSlots(SessionRow sessionRow);
}
