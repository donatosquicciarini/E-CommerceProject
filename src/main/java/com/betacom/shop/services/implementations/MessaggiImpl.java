package com.betacom.shop.services.implementations;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.betacom.shop.models.Messaggi;
import com.betacom.shop.models.MessaggiID;
import com.betacom.shop.repositories.IMessaggiRepository;
import com.betacom.shop.services.interfaces.IMessaggiService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@Service
public class MessaggiImpl implements IMessaggiService {

	private final IMessaggiRepository msgR;

	@Value("${lang}")
	private String lang;

	@Override
	public String get(String code) {
		log.debug("get {}", code);
		Optional<Messaggi> m = msgR.findById(new MessaggiID(lang, code));
		if (m.isEmpty())
			return code;
		return m.get().getMessaggio();
	}
}
