
package com.example.apiproyectos.controller.dto;

import java.time.LocalDate;
import java.util.List;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

@Data
@Schema(description = "Información de un proyecto y sus relaciones")
public class ProjectDto {

    @Schema(description = "Identificador del proyecto", example = "2")
    private Integer id;

    @Schema(description = "Nombre del proyecto", example = "GameDex")
    private String name;

    @Schema(
        description = "Descripción del proyecto",
        example = "Aplicación para gestionar una biblioteca de videojuegos"
    )
    private String description;

    @Schema(description = "Fecha de inicio", example = "2026-12-01")
    private LocalDate startDate;

    @Schema(description = "Fecha de finalización", example = "2027-06-30")
    private LocalDate endDate;

    @Schema(
        description = "URL del repositorio del proyecto",
        example = "https://github.com/GuillermoRubio02/GameDex"
    )
    private String repositoryUrl;

    @Schema(description = "URL de la demostración del proyecto")
    private String demoUrl;

    @Schema(description = "Imagen del proyecto")
    private String picture;

    @Schema(description = "Estado asociado al proyecto")
    private StatusDto status;

    @Schema(description = "Tecnologías utilizadas en el proyecto")
    private List<TechnologyDto> technologies;

    @Schema(description = "Desarrolladores que participan en el proyecto")
    private List<DeveloperDto> developers;

}
