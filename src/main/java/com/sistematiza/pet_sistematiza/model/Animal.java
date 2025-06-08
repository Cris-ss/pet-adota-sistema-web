package com.sistematiza.pet_sistematiza.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

@Entity
public class Animal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "O nome do animal é obrigatório.")
    private String nome;

    @NotBlank(message = "O tipo do animal é obrigatório (Ex: Cachorro, Gato).")
    private String tipo;

    @NotNull(message = "A idade do animal é obrigatória.")
    @PositiveOrZero(message = "A idade não pode ser negativa.")
    private Integer idade;

    private String raca;

    @NotBlank(message = "O status de adoção é obrigatório.")
    private String statusAdocao; 

    private String imagemUrl; 

    private String descricao;

    
    public Animal() {
    }

    public Animal(String nome, String tipo, Integer idade, String raca, String statusAdocao, String imagemUrl, String descricao) {
        this.nome = nome;
        this.tipo = tipo;
        this.idade = idade;
        this.raca = raca;
        this.statusAdocao = statusAdocao;
        this.imagemUrl = imagemUrl;
        this.descricao = descricao;
    }

    
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public Integer getIdade() { return idade; }
    public void setIdade(Integer idade) { this.idade = idade; }
    public String getRaca() { return raca; }
    public void setRaca(String raca) { this.raca = raca; }
    public String getStatusAdocao() { return statusAdocao; }
    public void setStatusAdocao(String statusAdocao) { this.statusAdocao = statusAdocao; }
    public String getImagemUrl() { return imagemUrl; }
    public void setImagemUrl(String imagemUrl) { this.imagemUrl = imagemUrl; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
}