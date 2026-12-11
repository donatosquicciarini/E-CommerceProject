package com.betacom.shop.products;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import com.betacom.shop.dto.input.CategoriesReq;
import com.betacom.shop.dto.input.ProductsReq;
import com.betacom.shop.dto.output.ProductsDTO;
import com.betacom.shop.enums.Brand;
import com.betacom.shop.services.interfaces.ICategoriesServices;
import com.betacom.shop.services.interfaces.IProductsServices;
import java.time.LocalDateTime;
import com.betacom.shop.enums.Color;
import com.betacom.shop.enums.Size;
import com.betacom.shop.enums.Roles;
import com.betacom.shop.exceptions.ShopException;
import com.betacom.shop.models.ProductsVariant;
import com.betacom.shop.models.Reviews;
import com.betacom.shop.dto.input.UsersReq;
import com.betacom.shop.repositories.IProductsRepository;
import com.betacom.shop.repositories.IProductsVariantRepository;
import com.betacom.shop.repositories.IReviewsRepository;
import com.betacom.shop.repositories.IUsersRepository;
import com.betacom.shop.services.interfaces.IUsersServices;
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
public class ProductsServiceTest {

    @Autowired
    private ICategoriesServices categoriesS;

    @Autowired
    private IProductsServices productsS;

    private Integer creaCategoria() {
        return categoriesS.create(CategoriesReq.builder()
                .name("JUnit categoria prodotti " + UUID.randomUUID())
                .build()).getId();
    }

    private ProductsReq prodotto(Integer categoryId) {
        return ProductsReq.builder()
                .categoryId(categoryId)
                .name("JUnit Guantoni " + UUID.randomUUID())
                .brand(Brand.VENUM)
                .description("Guantoni di prova")
                .price(new BigDecimal("89.99"))
                .imageUrl("images/test.jpg")
                .active(true)
                .build();
    }

    private ProductsDTO creaProdotto() {
        return productsS.create(prodotto(creaCategoria()));
    }

    @Autowired
    private IProductsRepository productsR;

    @Autowired
    private IProductsVariantRepository variantR;

    @Autowired
    private IReviewsRepository reviewsR;

    @Autowired
    private IUsersRepository usersR;

    @Autowired
    private IUsersServices usersS;

    @Test
    @Order(1)
    public void create() throws Exception {
        log.debug("create");
        ProductsReq req = prodotto(creaCategoria());
        ProductsDTO dto = productsS.create(req);
        assertNotNull(dto.getId());
        ProductsDTO saved = productsS.findById(dto.getId()).orElseThrow();
        assertEquals(req.getName(), saved.getName());
        assertEquals(req.getCategoryId(), saved.getCategoryId());
        assertEquals(Brand.VENUM, saved.getBrand());
        assertEquals(0, req.getPrice().compareTo(saved.getPrice()));
        assertTrue(saved.getActive());
    }

    @Test
    @Order(2)
    public void createCategoriaInesistente() throws Exception {
        log.debug("createCategoriaInesistente");
        ShopException ex = assertThrows(ShopException.class, () -> productsS.create(prodotto(-1)));
        assertEquals("cat-ntfnd", ex.getMessage());
    }

    @Test
    @Order(3)
    public void findAll() throws Exception {
        log.debug("findAll");
        ProductsDTO dto = creaProdotto();
        assertTrue(productsS.findAll().stream().anyMatch(p -> dto.getId().equals(p.getId())));
    }

    @Test
    @Order(4)
    public void findByIdInesistente() throws Exception {
        log.debug("findByIdInesistente");
        assertTrue(productsS.findById(-1).isEmpty());
    }

    @Test
    @Order(5)
    public void findByCategoryId() throws Exception {
        log.debug("findByCategoryId");
        ProductsDTO dto = creaProdotto();
        List<ProductsDTO> lP = productsS.findByCategoryId(dto.getCategoryId());
        assertTrue(lP.stream().anyMatch(p -> dto.getId().equals(p.getId())));
        assertTrue(lP.stream().allMatch(p -> dto.getCategoryId().equals(p.getCategoryId())));
    }

    @Test
    @Order(6)
    public void findByBrand() throws Exception {
        log.debug("findByBrand");
        ProductsDTO dto = creaProdotto();
        List<ProductsDTO> lP = productsS.findByBrand(Brand.VENUM);
        assertTrue(lP.stream().anyMatch(p -> dto.getId().equals(p.getId())));
        assertTrue(lP.stream().allMatch(p -> p.getBrand() == Brand.VENUM));
    }

    @Test
    @Order(7)
    public void findByName() throws Exception {
        log.debug("findByName");
        ProductsDTO dto = creaProdotto();
        List<ProductsDTO> lP = productsS.findByNameContainingIgnoreCase(dto.getName().toLowerCase(java.util.Locale.ROOT));
        assertTrue(lP.stream().anyMatch(p -> dto.getId().equals(p.getId())));
    }

    @Test
    @Order(8)
    public void findByActive() throws Exception {
        log.debug("findByActive");
        ProductsDTO dto = creaProdotto();
        List<ProductsDTO> lP = productsS.findByActive(true);
        assertTrue(lP.stream().anyMatch(p -> dto.getId().equals(p.getId())));
        assertTrue(lP.stream().allMatch(p -> Boolean.TRUE.equals(p.getActive())));
    }

    @Test
    @Order(9)
    public void update() throws Exception {
        log.debug("update");
        ProductsDTO prima = creaProdotto();
        ProductsReq req = prodotto(creaCategoria());
        req.setId(prima.getId());
        req.setBrand(Brand.LEONE);
        req.setPrice(new BigDecimal("99.99"));
        req.setActive(false);
        req.setDescription(null);
        req.setImageUrl(null);
        productsS.update(prima.getId(), req);
        ProductsDTO dopo = productsS.findById(prima.getId()).orElseThrow();
        assertEquals(req.getCategoryId(), dopo.getCategoryId());
        assertEquals(req.getName(), dopo.getName());
        assertEquals(Brand.LEONE, dopo.getBrand());
        assertEquals(0, req.getPrice().compareTo(dopo.getPrice()));
        assertEquals(false, dopo.getActive());
        assertEquals(prima.getDescription(), dopo.getDescription());
        assertEquals(prima.getImageUrl(), dopo.getImageUrl());
        assertTrue(productsS.findByActive(false).stream().anyMatch(p -> dopo.getId().equals(p.getId())));
    }

    @Test
    @Order(10)
    public void updateProdottoInesistente() throws Exception {
        log.debug("updateProdottoInesistente");
        ProductsReq req = prodotto(creaCategoria());
        req.setId(-1);
        ShopException ex = assertThrows(ShopException.class, () -> productsS.update(-1, req));
        assertEquals("prod-ntfnd", ex.getMessage());
    }

    @Test
    @Order(11)
    public void updateCategoriaInesistente() throws Exception {
        log.debug("updateCategoriaInesistente");
        ProductsDTO dto = creaProdotto();
        ProductsReq req = prodotto(-1);
        req.setId(dto.getId());
        ShopException ex = assertThrows(ShopException.class, () -> productsS.update(dto.getId(), req));
        assertEquals("cat-ntfnd", ex.getMessage());
    }

    @Test
    @Order(12)
    public void deleteConVarianti() throws Exception {
        log.debug("deleteConVarianti");
        ProductsDTO dto = creaProdotto();
        ProductsVariant v = new ProductsVariant();
        v.setProduct(productsR.findById(dto.getId()).orElseThrow());
        v.setSize(Size.M);
        v.setColor(Color.NERO);
        v.setStockQuantity(10);
        v.setActive(true);
        variantR.save(v);
        ShopException ex = assertThrows(ShopException.class, () -> productsS.delete(dto.getId()));
        assertEquals("prod-has-var", ex.getMessage());
        assertTrue(productsS.findById(dto.getId()).isPresent());
    }

    @Test
    @Order(13)
    public void deleteConRecensioni() throws Exception {
        log.debug("deleteConRecensioni");
        ProductsDTO dto = creaProdotto();
        String username = "junit_prod_" + UUID.randomUUID();
        usersS.create(UsersReq.builder().username(username).firstName("Mario")
                .lastName("Rossi").email(username + "@test.it").password("password123")
                .role(Roles.USER).build());

        Reviews review = new Reviews();
        review.setUser(usersR.findByUsername(username).orElseThrow());
        review.setProduct(productsR.findById(dto.getId()).orElseThrow());
        review.setRating(4);
        review.setComment("Recensione di prova");
        review.setReviewDate(LocalDateTime.now());
        reviewsR.save(review);
        ShopException ex = assertThrows(ShopException.class, () -> productsS.delete(dto.getId()));
        assertEquals("prod-has-rev", ex.getMessage());
        assertTrue(productsS.findById(dto.getId()).isPresent());
    }

    @Test
    @Order(14)
    public void delete() throws Exception {
        log.debug("delete");
        ProductsDTO dto = creaProdotto();
        productsS.delete(dto.getId());
        assertTrue(productsS.findById(dto.getId()).isEmpty());
    }

    @Test
    @Order(15)
    public void deleteInesistente() throws Exception {
        log.debug("deleteInesistente");
        ShopException ex = assertThrows(ShopException.class, () -> productsS.delete(-1));
        assertEquals("prod-ntfnd", ex.getMessage());
    }
}
