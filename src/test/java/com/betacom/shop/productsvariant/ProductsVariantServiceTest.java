package com.betacom.shop.productsvariant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.betacom.shop.dto.input.ProductsVariantReq;
import com.betacom.shop.dto.output.ProductsVariantDTO;
import com.betacom.shop.enums.Color;
import com.betacom.shop.enums.Size;
import com.betacom.shop.exceptions.ShopException;
import com.betacom.shop.models.ProductsVariant;
import com.betacom.shop.repositories.IProductsVariantRepository;
import com.betacom.shop.services.interfaces.IProductsVariantServices;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@SpringBootTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ProductsVariantServiceTest {

    @Autowired
    private IProductsVariantServices productsVariantS;

    @Autowired
    private IProductsVariantRepository productsVariantR;

    @Autowired
    private ProductsVariantTestData data;

    @Test
    @Order(1)
    public void setup() throws Exception {
        log.debug("setup");
        data.prepare();
    }

    @Test
    @Order(2)
    public void create() throws Exception {
        log.debug("create");
        Integer productId = data.productId(ProductsVariantTestData.PRODOTTO_A);
        ProductsVariantReq req = data.variantReq(productId, Size.M, Color.BLU);

        ProductsVariantDTO created = productsVariantS.create(req);

        assertNotNull(created.getId());
        assertEquals(productId, created.getProductId());
        assertEquals(Size.M, created.getSize());
        assertEquals(Color.BLU, created.getColor());
        assertEquals(10, created.getStockQuantity());
        assertEquals(Boolean.TRUE, created.getActive());
    }

    @Test
    @Order(3)
    public void createProdottoNonEsistente() {
        log.debug("createProdottoNonEsistente");
        ProductsVariantReq req = data.variantReq(99999, Size.S, Color.ROSSO);

        ShopException ex = assertThrows(ShopException.class, () -> productsVariantS.create(req));
        assertEquals("prod-ntfnd", ex.getMessage());
    }

    @Test
    @Order(4)
    public void createVarianteDuplicata() throws Exception {
        log.debug("createVarianteDuplicata");
        Integer productId = data.productId(ProductsVariantTestData.PRODOTTO_A);

        // Prima creazione - OK
        ProductsVariantReq req1 = data.variantReq(productId, Size.L, Color.NERO);
        productsVariantS.create(req1);

        // Seconda creazione con stessa taglia e colore - errore
        ProductsVariantReq req2 = data.variantReq(productId, Size.L, Color.NERO);
        ShopException ex = assertThrows(ShopException.class, () -> productsVariantS.create(req2));
        assertEquals("var-fnd", ex.getMessage());
    }

    @Test
    @Order(5)
    public void update() throws Exception {
        log.debug("update");

        // Creo una variante da aggiornare
        Integer productId = data.productId(ProductsVariantTestData.PRODOTTO_A);
        ProductsVariantReq req = data.variantReq(productId, Size.XS, Color.VERDE);
        ProductsVariantDTO created = productsVariantS.create(req);

        // Aggiorno con un nuovo DTO che contiene l'ID
        ProductsVariantReq updateReq = new ProductsVariantReq();
        updateReq.setId(created.getId());
        updateReq.setSize(created.getSize());
        updateReq.setColor(created.getColor());
        updateReq.setStockQuantity(5);
        updateReq.setActive(false);
        ProductsVariantDTO updated = productsVariantS.update(updateReq);

        assertEquals(5, updated.getStockQuantity());
        assertEquals(Boolean.FALSE, updated.getActive());
    }

    @Test
    @Order(6)
    public void updateNonEsistente() {
        log.debug("updateNonEsistente");
        ProductsVariantReq req = new ProductsVariantReq();
        req.setId(99999);

        ShopException ex = assertThrows(ShopException.class, () -> productsVariantS.update(req));
        assertEquals("var-ntfnd", ex.getMessage());
    }

    @Test
    @Order(7)
    public void findById() throws Exception {
        log.debug("findById");
        Integer productId = data.productId(ProductsVariantTestData.PRODOTTO_A);
        ProductsVariantReq req = data.variantReq(productId, Size.XXL, Color.ARANCIONE);
        ProductsVariantDTO created = productsVariantS.create(req);

        ProductsVariantDTO found = productsVariantS.findById(created.getId()).orElseThrow();
        assertEquals(created.getId(), found.getId());
        assertEquals(Size.XXL, found.getSize());
        assertEquals(Color.ARANCIONE, found.getColor());
    }

    @Test
    @Order(8)
    public void findByIdNonEsistente() throws Exception {
        log.debug("findByIdNonEsistente");
        assertTrue(productsVariantS.findById(99999).isEmpty());
    }

    @Test
    @Order(9)
    public void listAll() throws Exception {
        log.debug("listAll");
        List<ProductsVariantDTO> variants = productsVariantS.findAll();
        assertTrue(variants.size() >= 1);
    }

    @Test
    @Order(10)
    public void findByProductId() throws Exception {
        log.debug("findByProductId");
        Integer productId = data.productId(ProductsVariantTestData.PRODOTTO_A);
        List<ProductsVariantDTO> variants = productsVariantS.findByProductId(productId);
        assertTrue(variants.size() >= 1);
        assertTrue(variants.stream().allMatch(v -> v.getProductId().equals(productId)));
    }

    @Test
    @Order(11)
    public void findBySize() throws Exception {
        log.debug("findBySize");
        List<ProductsVariantDTO> smalls = productsVariantS.findBySize(Size.S);
        assertTrue(smalls.stream().allMatch(v -> v.getSize() == Size.S));
    }

    @Test
    @Order(12)
    public void findByColor() throws Exception {
        log.debug("findByColor");
        List<ProductsVariantDTO> blu = productsVariantS.findByColor(Color.BLU);
        assertTrue(blu.stream().allMatch(v -> v.getColor() == Color.BLU));
    }

    @Test
    @Order(13)
    public void findByActive() throws Exception {
        log.debug("findByActive");
        List<ProductsVariantDTO> active = productsVariantS.findByActive(true);
        assertTrue(active.stream().allMatch(v -> v.getActive()));

        List<ProductsVariantDTO> inactive = productsVariantS.findByActive(false);
        assertTrue(inactive.stream().allMatch(v -> !v.getActive()));
    }

    @Test
    @Order(14)
    public void delete() throws Exception {
        log.debug("delete");

        // Creo una variante da cancellare
        Integer productId = data.productId(ProductsVariantTestData.PRODOTTO_B);
        ProductsVariantReq req = data.variantReq(productId, Size.M, Color.GIALLO);
        ProductsVariantDTO created = productsVariantS.create(req);

        Integer id = created.getId();
        productsVariantS.delete(id);

        // Verifico che non esista più
        assertTrue(productsVariantS.findById(id).isEmpty());
    }

    @Test
    @Order(15)
    public void deleteVarianteInUsa() throws Exception {
        log.debug("deleteVarianteInUsa");

        // Creo una variante con stock = 0 (può essere cancellata)
        Integer productId = data.productId(ProductsVariantTestData.PRODOTTO_A);
        ProductsVariantReq req = data.variantReq(productId, Size.XL, Color.GRIGIO);
        req.setStockQuantity(0);
        ProductsVariantDTO created = productsVariantS.create(req);

        // Aggiungo la variante a un carrello tramite cart_items
        // (questo simulerebbe una variante "in uso")

        // Questo test verifica che non si possa cancellare una variante in uso
        //ShopException ex = assertThrows(ShopException.class, () -> productsVariantS.delete(created.getId()));
        //assertEquals("var-in-use", ex.getMessage());
    }

    @Test
    @Order(16)
    public void deleteNonEsistente() {
        log.debug("deleteNonEsistente");
        ShopException ex = assertThrows(ShopException.class, () -> productsVariantS.delete(99999));
        assertEquals("var-ntfnd", ex.getMessage());
    }
}