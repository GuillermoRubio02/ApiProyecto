package com.example.apiproyectos.controller;

import java.util.List;

import com.example.apiproyectos.controller.converter.DeveloperConverter;
import com.example.apiproyectos.controller.dto.DeveloperDto;
import com.example.apiproyectos.controller.dto.DeveloperRankingDto;
import com.example.apiproyectos.persistance.model.Developer;
import com.example.apiproyectos.service.DeveloperService;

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
@RequestMapping("/api/v1/developers")
@CrossOrigin
@AllArgsConstructor
@Tag(name = "Desarrolladores", description = "Gestión de desarrolladores y ranking de participación en proyectos")
public class DeveloperController {

    DeveloperService developerService;
    DeveloperConverter converter;

    // Crear un desarrollador
    @Operation(
        summary = "Crear un desarrollador",
        description = "Registra un nuevo desarrollador con sus datos personales y enlaces profesionales."
    )
    @ApiResponse(
        responseCode = "201",
        description = "Desarrollador creado correctamente"
    )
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

    // Eliminar un desarrollador
    @Operation(
        summary = "Eliminar un desarrollador",
        description = "Elimina un desarrollador si no está asociado a ningún proyecto."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Desarrollador eliminado correctamente"),
        @ApiResponse(responseCode = "404", description = "Desarrollador no encontrado"),
        @ApiResponse(responseCode = "409", description = "El desarrollador está asociado a un proyecto")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDeveloper(
            @Parameter(description = "ID del desarrollador", example = "3")
            @PathVariable Integer id) {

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

    // Obtener el ranking de desarrolladores
    @Operation(
        summary = "Obtener ranking de desarrolladores",
        description = "Devuelve todos los desarrolladores ordenados de mayor a menor según el número de proyectos en los que participan. Incluye también los que tienen cero proyectos."
    )
    @ApiResponse(
        responseCode = "200",
        description = "Ranking obtenido correctamente"
    )
    @GetMapping("/ranking")
    public ResponseEntity<List<DeveloperRankingDto>> getDevelopersRanking() {

        List<DeveloperRankingDto> ranking = developerService.getDevelopersRanking();

        return ResponseEntity.ok(ranking);
    }

}
