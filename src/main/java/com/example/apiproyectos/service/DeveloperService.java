package com.example.apiproyectos.service;

import com.example.apiproyectos.persistance.model.Developer;

public interface DeveloperService {

    public Developer getDeveloperById(Integer id);

    Developer createDeveloper(Developer developer);

    boolean deleteDeveloper(Integer id);


}
