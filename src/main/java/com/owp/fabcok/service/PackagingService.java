package com.owp.fabcok.service;

import com.owp.fabcok.model.Packaging;
import com.owp.fabcok.repository.PackagingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PackagingService {
    private final PackagingRepository packagingRepository;

    public List<Packaging> getAll() {
        return packagingRepository.findAll();
    }

    public Packaging getById(Long id) {
        return packagingRepository.findById(id).orElseThrow();
    }

    public void save(Packaging packaging) {
        packagingRepository.save(packaging);
    }

    public void update(Long id, String name, Double price) {
        Packaging p = getById(id);
        p.setName(name);
        p.setPrice(price);

        packagingRepository.save(p);
    }

    public void delete(Long id) {
        packagingRepository.deleteById(id);
    }
}
