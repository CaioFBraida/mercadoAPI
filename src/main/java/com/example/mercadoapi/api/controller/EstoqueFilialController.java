package com.example.mercadoapi.api.controller;

import com.example.mercadoapi.api.dto.MovimentacaoDTO;
import com.example.mercadoapi.api.dto.TransferenciaDTO;
import com.example.mercadoapi.exception.RegraNegocioException;
import com.example.mercadoapi.service.EstoqueFilialService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/estoque")
@RequiredArgsConstructor
@CrossOrigin
public class EstoqueFilialController {

    private final EstoqueFilialService service;

    @GetMapping("/filial/{idFilial}")
    public ResponseEntity getByFilial(@PathVariable("idFilial") Long idFilial) {
        try {
            return ResponseEntity.ok(service.getEstoqueByFilial(idFilial));
        } catch (RegraNegocioException e) {
            return new ResponseEntity(e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("/produto/{idProduto}")
    public ResponseEntity getByProduto(@PathVariable("idProduto") Long idProduto) {
        try {
            return ResponseEntity.ok(service.getEstoqueByProduto(idProduto));
        } catch (RegraNegocioException e) {
            return new ResponseEntity(e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("/filial/{idFilial}/estoque-baixo")
    public ResponseEntity getEstoqueBaixo(@PathVariable("idFilial") Long idFilial) {
        try {
            return ResponseEntity.ok(service.getEstoqueBaixo(idFilial));
        } catch (RegraNegocioException e) {
            return new ResponseEntity(e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("/historico/filial/{idFilial}/produto/{idProduto}")
    public ResponseEntity getHistorico(@PathVariable("idFilial") Long idFilial,
                                       @PathVariable("idProduto") Long idProduto) {
        try {
            return ResponseEntity.ok(service.getHistorico(idFilial, idProduto));
        } catch (RegraNegocioException e) {
            return new ResponseEntity(e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }

    @PostMapping("/entrada")
    public ResponseEntity entrada(@RequestBody MovimentacaoDTO dto) {
        try {
            return new ResponseEntity(
                    service.registrarEntrada(dto.getIdFilial(), dto.getIdProduto(), dto.getQuantidade()),
                    HttpStatus.CREATED);
        } catch (RegraNegocioException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/saida")
    public ResponseEntity saida(@RequestBody MovimentacaoDTO dto) {
        try {
            return new ResponseEntity(
                    service.registrarSaida(dto.getIdFilial(), dto.getIdProduto(), dto.getQuantidade()),
                    HttpStatus.CREATED);
        } catch (RegraNegocioException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/ajuste")
    public ResponseEntity ajuste(@RequestBody MovimentacaoDTO dto) {
        try {
            return new ResponseEntity(
                    service.ajustarEstoque(dto.getIdFilial(), dto.getIdProduto(), dto.getQuantidade()),
                    HttpStatus.OK);
        } catch (RegraNegocioException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/transferencia")
    public ResponseEntity transferir(@RequestBody TransferenciaDTO dto) {
        try {
            return new ResponseEntity(
                    service.transferir(dto.getIdFilialOrigem(), dto.getIdFilialDestino(),
                            dto.getIdProduto(), dto.getQuantidade()),
                    HttpStatus.CREATED);
        } catch (RegraNegocioException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
