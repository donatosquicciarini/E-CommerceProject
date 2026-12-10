package com.betacom.shop.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.betacom.shop.dto.input.CategoriesReq;
import com.betacom.shop.dto.input.ValidationGroup;
import com.betacom.shop.dto.output.ResponseDTO;
import com.betacom.shop.exceptions.ShopException;
import com.betacom.shop.services.interfaces.ICategoriesServices;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/rest/categories")
public class CategoriesController {

    private final ICategoriesServices categoriesS;

    @PostMapping("/create")
    public ResponseEntity<ResponseDTO> create(
            @Validated(ValidationGroup.Create.class)
            @RequestBody CategoriesReq req) throws Exception {

        log.debug("create {}", req.getName());

        categoriesS.create(req);

        return ResponseEntity.ok(ResponseDTO.builder()
                .msg("Create successfull")
                .build());
    }

    @PatchMapping("/update")
    public ResponseEntity<ResponseDTO> update(
            @Validated(ValidationGroup.Update.class)
            @RequestBody CategoriesReq req) throws Exception {

        log.debug("update {}", req.getId());

        categoriesS.update(req.getId(), req);

        return ResponseEntity.ok(ResponseDTO.builder()
                .msg("Update successfull")
                .build());
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<ResponseDTO> delete(
            @PathVariable Integer id) throws Exception {

        log.debug("delete {}", id);

        categoriesS.delete(id);

        return ResponseEntity.ok(ResponseDTO.builder()
                .msg("Delete successfull")
                .build());
    }

    @GetMapping("/list")
    public ResponseEntity<Object> list() throws Exception {

        log.debug("list");

        return ResponseEntity.ok(categoriesS.findAll());
    }

    @GetMapping("/getById")
    public ResponseEntity<Object> getById(
            @RequestParam Integer id) throws Exception {

        log.debug("getById {}", id);

        return ResponseEntity.ok(categoriesS.findById(id)
                .orElseThrow(() ->
                        new ShopException("Categoria non trovata")));
    }
}