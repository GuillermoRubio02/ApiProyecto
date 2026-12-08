package com.example.apiproyectos.service.impl;

import org.springframework.stereotype.Service;

import com.example.apiproyectos.persistance.model.Technology;
import com.example.apiproyectos.persistance.repository.TechnologyRepository;
import com.example.apiproyectos.service.TechnologyService;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class TechnologyServiceImpl implements TechnologyService {

    TechnologyRepository technologyRepository;

    @Override
    public Technology getTechnologyById(Integer id) {
        return technologyRepository.findById(id).orElse(null);
    }

    @Override
    public Technology createTechnology(Technology technology) {
        return technologyRepository.save(technology);
    }


    @Override
    public boolean deleteTechnology(Integer id) {

    if (!technologyRepository.existsById(id)) {
        return false;
    }

    technologyRepository.deleteById(id);
    return true;
}


}
