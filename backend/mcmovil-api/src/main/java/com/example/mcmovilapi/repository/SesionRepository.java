package com.example.mcmovilapi.repository;

import com.example.mcmovilapi.domain.Sesion;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SesionRepository extends JpaRepository<Sesion, String> {
}
