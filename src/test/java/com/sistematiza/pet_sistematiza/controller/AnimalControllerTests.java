package com.sistematiza.pet_sistematiza.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.sistematiza.pet_sistematiza.model.Animal;
import com.sistematiza.pet_sistematiza.repository.AnimalRepository;

/** Testa a API REST de ponta a ponta: requisição HTTP, validação, serviço e banco H2. */
@SpringBootTest
@AutoConfigureMockMvc
class AnimalControllerTests {

    private static final String REX = """
            {"nome":"Rex","tipo":"Cachorro","idade":3,"raca":"Vira-lata","statusAdocao":"Disponível"}
            """;

    @Autowired
    private MockMvc mvc;

    @Autowired
    private AnimalRepository repository;

    @BeforeEach
    void limparBanco() {
        repository.deleteAll();
    }

    private Long salvarRex() {
        return repository.save(new Animal("Rex", "Cachorro", 3, "Vira-lata", "Disponível", null, null)).getId();
    }

    @Test
    void cadastraAnimalValido() throws Exception {
        mvc.perform(post("/api/animais").contentType(MediaType.APPLICATION_JSON).content(REX))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nome").value("Rex"));

        mvc.perform(get("/api/animais"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void recusaAnimalSemNomeEComIdadeNegativa() throws Exception {
        String invalido = """
                {"nome":"","tipo":"Gato","idade":-1,"statusAdocao":"Disponível"}
                """;

        mvc.perform(post("/api/animais").contentType(MediaType.APPLICATION_JSON).content(invalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.nome").value("O nome do animal é obrigatório."))
                .andExpect(jsonPath("$.idade").value("A idade não pode ser negativa."));
    }

    @Test
    void buscaAnimalPorId() throws Exception {
        mvc.perform(get("/api/animais/{id}", salvarRex()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tipo").value("Cachorro"));
    }

    @Test
    void devolve404QuandoAnimalNaoExiste() throws Exception {
        mvc.perform(get("/api/animais/999999")).andExpect(status().isNotFound());
        mvc.perform(delete("/api/animais/999999")).andExpect(status().isNotFound());
    }

    @Test
    void atualizaAnimal() throws Exception {
        String adotado = REX.replace("Disponível", "Adotado");

        mvc.perform(put("/api/animais/{id}", salvarRex()).contentType(MediaType.APPLICATION_JSON).content(adotado))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusAdocao").value("Adotado"));
    }

    @Test
    void removeAnimal() throws Exception {
        Long id = salvarRex();

        mvc.perform(delete("/api/animais/{id}", id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/animais/{id}", id)).andExpect(status().isNotFound());
    }
}
