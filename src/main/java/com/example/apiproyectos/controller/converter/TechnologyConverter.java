package com.example.apiproyectos.controller.converter;

import org.springframework.stereotype.Component;

import com.example.apiproyectos.controller.dto.TechnologyDto;
import com.example.apiproyectos.persistance.model.Technology;

@Component
public class TechnologyConverter {

    public TechnologyDto convertToDto(Technology technology) {

        if (technology == null) {
            return null;
        }

        TechnologyDto technologyDto = new TechnologyDto();

        technologyDto.setId(technology.getId());
        technologyDto.setName(technology.getName());

        return technologyDto;
    }

    public Technology convertToEntity(TechnologyDto technologyDto) {

        Technology technology = new Technology();

        technology.setName(technologyDto.getName());

        return technology;
    }
}
