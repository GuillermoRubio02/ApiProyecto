package com.example.apiproyectos.service.impl;

import java.util.List;
import java.util.Comparator;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.example.apiproyectos.controller.dto.DeveloperRankingDto;
import com.example.apiproyectos.persistance.model.Developer;
import com.example.apiproyectos.persistance.repository.DeveloperRepository;
import com.example.apiproyectos.persistance.repository.ProjectRepository;
import com.example.apiproyectos.service.DeveloperService;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class DeveloperServiceImpl implements DeveloperService {

    DeveloperRepository developerRepository;
    ProjectRepository projectRepository;

    @Override
    public Developer getDeveloperById(Integer id) {
        return developerRepository.findById(id).orElse(null);
    }

    @Override
    public Developer createDeveloper(Developer developer) {
        return developerRepository.save(developer);
    }

    @Override
    public boolean deleteDeveloper(Integer id) {

        if (!developerRepository.existsById(id)) {
            return false;
        }

        developerRepository.deleteById(id);
        return true;
    }

    // Obtener el ranking de desarrolladores
    @Override
    public List<DeveloperRankingDto> getDevelopersRanking() {

        return developerRepository.findAll()
                .stream()
                .map(developer -> new DeveloperRankingDto(
                        developer.getId(),
                        developer.getName(),
                        developer.getSurname(),
                        projectRepository.countByDevelopers_Id(developer.getId())
                ))
                .sorted(Comparator.comparingLong(
                        DeveloperRankingDto::getTotalProjects).reversed())
                .collect(Collectors.toList());
    }

}
