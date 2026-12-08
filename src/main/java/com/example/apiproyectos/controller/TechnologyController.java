package com.example.apiproyectos.controller;

import com.example.apiproyectos.controller.converter.TechnologyConverter;
import com.example.apiproyectos.controller.dto.TechnologyDto;
import com.example.apiproyectos.persistance.model.Technology;
import com.example.apiproyectos.service.TechnologyService;

import lombok.AllArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.dao.DataIntegrityViolationException;

@RestController
@RequestMapping("/api/v1/technologies")
@CrossOrigin
@AllArgsConstructor
public class TechnologyController {

    TechnologyService technologyService;
    TechnologyConverter converter;

    @PostMapping
    public ResponseEntity<TechnologyDto> createTechnology(
            @RequestBody TechnologyDto technologyDto) {

        Technology technology = converter.convertToEntity(technologyDto);

        Technology newTechnology = technologyService.createTechnology(technology);

        return new ResponseEntity<>(
                converter.convertToDto(newTechnology),
                HttpStatus.CREATED
        );
    }


    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTechnology(@PathVariable Integer id) {

    try {
        boolean deleted = technologyService.deleteTechnology(id);

        if (!deleted) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();

    } catch (DataIntegrityViolationException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT).build();
    }
}

}
