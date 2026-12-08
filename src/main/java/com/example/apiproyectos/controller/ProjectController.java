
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

import lombok.AllArgsConstructor;

@RestController
@RequestMapping("/api/v1/projects")
@CrossOrigin
@AllArgsConstructor
public class ProjectController {

    ProjectService projectService;
    ProjectConverter converter;

    @GetMapping
    public ResponseEntity<List<ProjectDto>> getAllProjects() {

        List<ProjectDto> projects = projectService.getAllProjects()
                .stream()
                .map(converter::convertToDto)
                .collect(Collectors.toList());

        return ResponseEntity.ok(projects);
    }

    @GetMapping("/{word}")
    public ResponseEntity<List<ProjectDto>> getProjectsByName(
            @PathVariable String word) {

        List<ProjectDto> projects = projectService.getProjectsByName(word)
                .stream()
                .map(converter::convertToDto)
                .collect(Collectors.toList());

        return ResponseEntity.ok(projects);
    }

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

    @PutMapping("/{id}")
    public ResponseEntity<ProjectDto> updateProject(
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


    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProject(@PathVariable Integer id) {

    // Eliminamos el proyecto mediante el servicio
        projectService.deleteProject(id);

    // Devolvemos 204 si se ha eliminado correctamente
        return ResponseEntity.noContent().build();
    }


    @GetMapping("/status/{statusId}")
    public ResponseEntity<List<ProjectDto>> getProjectsByStatus(
            @PathVariable Integer statusId) {

    // Buscamos los proyectos que tienen ese estado
        List<ProjectDto> projects = projectService.getProjectsByStatus(statusId)
                .stream()
                .map(converter::convertToDto)
                .collect(Collectors.toList());

    // Devolvemos los proyectos encontrados
        return ResponseEntity.ok(projects);
    }

    @PostMapping("/{projectId}/developers/{devId}")
    public ResponseEntity<ProjectDto> addDeveloperToProject(
            @PathVariable Integer projectId,
            @PathVariable Integer devId) {

    // Asociamos el desarrollador al proyecto
        Project project = projectService.addDeveloperToProject(
                projectId, devId);

    // Devolvemos el proyecto con el desarrollador asociado
        return ResponseEntity.ok(converter.convertToDto(project));
    }


}
