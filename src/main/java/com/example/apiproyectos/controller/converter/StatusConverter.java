package com.example.apiproyectos.controller.converter;

import org.springframework.stereotype.Component;

import com.example.apiproyectos.controller.dto.StatusDto;
import com.example.apiproyectos.persistance.model.Status;

@Component
public class StatusConverter {

    public StatusDto convertToDto(Status status) {

        if (status == null) {
            return null;
        }

        StatusDto statusDto = new StatusDto();

        statusDto.setId(status.getId());
        statusDto.setName(status.getName());

        return statusDto;
    }

    public Status convertToEntity(StatusDto statusDto) {

        Status status = new Status();

        status.setName(statusDto.getName());

        return status;
    }
}
