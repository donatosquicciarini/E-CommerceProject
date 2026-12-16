package com.betacom.shop.categories;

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
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
import java.util.UUID;
import com.betacom.shop.dto.input.CategoriesReq;
import com.betacom.shop.dto.output.CategoriesDTO;
import com.betacom.shop.services.interfaces.ICategoriesServices;
import java.util.List;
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
public class CategoriesControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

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

    @Test
    @Order(1)
    public void createRest() throws Exception {
        log.debug("createRest");
        CategoriesReq req = categoria();
        mockMvc.perform(post("/rest/categories/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.msg").value("Create successfull"));
        assertTrue(categoriesS.findAll().stream().anyMatch(c -> req.getName().equals(c.getName())));
    }

    @Test
    @Order(2)
    public void createSenzaNome() throws Exception {
        log.debug("createSenzaNome");
        mockMvc.perform(post("/rest/categories/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new CategoriesReq())))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.msg").value("cat-no-name"));
    }

    @Test
    @Order(3)
    public void createNomeDuplicato() throws Exception {
        log.debug("createNomeDuplicato");
        CategoriesDTO dto = creaCategoria();
        CategoriesReq req = CategoriesReq.builder().name(dto.getName()).build();
        mockMvc.perform(post("/rest/categories/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.msg").value("cat-fnd"));
    }

    @Test
    @Order(4)
    public void listRest() throws Exception {
        log.debug("listRest");
        CategoriesDTO dto = creaCategoria();
        MvcResult result = mockMvc.perform(get("/rest/categories/list"))
            .andExpect(status().isOk()).andReturn();
        List<CategoriesDTO> lC = objectMapper.readValue(result.getResponse().getContentAsString(),
                new TypeReference<List<CategoriesDTO>>() {});
        assertTrue(lC.stream().anyMatch(c -> dto.getId().equals(c.getId())));
    }

    @Test
    @Order(5)
    public void getByIdRest() throws Exception {
        log.debug("getByIdRest");
        CategoriesDTO dto = creaCategoria();
        mockMvc.perform(get("/rest/categories/getById").param("id", dto.getId().toString()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(dto.getId()))
            .andExpect(jsonPath("$.name").value(dto.getName()));
    }

    @Test
    @Order(6)
    public void getByIdInesistenteRest() throws Exception {
        log.debug("getByIdInesistenteRest");
        mockMvc.perform(get("/rest/categories/getById").param("id", "-1"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.msg").value("cat-ntfnd"));
    }

    @Test
    @Order(7)
    public void updateRest() throws Exception {
        log.debug("updateRest");
        CategoriesDTO dto = creaCategoria();
        CategoriesReq req = categoria();
        req.setId(dto.getId());
        mockMvc.perform(patch("/rest/categories/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.msg").value("Update successfull"));
        assertEquals(req.getName(), categoriesS.findById(dto.getId()).orElseThrow().getName());
    }

    @Test
    @Order(8)
    public void updateSenzaId() throws Exception {
        log.debug("updateSenzaId");
        mockMvc.perform(patch("/rest/categories/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(categoria())))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.msg").value("cat-no-id"));
    }

    @Test
    @Order(9)
    public void deleteRest() throws Exception {
        log.debug("deleteRest");
        CategoriesDTO dto = creaCategoria();
        mockMvc.perform(delete("/rest/categories/delete/{id}", dto.getId()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.msg").value("Delete successfull"));
        mockMvc.perform(get("/rest/categories/getById").param("id", dto.getId().toString()))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.msg").value("cat-ntfnd"));
    }
}
