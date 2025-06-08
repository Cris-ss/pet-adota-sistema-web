package com.sistematiza.pet_sistematiza.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.sistematiza.pet_sistematiza.model.Animal;
import com.sistematiza.pet_sistematiza.service.AnimalService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/web/animais") 
public class AnimalWebController {

    private final AnimalService animalService;

    @Autowired
    public AnimalWebController(AnimalService animalService) {
        this.animalService = animalService;
    }

    
    @GetMapping
    public String listarAnimais(Model model) {
        List<Animal> animais = animalService.listarTodosAnimais();
        model.addAttribute("animais", animais);
        return "animais"; 
    }

    @GetMapping("/home") 
    public String mostrarPaginaPrincipalHome(Model model) {
        List<Animal> animais = animalService.listarTodosAnimais();
        model.addAttribute("animais", animais);
        return "home-animais"; 
    }

   
    @GetMapping("/detalhes/{id}")
    public String mostrarDetalhesAnimal(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            Animal animal = animalService.buscarAnimalPorId(id);
            model.addAttribute("animal", animal);
            return "animal-detalhes"; 
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("mensagemErro", "Animal não encontrado.");
            
            return "redirect:/web/animais/home";
        }
    }

    
    @GetMapping("/novo")
    public String mostrarFormularioDeAdicao(Model model) {
        model.addAttribute("animal", new Animal());
        model.addAttribute("pageTitle", "Cadastrar Novo Animal");
        return "animal-form"; 
    }

    
    @PostMapping("/salvar")
    public String salvarAnimal(@Valid @ModelAttribute("animal") Animal animal,
                               BindingResult bindingResult,
                               RedirectAttributes redirectAttributes,
                               Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("pageTitle", animal.getId() == null ? "Cadastrar Novo Animal" : "Editar Animal");
            return "animal-form"; 
        }

        if (animal.getId() == null) {
            animalService.cadastrarAnimal(animal);
            redirectAttributes.addFlashAttribute("mensagemSucesso", "Animal cadastrado com sucesso!");
        } else {
            animalService.atualizarAnimal(animal.getId(), animal);
            redirectAttributes.addFlashAttribute("mensagemSucesso", "Animal atualizado com sucesso!");
        }
        return "redirect:/web/animais/home"; 
    }

    
    @GetMapping("/editar/{id}")
    public String mostrarFormularioDeEdicao(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            Animal animal = animalService.buscarAnimalPorId(id);
            model.addAttribute("animal", animal);
            model.addAttribute("pageTitle", "Editar Animal (ID: " + id + ")");
            return "animal-form";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("mensagemErro", "Animal não encontrado.");
            return "redirect:/web/animais";
        }
    }

    
    @GetMapping("/deletar/{id}")
    public String deletarAnimal(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            animalService.deletarAnimal(id);
            redirectAttributes.addFlashAttribute("mensagemSucesso", "Animal deletado com sucesso!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("mensagemErro", "Erro ao deletar animal: " + e.getMessage());
        }
        return "redirect:/web/animais";
    }
}