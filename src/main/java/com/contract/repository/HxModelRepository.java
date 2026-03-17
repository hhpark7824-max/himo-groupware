package com.contract.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.contract.entity.HxModel;

public interface HxModelRepository extends JpaRepository<HxModel, String> {
}