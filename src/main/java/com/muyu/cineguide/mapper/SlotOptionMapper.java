package com.muyu.cineguide.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SlotOptionMapper {

    List<String> findSlotOptions(@Param("slotName") String slotName);

}
