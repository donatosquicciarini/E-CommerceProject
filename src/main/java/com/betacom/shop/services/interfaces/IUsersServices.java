package com.betacom.shop.services.interfaces;

import java.util.List;

import com.betacom.shop.dto.input.LoginReq;
import com.betacom.shop.dto.input.UsersReq;
import com.betacom.shop.dto.output.LoginDTO;
import com.betacom.shop.dto.output.UsersDTO;

public interface IUsersServices {

	void create(UsersReq req) throws Exception;
	void update(UsersReq req) throws Exception;
	void delete(Integer id) throws Exception;

	List<UsersDTO> list();
	UsersDTO getById(Integer id) throws Exception;

	LoginDTO login(LoginReq req) throws Exception;
}
