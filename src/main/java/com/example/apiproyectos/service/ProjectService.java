package com.example.apiproyectos.service;

import java.util.List;

import com.example.apiproyectos.persistance.model.Project;

public interface ProjectService {

    public List<Project> getAllProjects();

    public List<Project> getProjectsByName(String word);

}
