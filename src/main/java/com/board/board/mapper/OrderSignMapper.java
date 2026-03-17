package com.board.board.mapper;

import com.board.board.dto.OrderSignResultDto;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;
import java.util.Map;

@Mapper
public interface OrderSignMapper {
    List<OrderSignResultDto> selectOrderSignList(Map<String, Object> params);
}