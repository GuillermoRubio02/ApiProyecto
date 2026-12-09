package com.example.apiproyectos.controller.dto;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

@Data
@Schema(description = "Información de un desarrollador")
public class DeveloperDto {

    @Schema(description = "Identificador del desarrollador", example = "3")
    private Integer id;

    @Schema(description = "Nombre del desarrollador", example = "Ana")
    private String name;

    @Schema(description = "Apellidos del desarrollador", example = "López")
    private String surname;

    @Schema(description = "Correo electrónico", example = "ana@example.com")
    private String email;

    @Schema(
        description = "Enlace al perfil de LinkedIn",
        example = "https://linkedin.com/in/ana"
    )
    private String linkedinUrl;

    @Schema(
        description = "Enlace al perfil de GitHub",
        example = "https://github.com/ana"
    )
    private String githubUrl;

}
