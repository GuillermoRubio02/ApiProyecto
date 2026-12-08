
package com.example.apiproyectos.service.impl;

import java.util.List;
import java.util.Set;
import java.util.HashSet;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;

import com.example.apiproyectos.persistance.model.Project;
import com.example.apiproyectos.persistance.model.Status;
import com.example.apiproyectos.persistance.model.Technology;
import com.example.apiproyectos.persistance.model.Developer;

import com.example.apiproyectos.persistance.repository.ProjectRepository;
import com.example.apiproyectos.persistance.repository.StatusRepository;
import com.example.apiproyectos.persistance.repository.TechnologyRepository;
import com.example.apiproyectos.persistance.repository.DeveloperRepository;

import com.example.apiproyectos.service.ProjectService;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class ProjectServiceImpl implements ProjectService {

    ProjectRepository projectRepository;
    StatusRepository statusRepository;
    TechnologyRepository technologyRepository;
    DeveloperRepository developerRepository;

    // Obtener todos los proyectos
    @Override
    @Transactional(readOnly = true)
    public List<Project> getAllProjects() {
        return projectRepository.findAll();
    }

    // Buscar proyectos por nombre
    @Override
    @Transactional(readOnly = true)
    public List<Project> getProjectsByName(String word) {
        return projectRepository.findByNameContainingIgnoreCase(word);
    }

    // Crear un proyecto
    @Override
    @Transactional
    public Project createProject(Project project, Integer statusId,
            List<Integer> technologyIds, List<Integer> developerIds) {

        // Comprobamos y buscamos el estado del proyecto
        if (statusId == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "El estado es obligatorio");
        }

        Status status = statusRepository.findById(statusId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Estado no encontrado"));

        project.setStatus(status);

        // Buscamos las tecnologías asociadas
        Set<Technology> technologies = new HashSet<>();

        if (technologyIds != null) {
            for (Integer id : technologyIds) {

                Technology technology = technologyRepository.findById(id)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND, "Tecnología no encontrada"));

                technologies.add(technology);
            }
        }

        project.setTechnologies(technologies);

        // Buscamos los desarrolladores asociados
        Set<Developer> developers = new HashSet<>();

        if (developerIds != null) {
            for (Integer id : developerIds) {

                Developer developer = developerRepository.findById(id)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND, "Desarrollador no encontrado"));

                developers.add(developer);
            }
        }

        project.setDevelopers(developers);

        // Guardamos el proyecto y sus relaciones en MySQL
        project.setId(null);
        return projectRepository.save(project);
    }

    // Actualizar un proyecto
    @Override
    @Transactional
    public Project updateProject(Integer id, Project project, Integer statusId,
            List<Integer> technologyIds, List<Integer> developerIds) {

        // Buscamos el proyecto que queremos modificar
        Project existingProject = projectRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Proyecto no encontrado"));

        // Comprobamos y buscamos el estado
        if (statusId == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "El estado es obligatorio");
        }

        Status status = statusRepository.findById(statusId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Estado no encontrado"));

        // Buscamos las tecnologías asociadas
        Set<Technology> technologies = new HashSet<>();

        if (technologyIds != null) {
            for (Integer technologyId : technologyIds) {

                if (technologyId == null) {
                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST, "ID de tecnología obligatorio");
                }

                Technology technology = technologyRepository.findById(technologyId)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND, "Tecnología no encontrada"));

                technologies.add(technology);
            }
        }

        // Buscamos los desarrolladores asociados
        Set<Developer> developers = new HashSet<>();

        if (developerIds != null) {
            for (Integer developerId : developerIds) {

                if (developerId == null) {
                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST, "ID de desarrollador obligatorio");
                }

                Developer developer = developerRepository.findById(developerId)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND, "Desarrollador no encontrado"));

                developers.add(developer);
            }
        }

        // Actualizamos los datos del proyecto
        existingProject.setName(project.getName());
        existingProject.setDescription(project.getDescription());
        existingProject.setStartDate(project.getStartDate());
        existingProject.setEndDate(project.getEndDate());
        existingProject.setRepositoryUrl(project.getRepositoryUrl());
        existingProject.setDemoUrl(project.getDemoUrl());
        existingProject.setPicture(project.getPicture());

        // Actualizamos las relaciones
        existingProject.setStatus(status);
        existingProject.setTechnologies(technologies);
        existingProject.setDevelopers(developers);

        // Guardamos los cambios en MySQL
        return projectRepository.save(existingProject);
    }

    // Eliminar un proyecto
    @Override
    @Transactional
    public void deleteProject(Integer id) {

        // Buscamos el proyecto que queremos eliminar
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Proyecto no encontrado"));

        // Eliminamos el proyecto de MySQL
        projectRepository.delete(project);
    }

    // Buscar proyectos por estado
    @Override
    @Transactional(readOnly = true)
    public List<Project> getProjectsByStatus(Integer statusId) {

        // Comprobamos que el estado existe
        if (!statusRepository.existsById(statusId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Estado no encontrado");
        }

        // Buscamos los proyectos asociados a ese estado
        return projectRepository.findByStatus_Id(statusId);
    }

    // Asociar un desarrollador a un proyecto
    @Override
    @Transactional
    public Project addDeveloperToProject(Integer projectId, Integer devId) {

        // Buscamos el proyecto
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Proyecto no encontrado"));

        // Buscamos el desarrollador
        Developer developer = developerRepository.findById(devId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Desarrollador no encontrado"));

        // Comprobamos si ya está asociado
        boolean exists = project.getDevelopers().stream()
                .anyMatch(d -> d.getId().equals(devId));

        // Lo añadimos solamente si no estaba asociado
        if (!exists) {
            project.getDevelopers().add(developer);
        }

        // Guardamos la relación en MySQL
        return projectRepository.save(project);
    }

}
