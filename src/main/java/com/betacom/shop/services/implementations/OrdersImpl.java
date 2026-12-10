package com.betacom.shop.services.implementations;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.betacom.shop.dto.input.OrderItemsReq;
import com.betacom.shop.dto.input.OrdersReq;
import com.betacom.shop.dto.output.OrdersDTO;
import com.betacom.shop.enums.OrderStatus;
import com.betacom.shop.exceptions.ShopException;
import com.betacom.shop.mapper.OrdersMap;
import com.betacom.shop.models.Orders;
import com.betacom.shop.models.Users;
import com.betacom.shop.repositories.IOrdersRepository;
import com.betacom.shop.repositories.IUsersRepository;
import com.betacom.shop.services.interfaces.IOrderItemsServices;
import com.betacom.shop.services.interfaces.IOrdersServices;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrdersImpl implements IOrdersServices {

    private final IOrdersRepository ordersR;
    private final IUsersRepository usersR;
    private final IOrderItemsServices orderItemsS;

    @Transactional
    @Override
    public void create(OrdersReq req) throws Exception {

        log.debug("Create Order {}", req);


        Users user = usersR.findById(req.getUserId())
            .orElseThrow(() ->new ShopException("usr-ntfnd"));


        Orders ord = new Orders();

        ord.setUser(user);
        ord.setOrderDate(LocalDateTime.now());
        ord.setStatus(OrderStatus.PENDING_PAYMENT);
        ord.setShippingAddress(req.getShippingAddress());
        ord.setTotal(BigDecimal.ZERO);


        ord = ordersR.save(ord);

        BigDecimal total = BigDecimal.ZERO;


        for (OrderItemsReq item : req.getItems()) {
            item.setOrderId(ord.getId());
            BigDecimal itemTotal = orderItemsS.create(item);
            total = total.add(itemTotal);
        }


        ord.setTotal(total);
        ordersR.save(ord);

        log.debug("Ordine creato con id: {}", ord.getId());
    }

	@Override
	public void update(OrdersReq req) throws Exception {
		log.debug("Update order {}", req);
		Orders ord = ordersR.findById(req.getId()) 
				.orElseThrow(() -> new ShopException("ord-ntfnd"));
		
		if (req.getShippingAddress() != null) ord.setShippingAddress(req.getShippingAddress());
		ordersR.save(ord);
		
		log.debug("Ordine aggiornato con id: {}", ord.getId());
	}

	@Override
	public List<OrdersDTO> list() throws Exception {
		List<Orders> lO = ordersR.findAll();
		return OrdersMap.buildOrdersDTO(lO);
	}

	@Override
	public List<OrdersDTO> listByStatus(OrderStatus status) throws Exception {
		log.debug("listByStatus {}", status);
		List<Orders> lO = ordersR.findByStatus(status);

		return OrdersMap.buildOrdersDTO(lO);
	}

	@Override
	public List<OrdersDTO> listByUser(Integer userId) throws Exception {
		log.debug("listByUser {}", userId);
		List<Orders> lO = ordersR.findByUserId(userId);

		return OrdersMap.buildOrdersDTO(lO);
	}


}