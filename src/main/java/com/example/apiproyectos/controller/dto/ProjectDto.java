package com.example.apiproyectos.controller.dto;

import java.time.LocalDate;
import java.util.List;

import lombok.Data;

@Data
public class ProjectDto {

    private Integer id;

    private String name;

    private String description;

    private LocalDate startDate;

    private LocalDate endDate;

    private String repositoryUrl;

    private String demoUrl;

    private String picture;

    private StatusDto status;

    private List<TechnologyDto> technologies;

    private List<DeveloperDto> developers;

}
