package com.example.mercadoapi.model.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Transferencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Filial filialOrigem;

    @ManyToOne
    private Filial filialDestino;

    @ManyToOne
    private Produto produto;

    private Integer quantidade;
    private LocalDateTime dataHora;
}
