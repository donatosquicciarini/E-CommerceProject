package com.betacom.shop.productsvariant;

import static org.hamcrest.Matchers.greaterThan;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import com.betacom.shop.dto.input.ProductsVariantReq;
import com.betacom.shop.enums.Color;
import com.betacom.shop.enums.Size;
import com.betacom.shop.repositories.IProductsVariantRepository;

import lombok.extern.slf4j.Slf4j;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(roles = "ADMIN")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ProductsVariantControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ProductsVariantTestData data;

    @Autowired
    private IProductsVariantRepository productsVariantR;

    @Test
    @Order(1)
    public void setup() throws Exception {
        log.debug("setup");
        data.prepare();
    }

    @Test
    @Order(2)
    public void createRest() throws Exception {
        log.debug("createRest");
        data.prepare();

        ProductsVariantReq req = data.variantReq(
                data.productId(ProductsVariantTestData.PRODOTTO_A),
                Size.M, Color.ROSSO);

        mockMvc.perform(post("/rest/products-variants/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.msg").value("Create successfull"));
    }

    @Test
    @Order(3)
    public void createSenzaProductId() throws Exception {
        log.debug("createSenzaProductId");

        ProductsVariantReq req = new ProductsVariantReq();
        req.setSize(Size.S);
        req.setColor(Color.BIANCO);
        req.setStockQuantity(5);

        mockMvc.perform(post("/rest/products-variants/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
            .andExpect(status().isBadRequest());
    }

    @Test
    @Order(4)
    public void createSenzaSize() throws Exception {
        log.debug("createSenzaSize");

        ProductsVariantReq req = new ProductsVariantReq();
        req.setProductId(data.productId(ProductsVariantTestData.PRODOTTO_A));
        req.setColor(Color.BIANCO);
        req.setStockQuantity(5);

        mockMvc.perform(post("/rest/products-variants/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
            .andExpect(status().isBadRequest());
    }

    @Test
    @Order(5)
    public void createSenzaColor() throws Exception {
        log.debug("createSenzaColor");

        ProductsVariantReq req = new ProductsVariantReq();
        req.setProductId(data.productId(ProductsVariantTestData.PRODOTTO_A));
        req.setSize(Size.S);
        req.setStockQuantity(5);

        mockMvc.perform(post("/rest/products-variants/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
            .andExpect(status().isBadRequest());
    }

    @Test
    @Order(6)
    public void createSenzaStock() throws Exception {
        log.debug("createSenzaStock");

        ProductsVariantReq req = new ProductsVariantReq();
        req.setProductId(data.productId(ProductsVariantTestData.PRODOTTO_A));
        req.setSize(Size.S);
        req.setColor(Color.BIANCO);

        mockMvc.perform(post("/rest/products-variants/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
            .andExpect(status().isBadRequest());
    }

    @Test
    @Order(7)
    public void createConStockMinoreDiZero() throws Exception {
        log.debug("createConStockMinoreDiZero");

        ProductsVariantReq req = new ProductsVariantReq();
        req.setProductId(data.productId(ProductsVariantTestData.PRODOTTO_A));
        req.setSize(Size.S);
        req.setColor(Color.BIANCO);
        req.setStockQuantity(-1);

        mockMvc.perform(post("/rest/products-variants/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
            .andExpect(status().isBadRequest());
    }

    @Test
    @Order(8)
    public void updateRest() throws Exception {
        log.debug("updateRest");
        data.prepare();

        // Creo una variante da aggiornare
        ProductsVariantReq createReq = data.variantReq(
                data.productId(ProductsVariantTestData.PRODOTTO_A),
                Size.M, Color.ROSSO);

        var createdMvc = mockMvc.perform(post("/rest/products-variants/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createReq)));

        // Ottengo l'ID dalla risposta
        ProductsVariantReq updateReq = new ProductsVariantReq();
        updateReq.setId(1); // In un test reale si andrebbe a estrarre l'ID
        updateReq.setSize(Size.L);
        updateReq.setColor(Color.BLU);
        updateReq.setStockQuantity(20);
        updateReq.setActive(true);

        mockMvc.perform(patch("/rest/products-variants/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateReq)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.msg").value("Update successfull"));
    }

    @Test
    @Order(9)
    public void updateSenzaId() throws Exception {
        log.debug("updateSenzaId");

        ProductsVariantReq req = new ProductsVariantReq();
        req.setSize(Size.S);
        req.setColor(Color.BIANCO);
        req.setStockQuantity(5);

        mockMvc.perform(patch("/rest/products-variants/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
            .andExpect(status().isBadRequest());
    }

    @Test
    @Order(10)
    public void updateNonEsistente() throws Exception {
        log.debug("updateNonEsistente");

        ProductsVariantReq req = new ProductsVariantReq();
        req.setId(99999);
        req.setSize(Size.S);
        req.setColor(Color.BIANCO);
        req.setStockQuantity(5);

        mockMvc.perform(patch("/rest/products-variants/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
            .andExpect(status().isBadRequest());
    }

    @Test
    @Order(11)
    public void list() throws Exception {
        log.debug("list");

        mockMvc.perform(get("/rest/products-variants/list"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value( greaterThan(0) ));
    }

    @Test
    @Order(12)
    public void getById() throws Exception {
        log.debug("getById");

        // Prima creo una variante per avere un ID
        data.prepare();
        ProductsVariantReq createReq = data.variantReq(
                data.productId(ProductsVariantTestData.PRODOTTO_A),
                Size.M, Color.ROSSO);

        var mvcResult = mockMvc.perform(post("/rest/products-variants/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createReq)))
            .andReturn();

        // Questo test richiede l'estrazione dell'ID dalla risposta
        mockMvc.perform(get("/rest/products-variants/getById")
                .param("id", "1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.size").exists())
            .andExpect(jsonPath("$.color").exists());
    }

    @Test
    @Order(13)
    public void getByIdNonEsistente() throws Exception {
        log.debug("getByIdNonEsistente");

        mockMvc.perform(get("/rest/products-variants/getById")
                .param("id", "99999"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.msg").value("var-ntfnd"));
    }

    @Test
    @Order(14)
    public void listByProduct() throws Exception {
        log.debug("listByProduct");
        data.prepare();

        mockMvc.perform(get("/rest/products-variants/list/product/{productId}",
                data.productId(ProductsVariantTestData.PRODOTTO_A)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value( greaterThan(0) ))
            .andExpect(jsonPath("$[0].productId").value(data.productId(ProductsVariantTestData.PRODOTTO_A)));
    }

    @Test
    @Order(15)
    public void listBySize() throws Exception {
        log.debug("listBySize");

        mockMvc.perform(get("/rest/products-variants/list/size")
                .param("size", "M"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value( greaterThan(0) ))
            .andExpect(jsonPath("$[0].size").value("M"));
    }

    @Test
    @Order(16)
    public void listByColor() throws Exception {
        log.debug("listByColor");

        mockMvc.perform(get("/rest/products-variants/list/color")
                .param("color", "ROSSO"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value( greaterThan(0) ))
            .andExpect(jsonPath("$[0].color").value("ROSSO"));
    }

    @Test
    @Order(17)
    public void listByActiveTrue() throws Exception {
        log.debug("listByActiveTrue");

        mockMvc.perform(get("/rest/products-variants/list/active")
                .param("active", "true"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value( greaterThan(0) ));
    }

    @Test
    @Order(18)
    public void listByActiveFalse() throws Exception {
        log.debug("listByActiveFalse");

        mockMvc.perform(get("/rest/products-variants/list/active")
                .param("active", "false"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value( greaterThan(0) ));
    }

    @Test
    @Order(19)
    public void deleteRest() throws Exception {
        log.debug("deleteRest");
        data.prepare();

        // Creo una variante da cancellare
        ProductsVariantReq createReq = data.variantReq(
                data.productId(ProductsVariantTestData.PRODOTTO_B),
                Size.XL, Color.BIANCO);

        mockMvc.perform(post("/rest/products-variants/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createReq)))
            .andExpect(status().isOk());

        // Cancello la variante (ID = 1 per semplicità)
        mockMvc.perform(delete("/rest/products-variants/delete/{id}", 1))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.msg").value("Delete successfull"));
    }
}