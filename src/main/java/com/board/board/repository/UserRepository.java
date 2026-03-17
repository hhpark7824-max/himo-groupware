package com.board.board.repository;

import com.board.board.entity.User;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, String> {

    long countByUserId(String userId);

    boolean existsByUserId(String userId);

    Optional<User> findByUserId(String userId);

    Page<User> findByUserIdContainingIgnoreCaseOrSaupjangContainingIgnoreCase(
        String userId,
        String saupjang,
        Pageable pageable
    );

    @Query("""
        select u
          from User u
         where (:kw is null or :kw = ''
                or lower(u.userId) like lower(concat('%', :kw, '%'))
                or lower(u.kname) like lower(concat('%', :kw, '%'))
                or lower(u.saupjang) like lower(concat('%', :kw, '%'))
               )
    """)
    Page<User> searchUsers(@Param("kw") String keyword, Pageable pageable);
}