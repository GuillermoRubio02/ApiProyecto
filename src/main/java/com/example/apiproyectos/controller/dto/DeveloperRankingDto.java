package com.example.apiproyectos.controller.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DeveloperRankingDto {

    private Integer id;
    private String name;
    private String surname;
    private Long totalProjects;

}
