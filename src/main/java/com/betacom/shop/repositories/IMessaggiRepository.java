package com.betacom.shop.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.betacom.shop.models.Messaggi;
import com.betacom.shop.models.MessaggiID;

public interface IMessaggiRepository extends JpaRepository<Messaggi, MessaggiID> {

}
