package com.example.apiproyectos.service;

import java.util.List;

import com.example.apiproyectos.persistance.model.Developer;
import com.example.apiproyectos.controller.dto.DeveloperRankingDto;

public interface DeveloperService {

    public Developer getDeveloperById(Integer id);

    Developer createDeveloper(Developer developer);

    boolean deleteDeveloper(Integer id);

    List<DeveloperRankingDto> getDevelopersRanking();

}
