package com.example.mercadoapi.api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransferenciaDTO {

    private Long idFilialOrigem;
    private Long idFilialDestino;
    private Long idProduto;
    private Integer quantidade;
}
