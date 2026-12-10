package com.betacom.shop.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import com.betacom.shop.models.Users;

public interface IUsersRepository extends JpaRepository<Users, Integer>{

}
