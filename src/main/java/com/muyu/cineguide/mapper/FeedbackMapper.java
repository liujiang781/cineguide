package com.muyu.cineguide.mapper;

import com.muyu.cineguide.model.FeedbackRow;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface FeedbackMapper {

    int insert(FeedbackRow row);
}
