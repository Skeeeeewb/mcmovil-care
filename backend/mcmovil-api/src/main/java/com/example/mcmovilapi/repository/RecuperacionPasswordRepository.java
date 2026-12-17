package com.example.mcmovilapi.repository;

import com.example.mcmovilapi.domain.RecuperacionPassword;
import com.example.mcmovilapi.domain.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface RecuperacionPasswordRepository extends JpaRepository<RecuperacionPassword, Long> {
    Optional<RecuperacionPassword> findTopByUsuarioAndCodigoAndUsadoFalseOrderByIdDesc(Usuario usuario, String codigo);
}
