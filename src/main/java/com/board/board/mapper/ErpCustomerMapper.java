package com.board.board.mapper;

import com.board.board.dto.CustomerRowDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ErpCustomerMapper {

    List<CustomerRowDto> searchAllCustomers(@Param("keyword") String keyword);

    List<CustomerRowDto> searchCustomersBySaupjang(
            @Param("saupjang") String saupjang,
            @Param("keyword") String keyword
    );
}