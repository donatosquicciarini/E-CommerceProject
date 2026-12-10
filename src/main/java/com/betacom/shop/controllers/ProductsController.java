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

import com.betacom.shop.dto.input.ProductsReq;
import com.betacom.shop.dto.input.ValidationGroup;
import com.betacom.shop.dto.output.ResponseDTO;
import com.betacom.shop.enums.Brand;
import com.betacom.shop.exceptions.ShopException;
import com.betacom.shop.services.interfaces.IProductsServices;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/rest/products")
public class ProductsController {

    private final IProductsServices productsS;

    @PostMapping("/create")
    public ResponseEntity<ResponseDTO> create(
            @Validated(ValidationGroup.Create.class)
            @RequestBody ProductsReq req) throws Exception {

        log.debug("create {}", req.getName());

        productsS.create(req);

        return ResponseEntity.ok(ResponseDTO.builder()
                .msg("Create successfull")
                .build());
    }

    @PatchMapping("/update")
    public ResponseEntity<ResponseDTO> update(
            @Validated(ValidationGroup.Update.class)
            @RequestBody ProductsReq req) throws Exception {

        log.debug("update {}", req.getId());

        productsS.update(req.getId(), req);

        return ResponseEntity.ok(ResponseDTO.builder()
                .msg("Update successfull")
                .build());
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<ResponseDTO> delete(
            @PathVariable Integer id) throws Exception {

        log.debug("delete {}", id);

        productsS.delete(id);

        return ResponseEntity.ok(ResponseDTO.builder()
                .msg("Delete successfull")
                .build());
    }

    @GetMapping("/list")
    public ResponseEntity<Object> list() throws Exception {

        log.debug("list");

        return ResponseEntity.ok(productsS.findAll());
    }

    @GetMapping("/getById")
    public ResponseEntity<Object> getById(
            @RequestParam Integer id) throws Exception {

        log.debug("getById {}", id);

        return ResponseEntity.ok(productsS.findById(id)
                .orElseThrow(() ->
                        new ShopException("prod-ntfnd")));
    }

    @GetMapping("/list/category/{categoryId}")
    public ResponseEntity<Object> listByCategory(
            @PathVariable Integer categoryId) throws Exception {

        log.debug("listByCategory {}", categoryId);

        return ResponseEntity.ok(
                productsS.findByCategoryId(categoryId));
    }

    @GetMapping("/list/brand/{brand}")
    public ResponseEntity<Object> listByBrand(
            @PathVariable Brand brand) throws Exception {

        log.debug("listByBrand {}", brand);

        return ResponseEntity.ok(
                productsS.findByBrand(brand));
    }

    @GetMapping("/list/name")
    public ResponseEntity<Object> listByName(
            @RequestParam String name) throws Exception {

        log.debug("listByName {}", name);

        return ResponseEntity.ok(
                productsS.findByNameContainingIgnoreCase(name));
    }

    @GetMapping("/list/active/{active}")
    public ResponseEntity<Object> listByActive(
            @PathVariable Boolean active) throws Exception {

        log.debug("listByActive {}", active);

        return ResponseEntity.ok(
                productsS.findByActive(active));
    }
}