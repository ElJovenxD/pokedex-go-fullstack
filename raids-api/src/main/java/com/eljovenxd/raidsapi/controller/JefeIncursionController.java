package com.eljovenxd.raidsapi.controller;

import com.eljovenxd.raidsapi.model.JefeIncursion;
import com.eljovenxd.raidsapi.service.JefeIncursionService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;
import java.util.List;

import org.springframework.data.domain.Page;

@RestController
@RequestMapping("/api/raids") // La ruta principal de tu API
@CrossOrigin(origins = "*")
public class JefeIncursionController {

    private final JefeIncursionService service;

    public JefeIncursionController(JefeIncursionService service) {
        this.service = service;
    }

    // Reemplazamos el GET anterior por este que soporta paginación y filtros
    // Reemplazamos el GET anterior por el definitivo con ordenamiento
    @GetMapping
    public Page<JefeIncursion> listarRaids(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "") String busqueda,
            @RequestParam(defaultValue = "") String tipo,
            @RequestParam(defaultValue = "pokedexNumero") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) { // ¡Nuevos parámetros!
        
        return service.obtenerRaidsPaginadas(page, size, busqueda, tipo, sortBy, sortDir);
    }

    // Al hacer un POST a http://localhost:8080/api/raids, guarda el dato
    @PostMapping
    public JefeIncursion crearRaid(@Valid @RequestBody JefeIncursion jefe) {
        return service.guardar(jefe);
    }

    // Al hacer un PUT a http://localhost:8081/api/raids/1 (o el ID que sea)
    @PutMapping("/{id}")
    public JefeIncursion actualizarRaid(@PathVariable Long id, @Valid @RequestBody JefeIncursion jefeActualizado) {
        return service.actualizar(id, jefeActualizado);
    }

    // Al hacer un DELETE a http://localhost:8081/api/raids/1
    @DeleteMapping("/{id}")
    public void eliminarRaid(@PathVariable Long id) {
        service.eliminar(id);
    }

    // Al hacer un GET a http://localhost:8081/api/raids/nivel/5
    @GetMapping("/nivel/{nivelEstrellas}")
    public List<JefeIncursion> buscarPorNivel(@PathVariable int nivelEstrellas) {
        return service.buscarPorNivel(nivelEstrellas);
    }

    // Al hacer un GET a http://localhost:8081/api/raids/debilidad/Fantasma
    @GetMapping("/debilidad/{tipo}")
    public List<JefeIncursion> buscarPorDebilidad(@PathVariable String tipo) {
        return service.buscarPorDebilidad(tipo);
    }
}