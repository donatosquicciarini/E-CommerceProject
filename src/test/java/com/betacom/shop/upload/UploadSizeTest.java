package com.betacom.shop.upload;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;

import com.betacom.shop.enums.Roles;
import com.betacom.shop.models.Users;
import com.betacom.shop.security.JwtService;

import lombok.extern.slf4j.Slf4j;

/*
 * Il limite di dimensione lo applica Tomcat, che MockMvc non avvia:
 * qui serve il server vero, con un token vero.
 */
@Slf4j
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
public class UploadSizeTest {

	@Value("${local.server.port}")
	private int port;

	@Autowired
	private JwtService jwtService;

	private HttpResponse<String> carica(int dimensione) throws Exception {
		Users admin = new Users();
		admin.setId(1);
		admin.setUsername("admin-upload");
		admin.setRole(Roles.ADMIN);

		ByteArrayOutputStream body = new ByteArrayOutputStream();
		body.write(("--confine\r\nContent-Disposition: form-data; name=\"id\"\r\n\r\n-1\r\n"
				+ "--confine\r\nContent-Disposition: form-data; name=\"file\"; filename=\"a.png\"\r\n"
				+ "Content-Type: image/png\r\n\r\n").getBytes(StandardCharsets.UTF_8));
		body.write(new byte[dimensione]);
		body.write("\r\n--confine--\r\n".getBytes(StandardCharsets.UTF_8));

		HttpRequest req = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/rest/utilities/admin/upload"))
				.header("Authorization", "Bearer " + jwtService.generateToken(admin))
				.header("Content-Type", "multipart/form-data; boundary=confine")
				.POST(HttpRequest.BodyPublishers.ofByteArray(body.toByteArray()))
				.build();
		try (HttpClient client = HttpClient.newHttpClient()) {
			return client.send(req, HttpResponse.BodyHandlers.ofString());
		}
	}

	@Test
	public void limiteDimensione() throws Exception {
		log.debug("limiteDimensione");
		// 4 MB: passa il limite e arriva al service (il prodotto -1 non esiste)
		HttpResponse<String> piccola = carica(4 * 1024 * 1024);
		assertEquals(400, piccola.statusCode());
		assertTrue(piccola.body().contains("prod-ntfnd"));

		// 10 MB: oltre il limite, ma la risposta deve arrivare leggibile
		HttpResponse<String> grande = carica(10 * 1024 * 1024);
		assertEquals(400, grande.statusCode());
		assertTrue(grande.body().contains("img-too-large"));
	}
}
