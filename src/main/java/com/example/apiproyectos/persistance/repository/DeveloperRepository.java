package com.example.apiproyectos.persistance.repository;

import com.example.apiproyectos.persistance.model.Developer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DeveloperRepository extends JpaRepository<Developer, Integer> {

}
