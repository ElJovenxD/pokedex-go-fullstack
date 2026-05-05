package com.eljovenxd.raidsapi.repository;

import com.eljovenxd.raidsapi.model.JefeIncursion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface JefeIncursionRepository extends JpaRepository<JefeIncursion, Long> {
    
    List<JefeIncursion> findByNivelEstrellas(int nivel);

    List<JefeIncursion> findByDebilidadPrincipalContainingIgnoreCase(String tipoDebilidad);

    // ¡NUEVO! Método para filtrar y paginar al mismo tiempo
    Page<JefeIncursion> findByNombreContainingIgnoreCaseAndTipoContainingIgnoreCase(
        String nombre, String tipo, Pageable pageable
    );
}