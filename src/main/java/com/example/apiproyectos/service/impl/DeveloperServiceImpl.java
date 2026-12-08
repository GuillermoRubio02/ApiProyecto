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


    @Override
    public Developer createDeveloper(Developer developer) {
        return developerRepository.save(developer);
    }


    @Override
    public boolean deleteDeveloper(Integer id) {

    if (!developerRepository.existsById(id)) {
        return false;
    }

    developerRepository.deleteById(id);
    return true;
}


}
