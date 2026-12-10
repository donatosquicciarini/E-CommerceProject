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

import com.betacom.shop.dto.input.ProductsVariantReq;
import com.betacom.shop.dto.input.ValidationGroup;
import com.betacom.shop.dto.output.ResponseDTO;
import com.betacom.shop.enums.Color;
import com.betacom.shop.enums.Size;
import com.betacom.shop.exceptions.ShopException;
import com.betacom.shop.services.interfaces.IProductsVariantServices;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/rest/products-variants")
public class ProductsVariantController {

    private final IProductsVariantServices productsVariantS;

    @PostMapping("/create")
    public ResponseEntity<ResponseDTO> create(
            @Validated(ValidationGroup.Create.class)
            @RequestBody ProductsVariantReq req) throws Exception {
        log.debug("create {}", req);
        productsVariantS.create(req);
        return ResponseEntity.ok(ResponseDTO.builder().msg("Create successfull").build());
    }

    @PatchMapping("/update")
    public ResponseEntity<ResponseDTO> update(
            @Validated(ValidationGroup.Update.class)
            @RequestBody ProductsVariantReq req) throws Exception {
        log.debug("update {}", req.getId());
        productsVariantS.update(req);
        return ResponseEntity.ok(ResponseDTO.builder().msg("Update successfull").build());
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<ResponseDTO> delete(@PathVariable Integer id) throws Exception {
        log.debug("delete {}", id);
        productsVariantS.delete(id);
        return ResponseEntity.ok(ResponseDTO.builder().msg("Delete successfull").build());
    }

    @GetMapping("/list")
    public ResponseEntity<Object> list() throws Exception {
        log.debug("list");
        return ResponseEntity.ok(productsVariantS.findAll());
    }

    @GetMapping("/getById")
    public ResponseEntity<Object> getById(@RequestParam Integer id) throws Exception {
        log.debug("getById {}", id);
        return ResponseEntity.ok(productsVariantS.findById(id)
                .orElseThrow(() -> new ShopException("var-ntfnd")));
    }

    @GetMapping("/list/product/{productId}")
    public ResponseEntity<Object> listByProduct(@PathVariable Integer productId) throws Exception {
        log.debug("listByProduct {}", productId);
        return ResponseEntity.ok(productsVariantS.findByProductId(productId));
    }

    @GetMapping("/list/size")
    public ResponseEntity<Object> listBySize(@RequestParam Size size) throws Exception {
        log.debug("listBySize {}", size);
        return ResponseEntity.ok(productsVariantS.findBySize(size));
    }

    @GetMapping("/list/color")
    public ResponseEntity<Object> listByColor(@RequestParam Color color) throws Exception {
        log.debug("listByColor {}", color);
        return ResponseEntity.ok(productsVariantS.findByColor(color));
    }

    @GetMapping("/list/active")
    public ResponseEntity<Object> listByActive(@RequestParam Boolean active) throws Exception {
        log.debug("listByActive {}", active);
        return ResponseEntity.ok(productsVariantS.findByActive(active));
    }
}