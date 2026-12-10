package com.betacom.shop.models;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "messaggio_sistema")
public class Messaggi {

	@EmbeddedId
	private MessaggiID msgID;

	private String messaggio;
}
