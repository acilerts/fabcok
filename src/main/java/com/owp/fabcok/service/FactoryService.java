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

    public void save(Factory factory) {
        factoryRepository.save(factory);
    }

    public void update(Long id, Factory updated) {
        Factory factory = getById(id);
        factory.setName(updated.getName());
        factory.setPib(updated.getPib());
        factory.setLocation(updated.getLocation());
        factoryRepository.save(factory);
    }

    public void delete(Long id) {
        factoryRepository.deleteById(id);
    }

}
