package com.betacom.shop.controllers;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.betacom.shop.dto.output.ResponseDTO;
import com.betacom.shop.exceptions.ShopException;
import com.betacom.shop.services.interfaces.IUploadServices;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/rest/utilities")
public class UploadController {

	private final IUploadServices uploadS;

	// id = prodotto; in msg torna il nome del file salvato
	@PostMapping(value = "/admin/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<ResponseDTO> uploadImage(
			@RequestParam MultipartFile file,
			@RequestParam Integer id) throws Exception {
		log.debug("uploadImage {}", id);

		// controllo del content type: image/png, image/jpeg, ...
		if (file.getContentType() == null || !file.getContentType().startsWith("image/"))
			throw new ShopException("img-invalid");

		return ResponseEntity.ok(ResponseDTO.builder().msg(uploadS.saveImage(file, id)).build());
	}

	// dal nome del file all'indirizzo completo dell'immagine
	@GetMapping("/public/getUrl")
	public ResponseEntity<ResponseDTO> getUrl(@RequestParam String filename) {
		log.debug("getUrl {}", filename);
		return ResponseEntity.ok(ResponseDTO.builder().msg(uploadS.buildUrl(filename)).build());
	}
}
