package com.betacom.shop.services.implementations;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.betacom.shop.exceptions.ShopException;
import com.betacom.shop.models.Products;
import com.betacom.shop.repositories.IProductsRepository;
import com.betacom.shop.services.interfaces.IUploadServices;

import lombok.extern.slf4j.Slf4j;

/*
 * Immagini dei prodotti: il file va nella cartella app.upload.dir,
 * nel prodotto si salva solo il nome del file (<nome>-<uuid>.<estensione>).
 */
@Slf4j
@Service
public class UploadImpl implements IUploadServices {

	private final Path uploadPath;
	private final IProductsRepository productsR;

	public UploadImpl(@Value("${app.upload.dir:uploads}") String uploadDir,
			IProductsRepository productsR) throws IOException {
		this.uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
		this.productsR = productsR;
		Files.createDirectories(uploadPath);
	}

	@Transactional
	@Override
	public String saveImage(MultipartFile file, Integer productId) throws Exception {
		log.debug("saveImage {}", productId);

		Products product = productsR.findById(productId)
				.orElseThrow(() -> new ShopException("prod-ntfnd"));

		if (file.isEmpty())
			throw new ShopException("img-empty");

		String uniqueName = buildFileName(file);
		log.debug("uniqueName: {}", uniqueName);

		try (InputStream in = file.getInputStream()) {
			Files.copy(in, uploadPath.resolve(uniqueName), StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException e) {
			log.error("Salvataggio immagine non riuscito", e);
			throw new ShopException("img-save-error");
		}

		product.setImageUrl(uniqueName);
		productsR.save(product);

		return uniqueName;
	}

	// es. http://localhost:9090/images/foto-<uuid>.png
	@Override
	public String buildUrl(String filename) {
		// fuori da una richiesta HTTP (es. test dei service) non c'è host e porta da cui partire
		if (RequestContextHolder.getRequestAttributes() == null)
			return "/images/" + filename;
		return ServletUriComponentsBuilder.fromCurrentContextPath()
				.pathSegment("images", filename)
				.toUriString();
	}

	/*
	 * Nome unico: nome originale + uuid + estensione.
	 * Il nome lo decide chi carica: si toglie l'eventuale percorso (../../foto.png)
	 * e si sostituiscono spazi e caratteri speciali, così il file resta nella cartella di upload.
	 */
	private String buildFileName(MultipartFile file) {
		String original = file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
		String name = original.substring(Math.max(original.lastIndexOf('/'), original.lastIndexOf('\\')) + 1)
				.trim()
				.replaceAll("[^A-Za-z0-9._-]+", "_");

		int dot = name.lastIndexOf('.');
		String extension = dot < 0 ? "" : name.substring(dot);
		String baseName = dot < 0 ? name : name.substring(0, dot);

		return baseName + "-" + UUID.randomUUID() + extension;
	}
}
