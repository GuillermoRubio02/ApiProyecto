package com.example.apiproyectos.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.apiproyectos.controller.converter.ProjectConverter;
import com.example.apiproyectos.controller.dto.ProjectDto;
import com.example.apiproyectos.service.ProjectService;

import lombok.AllArgsConstructor;

@RestController
@RequestMapping("/api/v1/projects")
@CrossOrigin
@AllArgsConstructor
public class ProjectController {

    ProjectService projectService;

    ProjectConverter converter;

    // Obtener todos los proyectos
    @GetMapping
    public ResponseEntity<List<ProjectDto>> getAllProjects() {

        return ResponseEntity.ok(
            projectService.getAllProjects()
                .stream()
                .map(converter::convertToDto)
                .collect(Collectors.toList())
        );
    }

    // Buscar proyectos por nombre
    @GetMapping("/{word}")
    public ResponseEntity<List<ProjectDto>> getProjectsByName(
            @PathVariable String word) {

        return ResponseEntity.ok(
            projectService.getProjectsByName(word)
                .stream()
                .map(converter::convertToDto)
                .collect(Collectors.toList())
        );
    }

}
