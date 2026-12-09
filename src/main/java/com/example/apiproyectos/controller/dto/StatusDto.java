package com.example.apiproyectos.controller.dto;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

@Data
@Schema(description = "Información del estado de un proyecto")
public class StatusDto {

    @Schema(description = "Identificador del estado", example = "1")
    private Integer id;

    @Schema(description = "Nombre del estado", example = "En desarrollo")
    private String name;

}
