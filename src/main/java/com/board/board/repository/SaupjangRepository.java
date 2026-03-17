package com.board.board.repository;

import com.board.board.entity.SaupjangCode;
import org.springframework.data.jpa.repository.JpaRepository;

/*
    @Repository (생략 가능)
    public interface XxxRepository extends JpaRepository<엔티티, PK타입>
*/
public interface SaupjangRepository extends JpaRepository<SaupjangCode, String> {
}
