package com.owp.fabcok.service;

import com.owp.fabcok.model.Factory;
import com.owp.fabcok.repository.FactoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FactoryService {
    private final FactoryRepository factoryRepository;

    public List<Factory> getAll() {
        return factoryRepository.findAll();
    }

    public Factory getById(Long id) {
        return factoryRepository.findById(id).orElseThrow();
    }
}
