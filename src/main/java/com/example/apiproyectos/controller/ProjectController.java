package com.example.apiproyectos.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.apiproyectos.controller.converter.ProjectConverter;
import com.example.apiproyectos.controller.dto.ProjectDto;
import com.example.apiproyectos.controller.dto.TechnologyDto;
import com.example.apiproyectos.controller.dto.DeveloperDto;
import com.example.apiproyectos.persistance.model.Project;
import com.example.apiproyectos.service.ProjectService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

import lombok.AllArgsConstructor;

@RestController
@RequestMapping("/api/v1/projects")
@CrossOrigin
@AllArgsConstructor
@Tag(name = "Proyectos", description = "Gestión de proyectos y sus relaciones")
public class ProjectController {

    ProjectService projectService;
    ProjectConverter converter;

    // Obtener todos los proyectos
    @Operation(
        summary = "Obtener todos los proyectos",
        description = "Devuelve los proyectos con su estado, tecnologías y desarrolladores."
    )
    @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente")
    @GetMapping
    public ResponseEntity<List<ProjectDto>> getAllProjects() {

        List<ProjectDto> projects = projectService.getAllProjects()
                .stream()
                .map(converter::convertToDto)
                .collect(Collectors.toList());

        return ResponseEntity.ok(projects);
    }

    // Buscar proyectos por nombre
    @Operation(
        summary = "Buscar proyectos por nombre",
        description = "Busca proyectos que contengan la palabra indicada, sin distinguir mayúsculas y minúsculas."
    )
    @ApiResponse(responseCode = "200", description = "Búsqueda realizada correctamente")
    @GetMapping("/{word}")
    public ResponseEntity<List<ProjectDto>> getProjectsByName(
            @Parameter(description = "Palabra que queremos buscar", example = "Game")
            @PathVariable String word) {

        List<ProjectDto> projects = projectService.getProjectsByName(word)
                .stream()
                .map(converter::convertToDto)
                .collect(Collectors.toList());

        return ResponseEntity.ok(projects);
    }

    // Crear un proyecto
    @Operation(
        summary = "Crear un proyecto",
        description = "Crea un proyecto y lo relaciona con un estado, tecnologías y desarrolladores existentes."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Proyecto creado correctamente"),
        @ApiResponse(responseCode = "400", description = "Falta el estado obligatorio"),
        @ApiResponse(responseCode = "404", description = "Alguna entidad relacionada no existe")
    })
    @PostMapping
    public ResponseEntity<ProjectDto> createProject(
            @RequestBody ProjectDto projectDto) {

        // Convertimos los datos del proyecto a entidad
        Project project = converter.convertToEntity(projectDto);

        // Obtenemos el ID del estado
        Integer statusId = projectDto.getStatus() != null
                ? projectDto.getStatus().getId()
                : null;

        // Obtenemos los IDs de las tecnologías
        List<Integer> technologyIds = projectDto.getTechnologies() != null
                ? projectDto.getTechnologies()
                        .stream()
                        .map(TechnologyDto::getId)
                        .collect(Collectors.toList())
                : List.of();

        // Obtenemos los IDs de los desarrolladores
        List<Integer> developerIds = projectDto.getDevelopers() != null
                ? projectDto.getDevelopers()
                        .stream()
                        .map(DeveloperDto::getId)
                        .collect(Collectors.toList())
                : List.of();

        // Guardamos el proyecto con sus relaciones
        Project newProject = projectService.createProject(
                project, statusId, technologyIds, developerIds);

        // Devolvemos el proyecto creado
        return new ResponseEntity<>(
                converter.convertToDto(newProject),
                HttpStatus.CREATED
        );
    }

    // Actualizar un proyecto
    @Operation(
        summary = "Actualizar un proyecto",
        description = "Modifica un proyecto existente y actualiza sus relaciones."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Proyecto actualizado correctamente"),
        @ApiResponse(responseCode = "400", description = "Datos obligatorios incorrectos o incompletos"),
        @ApiResponse(responseCode = "404", description = "Proyecto o entidad relacionada no encontrada")
    })
    @PutMapping("/{id}")
    public ResponseEntity<ProjectDto> updateProject(
            @Parameter(description = "ID del proyecto", example = "2")
            @PathVariable Integer id,
            @RequestBody ProjectDto projectDto) {

        // Convertimos los datos recibidos a entidad
        Project project = converter.convertToEntity(projectDto);

        // Obtenemos el ID del estado
        Integer statusId = projectDto.getStatus() != null
                ? projectDto.getStatus().getId()
                : null;

        // Obtenemos los IDs de las tecnologías
        List<Integer> technologyIds = projectDto.getTechnologies() != null
                ? projectDto.getTechnologies()
                        .stream()
                        .map(TechnologyDto::getId)
                        .collect(Collectors.toList())
                : List.of();

        // Obtenemos los IDs de los desarrolladores
        List<Integer> developerIds = projectDto.getDevelopers() != null
                ? projectDto.getDevelopers()
                        .stream()
                        .map(DeveloperDto::getId)
                        .collect(Collectors.toList())
                : List.of();

        // Actualizamos el proyecto con sus relaciones
        Project updatedProject = projectService.updateProject(
                id, project, statusId, technologyIds, developerIds);

        // Devolvemos el proyecto actualizado
        return ResponseEntity.ok(converter.convertToDto(updatedProject));
    }

    // Eliminar un proyecto
    @Operation(
        summary = "Eliminar un proyecto",
        description = "Elimina un proyecto y sus asociaciones, conservando las tecnologías y desarrolladores."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Proyecto eliminado correctamente"),
        @ApiResponse(responseCode = "404", description = "Proyecto no encontrado")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProject(
            @Parameter(description = "ID del proyecto", example = "2")
            @PathVariable Integer id) {

        projectService.deleteProject(id);

        return ResponseEntity.noContent().build();
    }

    // Buscar proyectos por estado
    @Operation(
        summary = "Buscar proyectos por estado",
        description = "Devuelve todos los proyectos asociados a un estado existente."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Consulta realizada correctamente"),
        @ApiResponse(responseCode = "404", description = "Estado no encontrado")
    })
    @GetMapping("/status/{statusId}")
    public ResponseEntity<List<ProjectDto>> getProjectsByStatus(
            @Parameter(description = "ID del estado", example = "1")
            @PathVariable Integer statusId) {

        List<ProjectDto> projects = projectService.getProjectsByStatus(statusId)
                .stream()
                .map(converter::convertToDto)
                .collect(Collectors.toList());

        return ResponseEntity.ok(projects);
    }

    // Asociar un desarrollador a un proyecto
    @Operation(
        summary = "Asociar un desarrollador a un proyecto",
        description = "Añade un desarrollador existente a un proyecto, evitando asociaciones duplicadas."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Desarrollador asociado correctamente"),
        @ApiResponse(responseCode = "404", description = "Proyecto o desarrollador no encontrado")
    })
    @PostMapping("/{projectId}/developers/{devId}")
    public ResponseEntity<ProjectDto> addDeveloperToProject(
            @Parameter(description = "ID del proyecto", example = "2")
            @PathVariable Integer projectId,

            @Parameter(description = "ID del desarrollador", example = "3")
            @PathVariable Integer devId) {

        Project project = projectService.addDeveloperToProject(
                projectId, devId);

        return ResponseEntity.ok(converter.convertToDto(project));
    }

}
