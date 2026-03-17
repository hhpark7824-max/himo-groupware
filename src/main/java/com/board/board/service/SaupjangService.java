package com.board.board.service;

import com.board.board.entity.SaupjangCode;
import com.board.board.repository.SaupjangRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SaupjangService {

    private final SaupjangRepository repo;

    public List<SaupjangCode> findAll() {
        return repo.findAll();
    }
}
