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

}
