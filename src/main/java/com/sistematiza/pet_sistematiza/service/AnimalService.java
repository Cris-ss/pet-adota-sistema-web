package com.sistematiza.pet_sistematiza.service;

import com.sistematiza.pet_sistematiza.model.Animal;
import com.sistematiza.pet_sistematiza.repository.AnimalRepository;
import com.sistematiza.pet_sistematiza.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AnimalService {

    private final AnimalRepository animalRepository;

    @Autowired
    public AnimalService(AnimalRepository animalRepository) {
        this.animalRepository = animalRepository;
    }

    public Animal cadastrarAnimal(Animal animal) {
        return animalRepository.save(animal);
    }

    public List<Animal> listarTodosAnimais() {
        return animalRepository.findAll();
    }

    public Animal buscarAnimalPorId(Long id) {
        return animalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Animal não encontrado com o ID: " + id));
    }

    public Animal atualizarAnimal(Long id, Animal animalAtualizado) {
        Animal animalExistente = buscarAnimalPorId(id);

        animalExistente.setNome(animalAtualizado.getNome());
        animalExistente.setTipo(animalAtualizado.getTipo());
        animalExistente.setIdade(animalAtualizado.getIdade());
        animalExistente.setRaca(animalAtualizado.getRaca());
        animalExistente.setStatusAdocao(animalAtualizado.getStatusAdocao());
        animalExistente.setImagemUrl(animalAtualizado.getImagemUrl());
        animalExistente.setDescricao(animalAtualizado.getDescricao());

        return animalRepository.save(animalExistente);
    }

    public void deletarAnimal(Long id) {
        if (!animalRepository.existsById(id)) {
            throw new ResourceNotFoundException("Animal não encontrado com o ID: " + id + " para exclusão.");
        }
        animalRepository.deleteById(id);
    }
}