package com.betacom.shop.services.implementations;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;

import com.betacom.shop.dto.input.OrderItemsReq;
import com.betacom.shop.dto.output.OrderItemsDTO;
import com.betacom.shop.exceptions.ShopException;
import com.betacom.shop.mapper.OrderItemsMap;

import com.betacom.shop.models.OrderItems;
import com.betacom.shop.models.Orders;
import com.betacom.shop.models.ProductsVariant;
import com.betacom.shop.repositories.IOrderItemsRepository;
import com.betacom.shop.repositories.IOrdersRepository;
import com.betacom.shop.repositories.IProductsVariantRepository;
import com.betacom.shop.security.CurrentUser;
import com.betacom.shop.services.interfaces.IOrderItemsServices;

import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderItemsImpl implements IOrderItemsServices {

    private final IOrderItemsRepository orderItemsR;
    private final IOrdersRepository ordersR;
    private final IProductsVariantRepository variantsR;
    private final CurrentUser currentUser;
    private final OrderItemsMap orderItemsMap;

    @Transactional
    @Override
    public BigDecimal create(OrderItemsReq req) throws Exception {

        log.debug("Create OrderItem {}", req);

        // protezione anche se il metodo viene chiamato senza passare dalla validazione del controller
        if (req.getQuantity() == null || req.getQuantity() <= 0) {
            throw new ShopException("ordit-quantity-invalid");
        }

        Orders order = ordersR.findById(req.getOrderId())
            .orElseThrow(() -> new ShopException("ord-ntfnd"));

        ProductsVariant variant = variantsR.findById(req.getVariantId())
            .orElseThrow(() -> new ShopException("var-ntfnd"));

        if (variant.getActive() == null || !variant.getActive()) {
            throw new ShopException("var-ntact");
        }

        // anche il prodotto deve essere attivo
        if (!Boolean.TRUE.equals(variant.getProduct().getActive())) {
            throw new ShopException("prod-ntact");
        }

        if (variant.getStockQuantity() < req.getQuantity()) {
            throw new ShopException("stock-insuff");
        }

        OrderItems item = new OrderItems();
        item.setOrder(order);
        item.setVariant(variant);
        item.setQuantity(req.getQuantity());
        // il prezzo è sul prodotto (le varianti non hanno un prezzo proprio)
        BigDecimal price = variant.getProduct().getPrice();
        item.setPurchasePrice(price);

        orderItemsR.save(item);

        variant.setStockQuantity(variant.getStockQuantity() - req.getQuantity());
        variantsR.save(variant);

        return price
            .multiply(BigDecimal.valueOf(req.getQuantity()));
    }


	@Transactional(readOnly = true)
	@Override
	public List<OrderItemsDTO> list() throws Exception {
		List<OrderItems> lI = orderItemsR.findAll();
		return orderItemsMap.buildOrderItemsDTO(lI);
	}

	@Transactional(readOnly = true)
	@Override
	public List<OrderItemsDTO> listByOrder(Integer userId, Integer orderId) throws Exception {
		log.debug("listByOrder {}", orderId);
		// un USER vede solo le righe dei propri ordini
		ordersR.findById(orderId)
				.ifPresent(o -> currentUser.checkOwner(userId, o.getUser().getId(), "ord-forbidden"));
		List<OrderItems> lI = orderItemsR.findByOrderId(orderId);

		return orderItemsMap.buildOrderItemsDTO(lI);
	}

	@Transactional(readOnly = true)
	@Override
	public List<OrderItemsDTO> listByVariant(Integer variantId) throws Exception {
		log.debug("listByVariant {}", variantId);
		List<OrderItems> lI = orderItemsR.findByVariantId(variantId);

		return orderItemsMap.buildOrderItemsDTO(lI);
	}
}
