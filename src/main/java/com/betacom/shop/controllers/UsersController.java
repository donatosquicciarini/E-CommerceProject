package com.betacom.shop.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.betacom.shop.dto.input.LoginReq;
import com.betacom.shop.dto.input.UsersReq;
import com.betacom.shop.dto.input.ValidationGroup;
import com.betacom.shop.dto.output.ResponseDTO;
import com.betacom.shop.services.interfaces.IUsersServices;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/rest/users")
public class UsersController {

	private final IUsersServices usersS;

	@PostMapping("/create")
	public ResponseEntity<ResponseDTO> create(
			@Validated(ValidationGroup.Create.class)
			@RequestBody UsersReq req) throws Exception {
		log.debug("create {}", req.getUsername());
		usersS.create(req);
		return ResponseEntity.ok(ResponseDTO.builder().msg("Create successfull").build());
	}

	@PatchMapping("/update")
	public ResponseEntity<ResponseDTO> update(
			@Validated(ValidationGroup.Update.class)
			@RequestBody UsersReq req) throws Exception {
		log.debug("update {}", req.getId());
		usersS.update(req);
		return ResponseEntity.ok(ResponseDTO.builder().msg("Update successfull").build());
	}

	@DeleteMapping("/delete/{id}")
	public ResponseEntity<ResponseDTO> delete(@PathVariable Integer id) throws Exception {
		log.debug("delete {}", id);
		usersS.delete(id);
		return ResponseEntity.ok(ResponseDTO.builder().msg("Delete successfull").build());
	}

	@GetMapping("/list")
	public ResponseEntity<Object> list() throws Exception {
		log.debug("list");
		return ResponseEntity.ok(usersS.list());
	}

	@GetMapping("/getById")
	public ResponseEntity<Object> getById(@RequestParam Integer id) throws Exception {
		log.debug("getById {}", id);
		return ResponseEntity.ok(usersS.getById(id));
	}

	@PostMapping("/login")
	public ResponseEntity<Object> login(
			@Validated(ValidationGroup.Create.class)
			@RequestBody LoginReq req) throws Exception {
		log.debug("login {}", req.getUsername());
		return ResponseEntity.ok(usersS.login(req));
	}
}
