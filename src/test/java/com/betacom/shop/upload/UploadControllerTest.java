package com.betacom.shop.upload;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import com.betacom.shop.dto.input.CategoriesReq;
import com.betacom.shop.dto.input.ProductsReq;
import com.betacom.shop.enums.Brand;
import com.betacom.shop.services.interfaces.ICategoriesServices;
import com.betacom.shop.services.interfaces.IProductsServices;

import lombok.extern.slf4j.Slf4j;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(roles = "ADMIN")
public class UploadControllerTest {

	private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n', 1, 2, 3, 4};
	private static final String UUID_REGEX = "[0-9a-f-]{36}";

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private ICategoriesServices categoriesS;

	@Autowired
	private IProductsServices productsS;

	@Value("${app.upload.dir}")
	private String uploadDir;

	// ---------- helper ----------

	private ProductsReq richiesta() {
		Integer categoria = categoriesS.create(CategoriesReq.builder()
				.name("JUnit categoria upload " + UUID.randomUUID())
				.build()).getId();
		return ProductsReq.builder()
				.categoryId(categoria)
				.name("JUnit upload " + UUID.randomUUID())
				.brand(Brand.VENUM)
				.price(new BigDecimal("10.00"))
				.active(true)
				.build();
	}

	private Integer creaProdotto() {
		return productsS.create(richiesta()).getId();
	}

	private MockMultipartFile file(String nome, String tipo, byte[] dati) {
		return new MockMultipartFile("file", nome, tipo, dati);
	}

	private String carica(Integer id, String nome, byte[] dati) throws Exception {
		String json = mockMvc.perform(multipart("/rest/utilities/admin/upload")
				.file(file(nome, "image/png", dati)).param("id", id.toString()))
			.andExpect(status().isOk())
			.andReturn().getResponse().getContentAsString();
		return objectMapper.readTree(json).get("msg").asString();
	}

	private void rifiuta(Integer id, MockMultipartFile file, String errore) throws Exception {
		long prima = numeroFile();
		mockMvc.perform(multipart("/rest/utilities/admin/upload").file(file).param("id", id.toString()))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.msg").value(errore));
		assertEquals(prima, numeroFile());
	}

	private Path suDisco(String nome) {
		return Paths.get(uploadDir).resolve(nome);
	}

	private long numeroFile() throws Exception {
		try (Stream<Path> files = Files.list(Paths.get(uploadDir))) {
			return files.count();
		}
	}

	// nel DTO c'è l'indirizzo completo (come VeicoloMapper del prof): nel db resta solo il nome
	private String immagine(Integer id) {
		String url = productsS.findById(id).orElseThrow().getImageUrl();
		assertTrue(url.endsWith("/images/" + url.substring(url.lastIndexOf('/') + 1)));
		return url.substring(url.lastIndexOf('/') + 1);
	}

	// ---------- caricamento ----------

	@Test
	public void caricaELegge() throws Exception {
		log.debug("caricaELegge");
		Integer id = creaProdotto();
		String nome = carica(id, "foto.png", PNG);
		assertTrue(nome.matches("foto-" + UUID_REGEX + "\\.png"));
		assertEquals(nome, immagine(id));
		// l'immagine è pubblica, ma un token non valido viene rifiutato anche qui
		mockMvc.perform(get("/images/" + nome).header(HttpHeaders.AUTHORIZATION, "Bearer token-falso"))
			.andExpect(status().isUnauthorized());
		mockMvc.perform(get("/images/" + nome))
			.andExpect(status().isOk())
			.andExpect(content().contentType("image/png"))
			.andExpect(content().bytes(PNG));
	}

	@Test
	public void nomeRipulito() throws Exception {
		log.debug("nomeRipulito");
		Integer id = creaProdotto();
		long prima = numeroFile();

		String percorso = carica(id, "../../fuori.png", PNG);
		assertTrue(percorso.matches("fuori-" + UUID_REGEX + "\\.png"));
		assertTrue(Files.exists(suDisco(percorso)));
		assertFalse(Files.exists(Paths.get(uploadDir).resolve("../../fuori.png")));

		String windows = carica(id, "C:\\foto\\guanti.png", PNG);
		assertTrue(windows.matches("guanti-" + UUID_REGEX + "\\.png"));

		String spazi = carica(id, "guanti da boxe (1).png", PNG);
		assertTrue(spazi.matches("guanti_da_boxe_1_-" + UUID_REGEX + "\\.png"));

		String senzaEstensione = carica(id, "foto", PNG);
		assertTrue(senzaEstensione.matches("foto-" + UUID_REGEX));

		// tutti e quattro i file sono dentro la cartella di upload
		assertEquals(prima + 4, numeroFile());
	}

	@Test
	public void fileNonValidi() throws Exception {
		log.debug("fileNonValidi");
		Integer id = creaProdotto();
		rifiuta(id, file("a.txt", "text/plain", "ciao".getBytes(StandardCharsets.UTF_8)), "img-invalid");
		rifiuta(id, file("a.png", null, PNG), "img-invalid");
		rifiuta(id, file("vuota.png", "image/png", new byte[0]), "img-empty");
		rifiuta(-1, file("foto.png", "image/png", PNG), "prod-ntfnd");
	}

	@Test
	public void sostituzioneTieneIlVecchioFile() throws Exception {
		log.debug("sostituzioneTieneIlVecchioFile");
		Integer id = creaProdotto();
		String prima = carica(id, "a.png", PNG);
		String seconda = carica(id, "a.png", PNG);
		assertNotEquals(prima, seconda);
		assertEquals(seconda, immagine(id));
		assertTrue(Files.exists(suDisco(prima)));
		assertTrue(Files.exists(suDisco(seconda)));
	}

	// ---------- indirizzo dell'immagine ----------

	@Test
	@WithAnonymousUser
	public void getUrlSenzaLogin() throws Exception {
		log.debug("getUrlSenzaLogin");
		mockMvc.perform(get("/rest/utilities/public/getUrl").param("filename", "foto-1.png"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.msg").value("http://localhost/images/foto-1.png"));
	}

	@Test
	public void getUrlPortaAllImmagine() throws Exception {
		log.debug("getUrlPortaAllImmagine");
		String nome = carica(creaProdotto(), "foto.png", PNG);
		String json = mockMvc.perform(get("/rest/utilities/public/getUrl").param("filename", nome))
			.andExpect(status().isOk())
			.andReturn().getResponse().getContentAsString();
		mockMvc.perform(get(objectMapper.readTree(json).get("msg").asString()))
			.andExpect(status().isOk())
			.andExpect(content().bytes(PNG));
	}

	// ---------- permessi ----------

	@Test
	@WithMockUser(roles = "USER")
	public void userNonPuoCaricare() throws Exception {
		log.debug("userNonPuoCaricare");
		mockMvc.perform(multipart("/rest/utilities/admin/upload")
				.file(file("a.png", "image/png", PNG)).param("id", "1"))
			.andExpect(status().isForbidden());
	}

	@Test
	@WithAnonymousUser
	public void anonimoNonPuoCaricare() throws Exception {
		log.debug("anonimoNonPuoCaricare");
		mockMvc.perform(multipart("/rest/utilities/admin/upload")
				.file(file("a.png", "image/png", PNG)).param("id", "1"))
			.andExpect(status().isUnauthorized());
	}
}
