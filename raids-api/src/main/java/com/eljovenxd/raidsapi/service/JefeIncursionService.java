package com.eljovenxd.raidsapi.service;

import com.eljovenxd.raidsapi.model.JefeIncursion;
import com.eljovenxd.raidsapi.repository.JefeIncursionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class JefeIncursionService {

    private final JefeIncursionRepository repository;

    // Inyección de dependencias
    public JefeIncursionService(JefeIncursionRepository repository) {
        this.repository = repository;
    }

    // --- NUEVO MÉTODO DE PAGINACIÓN DINÁMICA ---
    public Page<JefeIncursion> obtenerRaidsPaginadas(int page, int size, String busqueda, String tipo, String sortBy, String sortDir) {
        
        // Magia: Decide si ordenar de menor a mayor (asc) o de mayor a menor (desc)
        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
                    Sort.by(sortBy).descending() : 
                    Sort.by(sortBy).ascending();
                    
        Pageable paginacion = PageRequest.of(page, size, sort);
        return repository.findByNombreContainingIgnoreCaseAndTipoContainingIgnoreCase(busqueda, tipo, paginacion);
    }
    // -----------------------------------

    // Método para obtener todos los jefes (Sin paginar, por si lo ocupas en otro lado)
    public List<JefeIncursion> obtenerTodos() {
        return repository.findAll();
    }

    // Método para guardar un nuevo jefe
    public JefeIncursion guardar(JefeIncursion jefe) {
        return repository.save(jefe);
    }

    // Método para eliminar por ID
    public void eliminar(Long id) {
        repository.deleteById(id);
    }

    // Método para actualizar un jefe existente
    public JefeIncursion actualizar(Long id, JefeIncursion datosNuevos) {
        return repository.findById(id).map(jefeExistente -> {
            jefeExistente.setNombre(datosNuevos.getNombre());
            jefeExistente.setNivelEstrellas(datosNuevos.getNivelEstrellas());
            jefeExistente.setTipo(datosNuevos.getTipo());
            jefeExistente.setDebilidadPrincipal(datosNuevos.getDebilidadPrincipal());
            return repository.save(jefeExistente);
        }).orElseThrow(() -> new RuntimeException("Jefe de incursión no encontrado con el ID: " + id)); 
    }

    // Buscar por nivel de estrellas
    public List<JefeIncursion> buscarPorNivel(int nivel) {
        return repository.findByNivelEstrellas(nivel);
    }

    // Buscar por debilidad
    public List<JefeIncursion> buscarPorDebilidad(String tipo) {
        return repository.findByDebilidadPrincipalContainingIgnoreCase(tipo);
    }
}