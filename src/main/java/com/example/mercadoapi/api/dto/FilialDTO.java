package com.example.mercadoapi.api.dto;

import com.example.mercadoapi.model.entity.Filial;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.modelmapper.ModelMapper;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FilialDTO {

    private Long id;
    private String nome;
    private String identificacao;
    private boolean ativo;

    public static FilialDTO create(Filial filial) {
        ModelMapper modelMapper = new ModelMapper();
        FilialDTO dto = modelMapper.map(filial, FilialDTO.class);
        return dto;
    }
}
