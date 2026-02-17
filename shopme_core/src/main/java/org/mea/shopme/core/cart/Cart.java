package org.mea.shopme.core.cart;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import org.mea.shopme.core.product.Product;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import jakarta.annotation.security.PermitAll;

import lombok.*;


@PermitAll
@Component
@SessionScope
@Data
public class Cart {
	private final Map<Long, CartItem> items = new HashMap<>();

	public void addProduct(Product product) {
		items.compute(product.getId(), (id,existing) -> {
			if ( existing == null ) return new CartItem(product);
			existing.increase();
			return existing;
		});
	}
	
	public void removeProduct(Long productId) {
		items.remove(productId);
	}
	
	public Map<Long, CartItem> getItems(){
		return items;
	}
	
	public double getTotal() {
		return items.values().stream()
				.mapToDouble(CartItem::getTotalPrice)
				.sum();
	}
	
	public void clear() {
		items.clear();
	}
	
	public void updateQuantity(Long productId, int qty) {
	    CartItem item = items.get(productId);
	    if (item != null) {
	        if (qty <= 0) {
	            items.remove(productId);
	        } else {
	            item.setQuantity(qty);
	        }
	    }
	}

	
}
