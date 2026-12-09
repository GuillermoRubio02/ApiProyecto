package com.example.apiproyectos.controller.dto;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

@Data
@Schema(description = "Información de una tecnología")
public class TechnologyDto {

    @Schema(description = "Identificador de la tecnología", example = "3")
    private Integer id;

    @Schema(description = "Nombre de la tecnología", example = "Spring Boot")
    private String name;

}
