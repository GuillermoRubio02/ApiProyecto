package com.example.apiproyectos.persistance.repository;

import com.example.apiproyectos.persistance.model.Project;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;

import java.util.List;

public interface ProjectRepository extends JpaRepository<Project, Integer> {

    @Override
    @EntityGraph(attributePaths = {"status", "technologies", "developers"})
    List<Project> findAll();

    @EntityGraph(attributePaths = {"status", "technologies", "developers"})
    List<Project> findByNameContainingIgnoreCase(String word);

    @EntityGraph(attributePaths = {"status", "technologies", "developers"})
    List<Project> findByStatus_Id(Integer statusId);

    long countByDevelopers_Id(Integer developerId);


}
