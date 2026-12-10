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
            .orElseThrow(() ->
                new IllegalArgumentException("Utente non trovato"));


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
		// TODO Auto-generated method stub
		
	}

	@Override
	public List<OrdersDTO> list() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<OrdersDTO> listByStatus(OrderStatus status) throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<OrdersDTO> listByUser(Integer userId) throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<OrdersDTO> listByOrderDate(LocalDateTime startDate, LocalDateTime endDate) throws Exception {
		// TODO Auto-generated method stub
		return null;
	}
}