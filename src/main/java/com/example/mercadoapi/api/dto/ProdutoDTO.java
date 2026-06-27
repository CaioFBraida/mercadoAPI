package com.example.mercadoapi.api.dto;

import com.example.mercadoapi.model.entity.Produto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.modelmapper.ModelMapper;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProdutoDTO {

    private Long id;
    private String nome;
    private String codigoBarras;
    private BigDecimal preco;
    private boolean ativo;
    private Integer quantidadeMinima;
    private Long idCategoria;

    public static ProdutoDTO create(Produto produto) {
        ModelMapper modelMapper = new ModelMapper();
        ProdutoDTO dto = modelMapper.map(produto, ProdutoDTO.class);
        if (produto.getCategoria() != null) {
            dto.setIdCategoria(produto.getCategoria().getId());
        }
        return dto;
    }
}
