package com.example.apiproyectos.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.apiproyectos.persistance.model.Project;
import com.example.apiproyectos.persistance.repository.ProjectRepository;
import com.example.apiproyectos.service.ProjectService;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class ProjectServiceImpl implements ProjectService {

    ProjectRepository projectRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Project> getAllProjects() {
        return projectRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Project> getProjectsByName(String word) {
        return projectRepository.findByNameContainingIgnoreCase(word);
    }

}
