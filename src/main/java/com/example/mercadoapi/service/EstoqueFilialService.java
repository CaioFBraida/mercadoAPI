package com.example.mercadoapi.service;

import com.example.mercadoapi.exception.RegraNegocioException;
import com.example.mercadoapi.model.entity.*;
import com.example.mercadoapi.model.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class EstoqueFilialService {

    private final EstoqueFilialRepository estoqueFilialRepository;
    private final MovimentacaoRepository movimentacaoRepository;
    private final TransferenciaRepository transferenciaRepository;
    private final FilialRepository filialRepository;
    private final ProdutoRepository produtoRepository;

    public EstoqueFilialService(EstoqueFilialRepository estoqueFilialRepository,
                                MovimentacaoRepository movimentacaoRepository,
                                TransferenciaRepository transferenciaRepository,
                                FilialRepository filialRepository,
                                ProdutoRepository produtoRepository) {
        this.estoqueFilialRepository = estoqueFilialRepository;
        this.movimentacaoRepository = movimentacaoRepository;
        this.transferenciaRepository = transferenciaRepository;
        this.filialRepository = filialRepository;
        this.produtoRepository = produtoRepository;
    }

    public List<EstoqueFilial> getEstoqueByFilial(Long filialId) {
        Filial filial = filialRepository.findById(filialId)
                .orElseThrow(() -> new RegraNegocioException("Filial não encontrada"));
        return estoqueFilialRepository.findByFilial(filial);
    }

    public List<EstoqueFilial> getEstoqueByProduto(Long produtoId) {
        Produto produto = produtoRepository.findById(produtoId)
                .orElseThrow(() -> new RegraNegocioException("Produto não encontrado"));
        return estoqueFilialRepository.findByProduto(produto);
    }

    public List<EstoqueFilial> getEstoqueBaixo(Long filialId) {
        Filial filial = filialRepository.findById(filialId)
                .orElseThrow(() -> new RegraNegocioException("Filial não encontrada"));
        List<EstoqueFilial> itens = estoqueFilialRepository.findByFilial(filial);
        return itens.stream()
                .filter(e -> e.getQuantidade() < e.getProduto().getQuantidadeMinima())
                .collect(java.util.stream.Collectors.toList());
    }

    @Transactional
    public EstoqueFilial registrarEntrada(Long filialId, Long produtoId, Integer quantidade) {
        if (quantidade == null || quantidade <= 0) {
            throw new RegraNegocioException("Quantidade de entrada deve ser maior que zero");
        }

        Produto produto = produtoRepository.findById(produtoId)
                .orElseThrow(() -> new RegraNegocioException("Produto não encontrado"));

        if (!produto.isAtivo()) {
            throw new RegraNegocioException("Produto inativo não pode movimentar estoque");
        }

        Filial filial = filialRepository.findById(filialId)
                .orElseThrow(() -> new RegraNegocioException("Filial não encontrada"));

        EstoqueFilial estoque = estoqueFilialRepository
                .findByFilialAndProduto(filial, produto)
                .orElseGet(() -> {
                    EstoqueFilial novo = new EstoqueFilial();
                    novo.setFilial(filial);
                    novo.setProduto(produto);
                    novo.setQuantidade(0);
                    return novo;
                });

        estoque.setQuantidade(estoque.getQuantidade() + quantidade);
        estoqueFilialRepository.save(estoque);

        Movimentacao mov = new Movimentacao();
        mov.setEstoqueFilial(estoque);
        mov.setTipo(TipoMovimentacao.ENTRADA);
        mov.setQuantidade(quantidade);
        mov.setDataHora(LocalDateTime.now());
        movimentacaoRepository.save(mov);

        return estoque;
    }

    @Transactional
    public EstoqueFilial registrarSaida(Long filialId, Long produtoId, Integer quantidade) {
        if (quantidade == null || quantidade <= 0) {
            throw new RegraNegocioException("Quantidade de saída deve ser maior que zero");
        }

        Produto produto = produtoRepository.findById(produtoId)
                .orElseThrow(() -> new RegraNegocioException("Produto não encontrado"));

        if (!produto.isAtivo()) {
            throw new RegraNegocioException("Produto inativo não pode movimentar estoque");
        }

        Filial filial = filialRepository.findById(filialId)
                .orElseThrow(() -> new RegraNegocioException("Filial não encontrada"));

        EstoqueFilial estoque = estoqueFilialRepository
                .findByFilialAndProduto(filial, produto)
                .orElseThrow(() -> new RegraNegocioException("Produto não encontrado no estoque da filial"));

        if (estoque.getQuantidade() < quantidade) {
            throw new RegraNegocioException("Estoque insuficiente para a saída solicitada");
        }

        estoque.setQuantidade(estoque.getQuantidade() - quantidade);
        estoqueFilialRepository.save(estoque);

        Movimentacao mov = new Movimentacao();
        mov.setEstoqueFilial(estoque);
        mov.setTipo(TipoMovimentacao.SAIDA);
        mov.setQuantidade(quantidade);
        mov.setDataHora(LocalDateTime.now());
        movimentacaoRepository.save(mov);

        return estoque;
    }

    @Transactional
    public EstoqueFilial ajustarEstoque(Long filialId, Long produtoId, Integer novaQuantidade) {
        if (novaQuantidade == null || novaQuantidade < 0) {
            throw new RegraNegocioException("Nova quantidade não pode ser negativa");
        }

        Produto produto = produtoRepository.findById(produtoId)
                .orElseThrow(() -> new RegraNegocioException("Produto não encontrado"));

        if (!produto.isAtivo()) {
            throw new RegraNegocioException("Produto inativo não pode ter estoque ajustado");
        }

        Filial filial = filialRepository.findById(filialId)
                .orElseThrow(() -> new RegraNegocioException("Filial não encontrada"));

        EstoqueFilial estoque = estoqueFilialRepository
                .findByFilialAndProduto(filial, produto)
                .orElseGet(() -> {
                    EstoqueFilial novo = new EstoqueFilial();
                    novo.setFilial(filial);
                    novo.setProduto(produto);
                    novo.setQuantidade(0);
                    return novo;
                });

        estoque.setQuantidade(novaQuantidade);
        estoqueFilialRepository.save(estoque);

        Movimentacao mov = new Movimentacao();
        mov.setEstoqueFilial(estoque);
        mov.setTipo(TipoMovimentacao.AJUSTE);
        mov.setQuantidade(novaQuantidade);
        mov.setDataHora(LocalDateTime.now());
        movimentacaoRepository.save(mov);

        return estoque;
    }

    @Transactional
    public Transferencia transferir(Long filialOrigemId, Long filialDestinoId, Long produtoId, Integer quantidade) {
        if (quantidade == null || quantidade <= 0) {
            throw new RegraNegocioException("Quantidade para transferência deve ser maior que zero");
        }
        if (filialOrigemId.equals(filialDestinoId)) {
            throw new RegraNegocioException("Filial de origem e destino não podem ser iguais");
        }

        Produto produto = produtoRepository.findById(produtoId)
                .orElseThrow(() -> new RegraNegocioException("Produto não encontrado"));

        if (!produto.isAtivo()) {
            throw new RegraNegocioException("Produto inativo não pode ser transferido");
        }

        Filial origem = filialRepository.findById(filialOrigemId)
                .orElseThrow(() -> new RegraNegocioException("Filial de origem não encontrada"));

        Filial destino = filialRepository.findById(filialDestinoId)
                .orElseThrow(() -> new RegraNegocioException("Filial de destino não encontrada"));

        EstoqueFilial estoqueOrigem = estoqueFilialRepository
                .findByFilialAndProduto(origem, produto)
                .orElseThrow(() -> new RegraNegocioException("Produto não encontrado no estoque da filial de origem"));

        if (estoqueOrigem.getQuantidade() < quantidade) {
            throw new RegraNegocioException("Estoque insuficiente na filial de origem para a transferência");
        }

        estoqueOrigem.setQuantidade(estoqueOrigem.getQuantidade() - quantidade);
        estoqueFilialRepository.save(estoqueOrigem);

        Movimentacao movSaida = new Movimentacao();
        movSaida.setEstoqueFilial(estoqueOrigem);
        movSaida.setTipo(TipoMovimentacao.SAIDA);
        movSaida.setQuantidade(quantidade);
        movSaida.setDataHora(LocalDateTime.now());
        movimentacaoRepository.save(movSaida);

        EstoqueFilial estoqueDestino = estoqueFilialRepository
                .findByFilialAndProduto(destino, produto)
                .orElseGet(() -> {
                    EstoqueFilial novo = new EstoqueFilial();
                    novo.setFilial(destino);
                    novo.setProduto(produto);
                    novo.setQuantidade(0);
                    return novo;
                });

        estoqueDestino.setQuantidade(estoqueDestino.getQuantidade() + quantidade);
        estoqueFilialRepository.save(estoqueDestino);

        Movimentacao movEntrada = new Movimentacao();
        movEntrada.setEstoqueFilial(estoqueDestino);
        movEntrada.setTipo(TipoMovimentacao.ENTRADA);
        movEntrada.setQuantidade(quantidade);
        movEntrada.setDataHora(LocalDateTime.now());
        movimentacaoRepository.save(movEntrada);

        Transferencia transferencia = new Transferencia();
        transferencia.setFilialOrigem(origem);
        transferencia.setFilialDestino(destino);
        transferencia.setProduto(produto);
        transferencia.setQuantidade(quantidade);
        transferencia.setDataHora(LocalDateTime.now());
        return transferenciaRepository.save(transferencia);
    }

    public List<Movimentacao> getHistorico(Long filialId, Long produtoId) {
        Filial filial = filialRepository.findById(filialId)
                .orElseThrow(() -> new RegraNegocioException("Filial não encontrada"));
        Produto produto = produtoRepository.findById(produtoId)
                .orElseThrow(() -> new RegraNegocioException("Produto não encontrado"));
        EstoqueFilial estoque = estoqueFilialRepository
                .findByFilialAndProduto(filial, produto)
                .orElseThrow(() -> new RegraNegocioException("Produto não encontrado no estoque da filial"));
        return movimentacaoRepository.findByEstoqueFilialOrderByDataHoraDesc(estoque);
    }
}
