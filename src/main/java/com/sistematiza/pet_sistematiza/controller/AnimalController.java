package com.sistematiza.pet_sistematiza.controller;

import com.sistematiza.pet_sistematiza.model.Animal;
import com.sistematiza.pet_sistematiza.service.AnimalService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/animais")
public class AnimalController {

    private final AnimalService animalService;

    @Autowired
    public AnimalController(AnimalService animalService) {
        this.animalService = animalService;
    }

    @PostMapping
    public ResponseEntity<Animal> cadastrarAnimal(@Valid @RequestBody Animal animal) {
        Animal novoAnimal = animalService.cadastrarAnimal(animal);
        return new ResponseEntity<>(novoAnimal, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<Animal>> listarTodosAnimais() {
        List<Animal> animais = animalService.listarTodosAnimais();
        return ResponseEntity.ok(animais);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Animal> buscarAnimalPorId(@PathVariable Long id) {
        Animal animal = animalService.buscarAnimalPorId(id);
        return ResponseEntity.ok(animal);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Animal> atualizarAnimal(@PathVariable Long id, @Valid @RequestBody Animal animalAtualizado) {
        Animal animal = animalService.atualizarAnimal(id, animalAtualizado);
        return ResponseEntity.ok(animal);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletarAnimal(@PathVariable Long id) {
        animalService.deletarAnimal(id);
        return ResponseEntity.noContent().build();
    }
}