package com.betacom.shop.services.implementations;
import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;

import com.betacom.shop.dto.input.OrderItemsReq;
import com.betacom.shop.dto.output.OrderItemsDTO;
import com.betacom.shop.models.OrderItems;
import com.betacom.shop.models.Orders;
import com.betacom.shop.models.ProductsVariant;
import com.betacom.shop.repositories.IOrderItemsRepository;
import com.betacom.shop.repositories.IOrdersRepository;
import com.betacom.shop.repositories.IProductsVariantRepository;
import com.betacom.shop.services.interfaces.IOrderItemsServices;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderItemsImpl implements IOrderItemsServices {

    private final IOrderItemsRepository orderItemsR;
    private final IOrdersRepository ordersR;
    private final IProductsVariantRepository variantsR;

    @Transactional
    @Override
    public BigDecimal create(OrderItemsReq req) throws Exception {

        log.debug("Create OrderItem {}", req);

        Orders order = ordersR.findById(req.getOrderId())
            .orElseThrow(() -> new Exception("Order not found"));

        ProductsVariant variant = variantsR.findById(req.getVariantId())
            .orElseThrow(() -> new Exception("Variant not found"));

        if (variant.getActive() == null || !variant.getActive()) {
            throw new Exception("Variante non attiva");
        }

        if (variant.getStock() < req.getQuantity()) {
            throw new Exception("Sotck insufficente");
        }

        OrderItems item = new OrderItems();
        item.setOrder(order);
        item.setVariant(variant);
        item.setQuantity(req.getQuantity());
        item.setPurchasePrice(variant.getPrice());

        orderItemsR.save(item);

        variant.setStock(variant.getStock() - req.getQuantity());
        variantsR.save(variant);

        return variant.getPrice()
            .multiply(BigDecimal.valueOf(req.getQuantity()));
    }

	@Override
	public void update(OrderItemsReq req) throws Exception {
		// TODO Auto-generated method stub
		
	}

	@Override
	public List<OrderItemsDTO> list() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<OrderItemsDTO> listByOrder(Integer orderId) throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<OrderItemsDTO> listByVariant(Integer variantId) throws Exception {
		// TODO Auto-generated method stub
		return null;
	}
}
