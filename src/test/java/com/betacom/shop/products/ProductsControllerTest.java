package com.betacom.shop.products;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import com.betacom.shop.dto.input.CategoriesReq;
import com.betacom.shop.dto.input.ProductsReq;
import com.betacom.shop.dto.output.ProductsDTO;
import com.betacom.shop.enums.Brand;
import com.betacom.shop.services.interfaces.ICategoriesServices;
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
@AutoConfigureMockMvc
@WithMockUser(roles = "ADMIN")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ProductsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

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

    @Test
    @Order(1)
    public void createRest() throws Exception {
        log.debug("createRest");
        ProductsReq req = prodotto(creaCategoria());
        mockMvc.perform(post("/rest/products/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.msg").value("Create successfull"));
        assertTrue(productsS.findByNameContainingIgnoreCase(req.getName()).stream()
                .anyMatch(p -> req.getName().equals(p.getName())));
    }

    @Test
    @Order(2)
    public void createSenzaCategoria() throws Exception {
        log.debug("createSenzaCategoria");
        ProductsReq req = prodotto(creaCategoria());
        req.setCategoryId(null);
        mockMvc.perform(post("/rest/products/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.msg").value("prod-no-cat"));
    }

    @Test
    @Order(3)
    public void createCategoriaInesistente() throws Exception {
        log.debug("createCategoriaInesistente");
        ProductsReq req = prodotto(creaCategoria());
        req.setCategoryId(-1);
        mockMvc.perform(post("/rest/products/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.msg").value("cat-ntfnd"));
    }

    @Test
    @Order(4)
    public void createSenzaNome() throws Exception {
        log.debug("createSenzaNome");
        ProductsReq req = prodotto(creaCategoria());
        req.setName(null);
        mockMvc.perform(post("/rest/products/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.msg").value("prod-no-name"));
    }

    @Test
    @Order(5)
    public void createSenzaBrand() throws Exception {
        log.debug("createSenzaBrand");
        ProductsReq req = prodotto(creaCategoria());
        req.setBrand(null);
        mockMvc.perform(post("/rest/products/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.msg").value("prod-no-brand"));
    }

    @Test
    @Order(6)
    public void createSenzaPrezzo() throws Exception {
        log.debug("createSenzaPrezzo");
        ProductsReq req = prodotto(creaCategoria());
        req.setPrice(null);
        mockMvc.perform(post("/rest/products/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.msg").value("prod-no-price"));
    }

    @Test
    @Order(7)
    public void createPrezzoNegativo() throws Exception {
        log.debug("createPrezzoNegativo");
        ProductsReq req = prodotto(creaCategoria());
        req.setPrice(new BigDecimal("-1.00"));
        mockMvc.perform(post("/rest/products/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.msg").value("prod-price-invalid"));
    }

    @Test
    @Order(8)
    public void createDescrizioneTroppoLunga() throws Exception {
        log.debug("createDescrizioneTroppoLunga");
        ProductsReq req = prodotto(creaCategoria());
        req.setDescription("a".repeat(1001));
        mockMvc.perform(post("/rest/products/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.msg").value("prod-description-too-long"));
    }

    @Test
    @Order(9)
    public void createSenzaActive() throws Exception {
        log.debug("createSenzaActive");
        ProductsReq req = prodotto(creaCategoria());
        req.setActive(null);
        mockMvc.perform(post("/rest/products/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.msg").value("prod-no-active"));
    }

    @Test
    @Order(10)
    public void getByIdRest() throws Exception {
        log.debug("getByIdRest");
        ProductsDTO dto = creaProdotto();
        mockMvc.perform(get("/rest/products/getById").param("id", dto.getId().toString()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(dto.getId()))
            .andExpect(jsonPath("$.categoryId").value(dto.getCategoryId()))
            .andExpect(jsonPath("$.brand").value("VENUM"));
    }

    @Test
    @Order(11)
    public void getByIdInesistenteRest() throws Exception {
        log.debug("getByIdInesistenteRest");
        mockMvc.perform(get("/rest/products/getById").param("id", "-1"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.msg").value("prod-ntfnd"));
    }

    @Test
    @Order(12)
    public void listRest() throws Exception {
        log.debug("listRest");
        ProductsDTO dto = creaProdotto();
        MvcResult result = mockMvc.perform(get("/rest/products/list"))
            .andExpect(status().isOk()).andReturn();
        List<ProductsDTO> lP = objectMapper.readValue(result.getResponse().getContentAsString(),
                new TypeReference<List<ProductsDTO>>() {});
        assertTrue(lP.stream().anyMatch(p -> dto.getId().equals(p.getId())));
    }

    @Test
    @Order(13)
    public void listByCategoryRest() throws Exception {
        log.debug("listByCategoryRest");
        ProductsDTO dto = creaProdotto();
        MvcResult result = mockMvc.perform(get("/rest/products/list/category/{categoryId}", dto.getCategoryId()))
            .andExpect(status().isOk()).andReturn();
        List<ProductsDTO> lP = objectMapper.readValue(result.getResponse().getContentAsString(),
                new TypeReference<List<ProductsDTO>>() {});
        assertTrue(lP.stream().anyMatch(p -> dto.getId().equals(p.getId())));
        assertTrue(lP.stream().allMatch(p -> dto.getCategoryId().equals(p.getCategoryId())));
    }

    @Test
    @Order(14)
    public void listByBrandRest() throws Exception {
        log.debug("listByBrandRest");
        ProductsDTO dto = creaProdotto();
        MvcResult result = mockMvc.perform(get("/rest/products/list/brand/{brand}", "VENUM"))
            .andExpect(status().isOk()).andReturn();
        List<ProductsDTO> lP = objectMapper.readValue(result.getResponse().getContentAsString(),
                new TypeReference<List<ProductsDTO>>() {});
        assertTrue(lP.stream().anyMatch(p -> dto.getId().equals(p.getId())));
        assertTrue(lP.stream().allMatch(p -> p.getBrand() == Brand.VENUM));
    }

    @Test
    @Order(15)
    public void listByNameRest() throws Exception {
        log.debug("listByNameRest");
        ProductsDTO dto = creaProdotto();
        MvcResult result = mockMvc.perform(get("/rest/products/list/name").param("name", dto.getName().toLowerCase(java.util.Locale.ROOT)))
            .andExpect(status().isOk()).andReturn();
        List<ProductsDTO> lP = objectMapper.readValue(result.getResponse().getContentAsString(),
                new TypeReference<List<ProductsDTO>>() {});
        assertTrue(lP.stream().anyMatch(p -> dto.getId().equals(p.getId())));
    }

    @Test
    @Order(16)
    public void listByActiveRest() throws Exception {
        log.debug("listByActiveRest");
        ProductsDTO dto = creaProdotto();
        MvcResult result = mockMvc.perform(get("/rest/products/list/active/{active}", true))
            .andExpect(status().isOk()).andReturn();
        List<ProductsDTO> lP = objectMapper.readValue(result.getResponse().getContentAsString(),
                new TypeReference<List<ProductsDTO>>() {});
        assertTrue(lP.stream().anyMatch(p -> dto.getId().equals(p.getId())));
        assertTrue(lP.stream().allMatch(p -> Boolean.TRUE.equals(p.getActive())));
    }

    @Test
    @Order(17)
    public void updateRest() throws Exception {
        log.debug("updateRest");
        ProductsDTO dto = creaProdotto();
        ProductsReq req = prodotto(dto.getCategoryId());
        req.setId(dto.getId());
        req.setPrice(new BigDecimal("99.99"));
        req.setActive(false);
        mockMvc.perform(patch("/rest/products/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.msg").value("Update successfull"));
        ProductsDTO saved = productsS.findById(dto.getId()).orElseThrow();
        assertEquals(0, req.getPrice().compareTo(saved.getPrice()));
        assertEquals(false, saved.getActive());
    }

    @Test
    @Order(18)
    public void updateSenzaId() throws Exception {
        log.debug("updateSenzaId");
        ProductsReq req = prodotto(creaCategoria());
        mockMvc.perform(patch("/rest/products/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.msg").value("prod-no-id"));
    }

    @Test
    @Order(19)
    public void deleteRest() throws Exception {
        log.debug("deleteRest");
        ProductsDTO dto = creaProdotto();
        mockMvc.perform(delete("/rest/products/delete/{id}", dto.getId()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.msg").value("Delete successfull"));
        mockMvc.perform(get("/rest/products/getById").param("id", dto.getId().toString()))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.msg").value("prod-ntfnd"));
    }

    @Test
    @Order(20)
    @WithMockUser(roles = "USER")
    public void createDaUserVietato() throws Exception {
        log.debug("createDaUserVietato");
        ProductsReq req = prodotto(creaCategoria());
        mockMvc.perform(post("/rest/products/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
            .andExpect(status().isForbidden());
    }

    @Test
    @Order(21)
    @WithAnonymousUser
    public void catalogoPubblicoSenzaLogin() throws Exception {
        log.debug("catalogoPubblicoSenzaLogin");
        mockMvc.perform(get("/rest/products/list"))
            .andExpect(status().isOk());
    }
}
