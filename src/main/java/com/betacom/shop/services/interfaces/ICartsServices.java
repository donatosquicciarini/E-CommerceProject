package com.betacom.shop.services.interfaces;

import com.betacom.shop.dto.input.CartItemReq;
import com.betacom.shop.dto.output.CartsDTO;

public interface ICartsServices {
	
	public void addItem (CartItemReq req) throws Exception;
	public void updateItem (CartItemReq req) throws Exception;
	public void deleteItem (Integer id) throws Exception;

	CartsDTO getCart (Integer userId) throws Exception;

}
