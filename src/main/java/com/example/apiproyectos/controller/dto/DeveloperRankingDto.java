package com.example.apiproyectos.controller.dto;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import io.swagger.v3.oas.annotations.media.Schema;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Participación de un desarrollador en los proyectos")
public class DeveloperRankingDto {

    @Schema(description = "Identificador del desarrollador", example = "2")
    private Integer id;

    @Schema(description = "Nombre del desarrollador", example = "Ana")
    private String name;

    @Schema(description = "Apellidos del desarrollador", example = "López")
    private String surname;

    @Schema(description = "Número de proyectos en los que participa", example = "3")
    private Long totalProjects;

}
