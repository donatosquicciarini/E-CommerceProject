package com.betacom.shop.categories;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import java.util.UUID;
import com.betacom.shop.dto.input.CategoriesReq;
import com.betacom.shop.dto.output.CategoriesDTO;
import com.betacom.shop.services.interfaces.ICategoriesServices;
import java.math.BigDecimal;
import com.betacom.shop.dto.input.ProductsReq;
import com.betacom.shop.enums.Brand;
import com.betacom.shop.exceptions.ShopException;
import com.betacom.shop.services.interfaces.IProductsServices;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@SpringBootTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class CategoriesServiceTest {

    @Autowired
    private ICategoriesServices categoriesS;

    private CategoriesReq categoria() {
        return CategoriesReq.builder()
                .name("JUnit categoria " + UUID.randomUUID())
                .build();
    }

    private CategoriesDTO creaCategoria() {
        return categoriesS.create(categoria());
    }

    @Autowired
    private IProductsServices productsS;

    @Test
    @Order(1)
    public void create() throws Exception {
        log.debug("create");
        CategoriesReq req = categoria();
        CategoriesDTO dto = categoriesS.create(req);
        assertNotNull(dto.getId());
        assertEquals(req.getName(), categoriesS.findById(dto.getId()).orElseThrow().getName());
    }

    @Test
    @Order(2)
    public void createNomeDuplicato() throws Exception {
        log.debug("createNomeDuplicato");
        CategoriesDTO dto = creaCategoria();
        CategoriesReq req = CategoriesReq.builder().name(dto.getName().toUpperCase(java.util.Locale.ROOT)).build();
        ShopException ex = assertThrows(ShopException.class, () -> categoriesS.create(req));
        assertEquals("cat-fnd", ex.getMessage());
    }

    @Test
    @Order(3)
    public void findAll() throws Exception {
        log.debug("findAll");
        CategoriesDTO dto = creaCategoria();
        assertTrue(categoriesS.findAll().stream().anyMatch(c -> dto.getId().equals(c.getId())));
    }

    @Test
    @Order(4)
    public void findByIdInesistente() throws Exception {
        log.debug("findByIdInesistente");
        assertTrue(categoriesS.findById(-1).isEmpty());
    }

    @Test
    @Order(5)
    public void update() throws Exception {
        log.debug("update");
        CategoriesDTO dto = creaCategoria();
        CategoriesReq req = categoria();
        req.setId(dto.getId());
        categoriesS.update(dto.getId(), req);
        assertEquals(req.getName(), categoriesS.findById(dto.getId()).orElseThrow().getName());
    }

    @Test
    @Order(6)
    public void updateNomeDuplicato() throws Exception {
        log.debug("updateNomeDuplicato");
        CategoriesDTO prima = creaCategoria();
        CategoriesDTO seconda = creaCategoria();
        CategoriesReq req = CategoriesReq.builder().id(seconda.getId()).name(prima.getName()).build();
        ShopException ex = assertThrows(ShopException.class, () -> categoriesS.update(seconda.getId(), req));
        assertEquals("cat-fnd", ex.getMessage());
    }

    @Test
    @Order(7)
    public void updateInesistente() throws Exception {
        log.debug("updateInesistente");
        CategoriesReq req = categoria();
        req.setId(-1);
        ShopException ex = assertThrows(ShopException.class, () -> categoriesS.update(-1, req));
        assertEquals("cat-ntfnd", ex.getMessage());
    }

    @Test
    @Order(8)
    public void deleteConProdotti() throws Exception {
        log.debug("deleteConProdotti");
        CategoriesDTO dto = creaCategoria();
        productsS.create(ProductsReq.builder().categoryId(dto.getId())
                .name("JUnit prodotto associato " + UUID.randomUUID()).brand(Brand.LEONE)
                .price(new BigDecimal("50.00")).active(true).build());
        ShopException ex = assertThrows(ShopException.class, () -> categoriesS.delete(dto.getId()));
        assertEquals("cat-has-prod", ex.getMessage());
        assertTrue(categoriesS.findById(dto.getId()).isPresent());
    }

    @Test
    @Order(9)
    public void delete() throws Exception {
        log.debug("delete");
        CategoriesDTO dto = creaCategoria();
        categoriesS.delete(dto.getId());
        assertTrue(categoriesS.findById(dto.getId()).isEmpty());
    }

    @Test
    @Order(10)
    public void deleteInesistente() throws Exception {
        log.debug("deleteInesistente");
        ShopException ex = assertThrows(ShopException.class, () -> categoriesS.delete(-1));
        assertEquals("cat-ntfnd", ex.getMessage());
    }
}
