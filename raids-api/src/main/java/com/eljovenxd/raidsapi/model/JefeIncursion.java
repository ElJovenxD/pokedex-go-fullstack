package com.eljovenxd.raidsapi.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
// ¡Importante! Tienes que importar estas clases de validación:
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
@Entity
public class JefeIncursion {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "El nombre del Pokémon no puede estar vacío")
    private String nombre; 
    
    @Min(value = 1, message = "El nivel mínimo es 1 estrella")
    @Max(value = 6, message = "El nivel máximo es 6 estrellas (Megas)")
    private int nivelEstrellas; 
    
    @NotBlank(message = "El tipo es obligatorio")
    private String tipo; 
    
    private String debilidadPrincipal;

    // Constructor vacío (obligatorio para Spring)
    public JefeIncursion() {}
    private String imagenUrl;
    private String imagenShinyUrl;
    private String climaPotenciador;
    private int ataqueBase;
    private int defensaBase;
    private int hpBase;
    private int cpMin; // Nivel 20
    private int cpMax; // Nivel 20 (100% IV)
    private int cpMinClima; // Nivel 25
    private int cpMaxClima; // Nivel 25 (100% IV)
    private String ataquesRapidos;
    private String ataquesCargados;
    private boolean shinyDisponible;
    private int pokedexNumero;

    // Acuérdate de generar los Getters y Setters de estas 5 variables al final de la clase.

    // ¡Aquí van tus Getters y Setters para todas las variables!
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public int getNivelEstrellas() { return nivelEstrellas; }
    public void setNivelEstrellas(int nivelEstrellas) { this.nivelEstrellas = nivelEstrellas; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public String getDebilidadPrincipal() { return debilidadPrincipal; }
    public void setDebilidadPrincipal(String debilidadPrincipal) { this.debilidadPrincipal = debilidadPrincipal; }
    public String getImagenUrl() {
        return imagenUrl;
    }

    public void setImagenUrl(String imagenUrl) {
        this.imagenUrl = imagenUrl;
    }

    public String getImagenShinyUrl() {
        return imagenShinyUrl;
    }

    public void setImagenShinyUrl(String imagenShinyUrl) {
        this.imagenShinyUrl = imagenShinyUrl;
    }

    public String getClimaPotenciador() {
        return climaPotenciador;
    }

    public void setClimaPotenciador(String climaPotenciador) {
        this.climaPotenciador = climaPotenciador;
    }

    public int getAtaqueBase() {
        return ataqueBase;
    }

    public void setAtaqueBase(int ataqueBase) {
        this.ataqueBase = ataqueBase;
    }

    public int getDefensaBase() {
        return defensaBase;
    }

    public void setDefensaBase(int defensaBase) {
        this.defensaBase = defensaBase;
    }

    public int getHpBase() {
        return hpBase;
    }

    public void setHpBase(int hpBase) {
        this.hpBase = hpBase;
    }

    public int getCpMin() {
        return cpMin;
    }

    public void setCpMin(int cpMin) {
        this.cpMin = cpMin;
    }

    public int getCpMax() {
        return cpMax;
    }

    public void setCpMax(int cpMax) {
        this.cpMax = cpMax;
    }

    public int getCpMinClima() {
        return cpMinClima;
    }

    public void setCpMinClima(int cpMinClima) {
        this.cpMinClima = cpMinClima;
    }

    public int getCpMaxClima() {
        return cpMaxClima;
    }

    public void setCpMaxClima(int cpMaxClima) {
        this.cpMaxClima = cpMaxClima;
    }

    public String getAtaquesRapidos() {
        return ataquesRapidos;
    }

    public void setAtaquesRapidos(String ataquesRapidos) {
        this.ataquesRapidos = ataquesRapidos;
    }

    public String getAtaquesCargados() {
        return ataquesCargados;
    }

    public void setAtaquesCargados(String ataquesCargados) {
        this.ataquesCargados = ataquesCargados;
    }

    public boolean isShinyDisponible() {
        return shinyDisponible;
    }

    public void setShinyDisponible(boolean shinyDisponible) {
        this.shinyDisponible = shinyDisponible;
    }

    public int getPokedexNumero() {
        return pokedexNumero;
    }

    public void setPokedexNumero(int pokedexNumero) {
        this.pokedexNumero = pokedexNumero;
    }
}