package com.example.mercadoapi.model.repository;

import com.example.mercadoapi.model.entity.EstoqueFilial;
import com.example.mercadoapi.model.entity.Filial;
import com.example.mercadoapi.model.entity.Produto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EstoqueFilialRepository extends JpaRepository<EstoqueFilial, Long> {

    List<EstoqueFilial> findByFilial(Filial filial);

    List<EstoqueFilial> findByProduto(Produto produto);

    Optional<EstoqueFilial> findByFilialAndProduto(Filial filial, Produto produto);

    List<EstoqueFilial> findByFilialAndQuantidadeLessThan(Filial filial, Integer quantidade);
}
