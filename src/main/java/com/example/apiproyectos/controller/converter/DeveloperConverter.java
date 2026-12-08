package com.example.apiproyectos.controller.converter;

import org.springframework.stereotype.Component;

import com.example.apiproyectos.controller.dto.DeveloperDto;
import com.example.apiproyectos.persistance.model.Developer;

@Component
public class DeveloperConverter {

    public DeveloperDto convertToDto(Developer developer) {

        if (developer == null) {
            return null;
        }

        DeveloperDto developerDto = new DeveloperDto();

        developerDto.setId(developer.getId());
        developerDto.setName(developer.getName());
        developerDto.setSurname(developer.getSurname());
        developerDto.setEmail(developer.getEmail());
        developerDto.setLinkedinUrl(developer.getLinkedinUrl());
        developerDto.setGithubUrl(developer.getGithubUrl());

        return developerDto;
    }

    public Developer convertToEntity(DeveloperDto developerDto) {

        Developer developer = new Developer();

        developer.setName(developerDto.getName());
        developer.setSurname(developerDto.getSurname());
        developer.setEmail(developerDto.getEmail());
        developer.setLinkedinUrl(developerDto.getLinkedinUrl());
        developer.setGithubUrl(developerDto.getGithubUrl());

        return developer;
    }
}
