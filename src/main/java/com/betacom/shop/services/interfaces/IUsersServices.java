package com.betacom.shop.services.interfaces;

import java.util.List;

import com.betacom.shop.dto.input.UsersReq;
import com.betacom.shop.dto.output.MeDTO;
import com.betacom.shop.dto.output.UsersDTO;

public interface IUsersServices {

	void create(UsersReq req) throws Exception;
	void update(Integer userId, UsersReq req) throws Exception;
	void delete(Integer id) throws Exception;

	List<UsersDTO> list();
	MeDTO me(Integer userId) throws Exception;
	UsersDTO getById(Integer userId, Integer id) throws Exception;
}
