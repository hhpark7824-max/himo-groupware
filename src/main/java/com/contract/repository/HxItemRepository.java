package com.contract.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.contract.entity.HxItem;

public interface HxItemRepository extends JpaRepository<HxItem, String> {
}