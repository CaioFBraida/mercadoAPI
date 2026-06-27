package com.example.mercadoapi.service;

import com.example.mercadoapi.exception.RegraNegocioException;
import com.example.mercadoapi.model.entity.Filial;
import com.example.mercadoapi.model.repository.FilialRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class FilialService {

    private final FilialRepository repository;

    public FilialService(FilialRepository repository) {
        this.repository = repository;
    }

    public List<Filial> getFiliais() {
        return repository.findAll();
    }

    public Optional<Filial> getFilialById(Long id) {
        return repository.findById(id);
    }

    @Transactional
    public Filial salvar(Filial filial) {
        validar(filial);
        return repository.save(filial);
    }

    @Transactional
    public void excluir(Filial filial) {
        Objects.requireNonNull(filial.getId());
        repository.delete(filial);
    }

    public void validar(Filial filial) {
        if (filial.getNome() == null || filial.getNome().trim().equals("")) {
            throw new RegraNegocioException("Nome da filial inválido");
        }
        if (filial.getIdentificacao() == null || filial.getIdentificacao().trim().equals("")) {
            throw new RegraNegocioException("Identificação da filial inválida");
        }
    }
}
