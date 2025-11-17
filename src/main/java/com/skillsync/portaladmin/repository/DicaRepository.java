package com.skillsync.portaladmin.repository;

import com.skillsync.portaladmin.model.Dica;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface DicaRepository extends JpaRepository<Dica, Long> {
    
    @Override
    @EntityGraph(attributePaths = {"usuario"})
    @Query("SELECT d FROM Dica d ORDER BY d.dataGeracao DESC")
    Page<Dica> findAll(Pageable pageable);
    
    // Método para buscar por ID com usuário carregado
    @EntityGraph(attributePaths = {"usuario"})
    @Query("SELECT d FROM Dica d WHERE d.id = :id")
    java.util.Optional<Dica> findByIdWithUsuario(Long id);
}

