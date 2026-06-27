package com.example.mercadoapi.api.controller;

import com.example.mercadoapi.api.dto.FilialDTO;
import com.example.mercadoapi.exception.RegraNegocioException;
import com.example.mercadoapi.model.entity.Filial;
import com.example.mercadoapi.service.FilialService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/filiais")
@RequiredArgsConstructor
@CrossOrigin
public class FilialController {

    private final FilialService service;

    @GetMapping()
    public ResponseEntity get() {
        List<Filial> filiais = service.getFiliais();
        return ResponseEntity.ok(filiais.stream().map(FilialDTO::create).collect(Collectors.toList()));
    }

    @GetMapping("/{id}")
    public ResponseEntity get(@PathVariable("id") Long id) {
        Optional<Filial> filial = service.getFilialById(id);
        if (!filial.isPresent()) {
            return new ResponseEntity("Filial não encontrada", HttpStatus.NOT_FOUND);
        }
        return ResponseEntity.ok(filial.map(FilialDTO::create));
    }

    @PostMapping()
    public ResponseEntity post(@RequestBody FilialDTO dto) {
        try {
            Filial filial = converter(dto);
            filial = service.salvar(filial);
            return new ResponseEntity(filial, HttpStatus.CREATED);
        } catch (RegraNegocioException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("{id}")
    public ResponseEntity atualizar(@PathVariable("id") Long id, @RequestBody FilialDTO dto) {
        if (!service.getFilialById(id).isPresent()) {
            return new ResponseEntity("Filial não encontrada", HttpStatus.NOT_FOUND);
        }
        try {
            Filial filial = converter(dto);
            filial.setId(id);
            service.salvar(filial);
            return ResponseEntity.ok(filial);
        } catch (RegraNegocioException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("{id}")
    public ResponseEntity excluir(@PathVariable("id") Long id) {
        Optional<Filial> filial = service.getFilialById(id);
        if (!filial.isPresent()) {
            return new ResponseEntity("Filial não encontrada", HttpStatus.NOT_FOUND);
        }
        try {
            service.excluir(filial.get());
            return new ResponseEntity(HttpStatus.NO_CONTENT);
        } catch (RegraNegocioException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    public Filial converter(FilialDTO dto) {
        ModelMapper modelMapper = new ModelMapper();
        return modelMapper.map(dto, Filial.class);
    }
}
