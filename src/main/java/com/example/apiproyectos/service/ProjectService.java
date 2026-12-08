
package com.example.apiproyectos.service;

import java.util.List;

import com.example.apiproyectos.persistance.model.Project;

public interface ProjectService {

    public List<Project> getAllProjects();

    public List<Project> getProjectsByName(String word);

    public Project createProject(Project project, Integer statusId,
            List<Integer> technologyIds, List<Integer> developerIds);

    public Project updateProject(Integer id, Project project,
            Integer statusId, List<Integer> technologyIds,
            List<Integer> developerIds);

    public void deleteProject(Integer id);

    public List<Project> getProjectsByStatus(Integer statusId);

    public Project addDeveloperToProject(Integer projectId, Integer devId);



}
