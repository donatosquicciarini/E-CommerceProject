package com.betacom.shop.services.interfaces;

import org.springframework.web.multipart.MultipartFile;

public interface IUploadServices {

	String saveImage(MultipartFile file, Integer productId) throws Exception;

	String buildUrl(String filename);
}
