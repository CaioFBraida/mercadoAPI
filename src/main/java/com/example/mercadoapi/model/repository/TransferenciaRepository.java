package com.example.mercadoapi.model.repository;

import com.example.mercadoapi.model.entity.Transferencia;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransferenciaRepository extends JpaRepository<Transferencia, Long> {
}
