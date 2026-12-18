package com.betacom.shop.services.implementations;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.betacom.shop.dto.input.CartItemReq;
import com.betacom.shop.dto.output.CartsDTO;
import com.betacom.shop.exceptions.ShopException;
import com.betacom.shop.mapper.CartsMap;
import com.betacom.shop.models.CartItems;
import com.betacom.shop.models.Carts;
import com.betacom.shop.models.ProductsVariant;
import com.betacom.shop.models.Users;
import com.betacom.shop.repositories.ICartItemsRepository;
import com.betacom.shop.repositories.ICartsRepository;
import com.betacom.shop.repositories.IProductsVariantRepository;
import com.betacom.shop.repositories.IUsersRepository;
import com.betacom.shop.security.CurrentUser;
import com.betacom.shop.services.interfaces.ICartsServices;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class CartsImpl implements ICartsServices {

	private final ICartsRepository caR;
	private final ICartItemsRepository itR;
	private final IUsersRepository usR;
	private final IProductsVariantRepository pdR;
	private final CurrentUser currentUser;
	private final CartsMap cartsMap;

	// trova il carrello dell'utente; se non esiste lo crea
	private Carts findOrCreateCart(Integer userId) {

		Optional<Carts> trovato = caR.findByUserId(userId);
		if (trovato.isPresent()) {
			return trovato.get();
		}

		Users user = usR.findById(userId)
				.orElseThrow(() -> new ShopException("user-ntfnd"));

		Carts nuovo = new Carts();
		nuovo.setUser(user);
		nuovo.setUpdatedAt(LocalDateTime.now());

		return caR.save(nuovo);
	}

	@Transactional
	@Override
	public CartsDTO getCart(Integer userId) throws Exception {
		log.debug("Carrello per utente {}", userId);

		Carts cart = findOrCreateCart(userId);
		return cartsMap.buildCartsDTO(cart);
	}

	@Transactional
	@Override
	public void addItem(Integer userId, CartItemReq req) throws Exception {
		log.debug("Aggiunta elemento {}", req);

		// si aggiunge sempre al carrello dell'utente loggato
		Carts cart = findOrCreateCart(userId);

		ProductsVariant variante = pdR.findById(req.getVariantId())
				.orElseThrow(() -> new ShopException("var-ntfnd"));

		checkAcquistabile(variante);

		Optional<CartItems> esistente = itR.findByCartIdAndVariantId(cart.getId(), variante.getId());

		// la quantità totale della riga non può superare il limite per riga né lo stock
		// (la validazione garantisce req.getQuantity() <= MAX_QUANTITY: la somma resta piccola, niente overflow)
		int giaNelCarrello = esistente.map(CartItems::getQuantity).orElse(0);
		if (giaNelCarrello + req.getQuantity() > CartItemReq.MAX_QUANTITY)
			throw new ShopException("cart-quantity-invalid");
		checkStock(variante, giaNelCarrello + req.getQuantity());

		if (esistente.isPresent()) {
			CartItems riga = esistente.get();
			riga.setQuantity(riga.getQuantity() + req.getQuantity());
			itR.save(riga);
		} else {
			CartItems riga = new CartItems();
			riga.setCart(cart);
			riga.setVariant(variante);
			riga.setQuantity(req.getQuantity());
			itR.save(riga);
		}

		cart.setUpdatedAt(LocalDateTime.now());
		caR.save(cart);
	}

	@Transactional
	@Override
	public void updateItem(Integer userId, CartItemReq req) throws Exception {
		log.debug("Modifica elemento {}", req);
		CartItems riga= itR.findById(req.getId())
				.orElseThrow(()-> new ShopException("cart-item-ntfnd"));
		currentUser.checkOwner(userId, riga.getCart().getUser().getId(), "cart-forbidden");

		checkAcquistabile(riga.getVariant());
		checkStock(riga.getVariant(), req.getQuantity());

		riga.setQuantity(req.getQuantity());
		itR.save(riga);

		riga.getCart().setUpdatedAt(LocalDateTime.now());
	}

	@Transactional
	@Override
	public void deleteItem(Integer userId, Integer id) throws Exception {
		log.debug("Eliminazione elemento {}", id);
		
		CartItems riga = itR.findById(id)
				.orElseThrow(() -> new ShopException("cart-item-ntfnd"));
		currentUser.checkOwner(userId, riga.getCart().getUser().getId(), "cart-forbidden");

		Carts cart = riga.getCart();
		cart.getItems().remove(riga);   // orphanRemoval: tiene allineata la lista del carrello
		itR.delete(riga);
		cart.setUpdatedAt(LocalDateTime.now());
	}

	// variante e prodotto devono essere acquistabili
	private void checkAcquistabile(ProductsVariant variante) {
		if (!Boolean.TRUE.equals(variante.getActive()))
			throw new ShopException("var-ntact");
		if (!Boolean.TRUE.equals(variante.getProduct().getActive()))
			throw new ShopException("prod-ntact");
	}

	private void checkStock(ProductsVariant variante, int quantita) {
		if (quantita > variante.getStockQuantity())
			throw new ShopException("stock-insuff");
	}

}
