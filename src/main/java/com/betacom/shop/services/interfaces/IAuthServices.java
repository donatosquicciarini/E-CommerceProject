package com.betacom.shop.services.interfaces;

import com.betacom.shop.dto.input.LoginReq;
import com.betacom.shop.dto.output.LoginDTO;
import com.betacom.shop.dto.output.LoginResult;

public interface IAuthServices {
	LoginResult  login(LoginReq req) throws Exception;
	LoginDTO refresh(String refreshToken);

}
