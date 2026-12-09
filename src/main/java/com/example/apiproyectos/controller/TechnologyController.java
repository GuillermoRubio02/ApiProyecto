
package com.example.apiproyectos.controller;

import com.example.apiproyectos.controller.converter.TechnologyConverter;
import com.example.apiproyectos.controller.dto.TechnologyDto;
import com.example.apiproyectos.persistance.model.Technology;
import com.example.apiproyectos.service.TechnologyService;

import lombok.AllArgsConstructor;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

@RestController
@RequestMapping("/api/v1/technologies")
@CrossOrigin
@AllArgsConstructor
@Tag(name = "Tecnologías", description = "Gestión de las tecnologías utilizadas en los proyectos")
public class TechnologyController {

    TechnologyService technologyService;
    TechnologyConverter converter;

    // Crear una tecnología
    @Operation(
        summary = "Crear una tecnología",
        description = "Registra una nueva tecnología en la base de datos."
    )
    @ApiResponse(
        responseCode = "201",
        description = "Tecnología creada correctamente"
    )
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

    // Eliminar una tecnología
    @Operation(
        summary = "Eliminar una tecnología",
        description = "Elimina una tecnología siempre que no esté asociada a ningún proyecto."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Tecnología eliminada correctamente"),
        @ApiResponse(responseCode = "404", description = "Tecnología no encontrada"),
        @ApiResponse(responseCode = "409", description = "La tecnología está asociada a un proyecto")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTechnology(
            @Parameter(description = "ID de la tecnología", example = "3")
            @PathVariable Integer id) {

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
