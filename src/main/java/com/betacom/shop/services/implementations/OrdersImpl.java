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
import com.betacom.shop.models.Carts;
import com.betacom.shop.models.OrderItems;
import com.betacom.shop.models.Orders;
import com.betacom.shop.models.ProductsVariant;
import com.betacom.shop.models.Users;
import com.betacom.shop.repositories.ICartsRepository;
import com.betacom.shop.repositories.IOrdersRepository;
import com.betacom.shop.repositories.IUsersRepository;
import com.betacom.shop.security.CurrentUser;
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
    private final ICartsRepository cartsR;
    private final IOrderItemsServices orderItemsS;
    private final CurrentUser currentUser;
    private final OrdersMap ordersMap;

    @Transactional
    @Override
    public void create(Integer userId, OrdersReq req) throws Exception {

        log.debug("Create Order {}", req);


        // l'ordine è sempre dell'utente loggato
        Users user = usersR.findById(userId)
            .orElseThrow(() ->new ShopException("user-ntfnd"));

        Orders ord = salvaOrdine(user, req.getShippingAddress(), req.getItems());

        log.debug("Ordine creato con id: {}", ord.getId());
    }

    // crea l'ordine dalle righe del carrello e lo svuota, tutto in una transazione:
    // se una riga fallisce (stock, variante disattivata...) non cambia niente
    @Transactional
    @Override
    public void createFromCart(Integer userId, OrdersReq req) throws Exception {

        log.debug("Create Order from cart {}", req);

        // niente @Validated nel controller: i campi obbligatori si controllano qui
        if (req.getShippingAddress() == null || req.getShippingAddress().isBlank())
            throw new ShopException("ord-no-add");

        // si ordina sempre dal carrello dell'utente loggato
        Users user = usersR.findById(userId)
            .orElseThrow(() -> new ShopException("user-ntfnd"));

        Carts cart = cartsR.findByUserId(user.getId())
            .orElseThrow(() -> new ShopException("cart-empty"));
        if (cart.getItems().isEmpty())
            throw new ShopException("cart-empty");

        // ogni riga del carrello diventa una riga d'ordine (gli items del body vengono ignorati)
        List<OrderItemsReq> righe = cart.getItems().stream()
            .map(ci -> OrderItemsReq.builder()
                    .variantId(ci.getVariant().getId())
                    .quantity(ci.getQuantity())
                    .build())
            .toList();

        Orders ord = salvaOrdine(user, req.getShippingAddress(), righe);

        // orphanRemoval: le righe vengono cancellate dal DB
        cart.getItems().clear();
        cart.setUpdatedAt(LocalDateTime.now());

        log.debug("Ordine creato dal carrello con id: {}", ord.getId());
    }

    // salva l'ordine, crea le righe (controlli e scalo dello stock in OrderItemsImpl) e calcola il totale
    private Orders salvaOrdine(Users user, String indirizzo, List<OrderItemsReq> righe) throws Exception {

        Orders ord = new Orders();

        ord.setUser(user);
        ord.setOrderDate(LocalDateTime.now());
        ord.setStatus(OrderStatus.PENDING_PAYMENT);
        ord.setShippingAddress(indirizzo);
        ord.setTotal(BigDecimal.ZERO);

        ord = ordersR.save(ord);

        BigDecimal total = BigDecimal.ZERO;

        for (OrderItemsReq item : righe) {
            item.setOrderId(ord.getId());
            BigDecimal itemTotal = orderItemsS.create(item);
            total = total.add(itemTotal);
        }

        ord.setTotal(total);
        return ordersR.save(ord);
    }

	@Transactional
	@Override
	public void update(Integer userId, OrdersReq req) throws Exception {
		log.debug("Update order {}", req);
		Orders ord = ordersR.findById(req.getId())
				.orElseThrow(() -> new ShopException("ord-ntfnd"));
		currentUser.checkOwner(userId, ord.getUser().getId(), "ord-forbidden");

		// l'indirizzo si può cambiare solo prima della spedizione
		if (ord.getStatus() != OrderStatus.PENDING_PAYMENT && ord.getStatus() != OrderStatus.PAID)
			throw new ShopException("ord-not-editable");

		// null = indirizzo invariato; vuoto o solo spazi = rifiutato
		if (req.getShippingAddress() != null) {
			if (req.getShippingAddress().isBlank())
				throw new ShopException("ord-no-add");
			ord.setShippingAddress(req.getShippingAddress());
		}
		ordersR.save(ord);

		log.debug("Ordine aggiornato con id: {}", ord.getId());
	}

	@Transactional
	@Override
	public void changeStatus(Integer id, OrderStatus status) throws Exception {
		log.debug("changeStatus {} -> {}", id, status);
		Orders ord = ordersR.findById(id)
				.orElseThrow(() -> new ShopException("ord-ntfnd"));
		applicaStato(ord, status);
	}

	// pagamento simulato: il cliente porta il proprio ordine da PENDING_PAYMENT a PAID
	@Transactional
	@Override
	public void pay(Integer userId, Integer id) throws Exception {
		log.debug("pay {}", id);
		applicaStato(caricaMio(userId, id), OrderStatus.PAID);
	}

	// il cliente annulla il proprio ordine (solo da PENDING_PAYMENT o PAID)
	@Transactional
	@Override
	public void cancel(Integer userId, Integer id) throws Exception {
		log.debug("cancel {}", id);
		applicaStato(caricaMio(userId, id), OrderStatus.CANCELLED);
	}

	// ordine dell'utente loggato (un ADMIN può accedere a tutti)
	private Orders caricaMio(Integer userId, Integer id) {
		Orders ord = ordersR.findById(id)
				.orElseThrow(() -> new ShopException("ord-ntfnd"));
		currentUser.checkOwner(userId, ord.getUser().getId(), "ord-forbidden");
		return ord;
	}

	private void applicaStato(Orders ord, OrderStatus status) {
		if (status == null || !transizioneAmmessa(ord.getStatus(), status))
			throw new ShopException("ord-status-invalid");

		// ordine annullato: i pezzi tornano disponibili in magazzino
		if (status == OrderStatus.CANCELLED) {
			for (OrderItems item : ord.getItems()) {
				ProductsVariant v = item.getVariant();
				v.setStockQuantity(v.getStockQuantity() + item.getQuantity());
			}
		}

		ord.setStatus(status);
		ordersR.save(ord);
	}

	// passaggi di stato consentiti; DELIVERED e CANCELLED sono finali
	private boolean transizioneAmmessa(OrderStatus da, OrderStatus a) {
		return switch (da) {
			case PENDING_PAYMENT -> a == OrderStatus.PAID || a == OrderStatus.CANCELLED;
			case PAID -> a == OrderStatus.SHIPPED || a == OrderStatus.CANCELLED;
			case SHIPPED -> a == OrderStatus.DELIVERED;
			default -> false;
		};
	}

	@Transactional(readOnly = true)
	@Override
	public List<OrdersDTO> list() throws Exception {
		List<Orders> lO = ordersR.findAll();
		return ordersMap.buildOrdersDTO(lO);
	}

	@Transactional(readOnly = true)
	@Override
	public List<OrdersDTO> listByStatus(OrderStatus status) throws Exception {
		log.debug("listByStatus {}", status);
		List<Orders> lO = ordersR.findByStatus(status);

		return ordersMap.buildOrdersDTO(lO);
	}

	@Transactional(readOnly = true)
	@Override
	public List<OrdersDTO> myOrders(Integer userId) throws Exception {
		log.debug("myOrders {}", userId);
		List<Orders> lO = ordersR.findByUserId(userId);

		return ordersMap.buildOrdersDTO(lO);
	}

	// dettaglio: un USER vede solo i propri ordini, un ADMIN tutti
	@Transactional(readOnly = true)
	@Override
	public OrdersDTO getById(Integer userId, Integer id) throws Exception {
		log.debug("getById {}", id);
		return ordersMap.buildOrdersDTO(caricaMio(userId, id));
	}


}