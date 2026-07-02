package com.owp.fabcok.service;

import com.owp.fabcok.model.Location;
import com.owp.fabcok.repository.LocationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LocationService {
    private final LocationRepository locationRepository;

    public List<Location> getAll() {
        return locationRepository.findAll();
    }

    public Location getById(Long id) {
        return locationRepository.findById(id).orElseThrow();
    }

    public void save(Location location) {
        locationRepository.save(location);
    }

    public void update(Long id, Location updated) {
        Location location = getById(id);
        location.setCity(updated.getCity());
        location.setCountry(updated.getCountry());
        location.setContinent(updated.getContinent());
        locationRepository.save(location);
    }

    public void delete(Long id) {
        locationRepository.deleteById(id);
    }

}
