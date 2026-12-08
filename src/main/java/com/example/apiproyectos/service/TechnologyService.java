package com.example.apiproyectos.service;

import com.example.apiproyectos.persistance.model.Technology;

public interface TechnologyService {

    public Technology getTechnologyById(Integer id);

    public Technology createTechnology(Technology technology);

    boolean deleteTechnology(Integer id);

}
