package com.example.apiproyectos.persistance.repository;

import com.example.apiproyectos.persistance.model.Technology;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TechnologyRepository extends JpaRepository<Technology, Integer> {

}
