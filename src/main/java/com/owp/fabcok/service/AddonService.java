package com.owp.fabcok.service;

import com.owp.fabcok.model.Addon;
import com.owp.fabcok.repository.AddonRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AddonService {
    private final AddonRepository addonRepository;

    public List<Addon> getAll() {
        return addonRepository.findAll();
    }
    public Addon getById(Long id) {
        return addonRepository.findById(id).orElseThrow();
    }
    public void save(Addon addon) {
        addonRepository.save(addon);
    }
    public void update(Long id, String name, Double price) {
        Addon addon = getById(id);
        addon.setName(name);
        addon.setPrice(price);

        addonRepository.save(addon);
    }

    public void delete(Long id) { addonRepository.deleteById(id); }

}
