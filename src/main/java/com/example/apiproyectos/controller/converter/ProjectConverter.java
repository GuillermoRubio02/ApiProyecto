package com.example.apiproyectos.controller.converter;

import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.example.apiproyectos.controller.dto.ProjectDto;
import com.example.apiproyectos.persistance.model.Project;

import lombok.AllArgsConstructor;

@Component
@AllArgsConstructor
public class ProjectConverter {

    private final StatusConverter statusConverter;
    private final TechnologyConverter technologyConverter;
    private final DeveloperConverter developerConverter;

    public ProjectDto convertToDto(Project project) {

        if (project == null) {
            return null;
        }

        ProjectDto projectDto = new ProjectDto();

        projectDto.setId(project.getId());
        projectDto.setName(project.getName());
        projectDto.setDescription(project.getDescription());
        projectDto.setStartDate(project.getStartDate());
        projectDto.setEndDate(project.getEndDate());
        projectDto.setRepositoryUrl(project.getRepositoryUrl());
        projectDto.setDemoUrl(project.getDemoUrl());
        projectDto.setPicture(project.getPicture());

        // Convertir el estado
        if (project.getStatus() != null) {
            projectDto.setStatus(
                statusConverter.convertToDto(project.getStatus())
            );
        }

        // Convertir las tecnologías
        projectDto.setTechnologies(
            project.getTechnologies().stream()
                .map(technologyConverter::convertToDto)
                .collect(Collectors.toList())
        );

        // Convertir los desarrolladores
        projectDto.setDevelopers(
            project.getDevelopers().stream()
                .map(developerConverter::convertToDto)
                .collect(Collectors.toList())
        );

        return projectDto;
    }

    public Project convertToEntity(ProjectDto projectDto) {

        Project project = new Project();

        project.setName(projectDto.getName());
        project.setDescription(projectDto.getDescription());
        project.setStartDate(projectDto.getStartDate());
        project.setEndDate(projectDto.getEndDate());
        project.setRepositoryUrl(projectDto.getRepositoryUrl());
        project.setDemoUrl(projectDto.getDemoUrl());
        project.setPicture(projectDto.getPicture());

        return project;
    }
}
