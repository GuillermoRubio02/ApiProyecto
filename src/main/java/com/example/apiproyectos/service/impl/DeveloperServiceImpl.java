package com.example.apiproyectos.service.impl;

import org.springframework.stereotype.Service;

import com.example.apiproyectos.persistance.model.Developer;
import com.example.apiproyectos.persistance.repository.DeveloperRepository;
import com.example.apiproyectos.service.DeveloperService;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class DeveloperServiceImpl implements DeveloperService {

    DeveloperRepository developerRepository;

    @Override
    public Developer getDeveloperById(Integer id) {
        return developerRepository.findById(id).orElse(null);
    }

}
