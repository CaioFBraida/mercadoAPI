package com.example.mercadoapi.api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MovimentacaoDTO {

    private Long idFilial;
    private Long idProduto;
    private Integer quantidade;
}
