package com.board.board.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface AuthorityResultMapper {
    String selectUserLevel(@Param("userId") String userId);
    String selectSaupjangName(@Param("saupjang") String saupjang);
}