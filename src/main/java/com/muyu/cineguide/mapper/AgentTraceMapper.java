package com.muyu.cineguide.mapper;

import com.muyu.cineguide.model.RequestTraceRow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface AgentTraceMapper {

    int insert(RequestTraceRow row);

    RequestTraceRow findByTraceId(Long userId, String traceId);

    List<RequestTraceRow> findBySessionId(Long userId, String sessionId, Integer limit);

    List<RequestTraceRow> findByTimeRange(@Param("userId") Long userId,
                                          @Param("startAt") LocalDateTime startAt,
                                          @Param("endAt") LocalDateTime endAt,
                                          @Param("safeOnlyUnlabeled") boolean safeOnlyUnlabeled,
                                          @Param("limit") int limit);
}
