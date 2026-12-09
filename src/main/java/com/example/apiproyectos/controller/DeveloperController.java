package com.example.apiproyectos.controller;

import java.util.List;

import com.example.apiproyectos.controller.converter.DeveloperConverter;
import com.example.apiproyectos.controller.dto.DeveloperDto;
import com.example.apiproyectos.persistance.model.Developer;
import com.example.apiproyectos.service.DeveloperService;
import com.example.apiproyectos.controller.dto.DeveloperRankingDto;

import lombok.AllArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.dao.DataIntegrityViolationException;


@RestController
@RequestMapping("/api/v1/developers")
@CrossOrigin
@AllArgsConstructor
public class DeveloperController {

    DeveloperService developerService;
    DeveloperConverter converter;

    @PostMapping
    public ResponseEntity<DeveloperDto> createDeveloper(
            @RequestBody DeveloperDto developerDto) {

        Developer developer = converter.convertToEntity(developerDto);

        Developer newDeveloper = developerService.createDeveloper(developer);

        return new ResponseEntity<>(
                converter.convertToDto(newDeveloper),
                HttpStatus.CREATED
        );
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDeveloper(@PathVariable Integer id) {

    try {
        boolean deleted = developerService.deleteDeveloper(id);

        if (!deleted) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();

    } catch (DataIntegrityViolationException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT).build();
    }
    }


    @GetMapping("/ranking")
    public ResponseEntity<List<DeveloperRankingDto>> getDevelopersRanking() {

    // Obtenemos los desarrolladores ordenados por número de proyectos
        List<DeveloperRankingDto> ranking = developerService.getDevelopersRanking();

    // Devolvemos el ranking
        return ResponseEntity.ok(ranking);
}


}
