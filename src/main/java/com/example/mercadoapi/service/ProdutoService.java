package com.example.mercadoapi.service;

import com.example.mercadoapi.exception.RegraNegocioException;
import com.example.mercadoapi.model.entity.Produto;
import com.example.mercadoapi.model.repository.ProdutoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class ProdutoService {

    private final ProdutoRepository repository;

    public ProdutoService(ProdutoRepository repository) {
        this.repository = repository;
    }

    public List<Produto> getProdutos() {
        return repository.findAll();
    }

    public Optional<Produto> getProdutoById(Long id) {
        return repository.findById(id);
    }

    @Transactional
    public Produto salvar(Produto produto) {
        validar(produto);
        return repository.save(produto);
    }

    @Transactional
    public Produto inativar(Long id) {
        Produto produto = repository.findById(id)
                .orElseThrow(() -> new RegraNegocioException("Produto não encontrado"));
        produto.setAtivo(false);
        return repository.save(produto);
    }

    @Transactional
    public Produto reativar(Long id) {
        Produto produto = repository.findById(id)
                .orElseThrow(() -> new RegraNegocioException("Produto não encontrado"));
        produto.setAtivo(true);
        return repository.save(produto);
    }

    @Transactional
    public void excluir(Produto produto) {
        Objects.requireNonNull(produto.getId());
        repository.delete(produto);
    }

    public void validar(Produto produto) {
        if (produto.getNome() == null || produto.getNome().trim().equals("")) {
            throw new RegraNegocioException("Nome do produto inválido");
        }
        if (produto.getCodigoBarras() == null || produto.getCodigoBarras().trim().equals("")) {
            throw new RegraNegocioException("Código de barras inválido");
        }
        if (produto.getPreco() == null || produto.getPreco().doubleValue() <= 0) {
            throw new RegraNegocioException("Preço inválido");
        }
        if (produto.getCategoria() == null || produto.getCategoria().getId() == null) {
            throw new RegraNegocioException("Categoria inválida");
        }
        if (produto.getQuantidadeMinima() == null || produto.getQuantidadeMinima() < 0) {
            throw new RegraNegocioException("Quantidade mínima inválida");
        }
    }
}
