package com.owp.fabcok.service;

import com.owp.fabcok.model.BoxShape;
import com.owp.fabcok.repository.BoxShapeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BoxShapeService {

    private final BoxShapeRepository boxShapeRepository;

    public List<BoxShape> getAll() {
        return boxShapeRepository.findAll();
    }
    public BoxShape getById(Long id) {
        return boxShapeRepository.findById(id).orElseThrow();
    }
    public void save(BoxShape boxShape) {
        boxShapeRepository.save(boxShape);
    }
    public void update(Long id, BoxShape updated) {
        BoxShape b = getById(id);
        b.setName(updated.getName());
        b.setRowCount(updated.getRowCount());
        b.setColumnCount(updated.getColumnCount());
        b.setBasePrice(updated.getBasePrice());
        boxShapeRepository.save(b);
    }
    public void delete(Long id) {
        boxShapeRepository.deleteById(id);
    }
}