package org.mea.shopme.core.cart;

import org.mea.shopme.core.product.Product;

import lombok.*;

@Data
public class CartItem {
	private final Product product;
	private int quantity;
	
	public CartItem(Product product) {
		this.product = product;
		this.quantity = 1;
	}
	
	public void increase() {
		quantity++;
	}
	
	public void decrease() {
		if ( quantity > 1) quantity--;
	}
	
	public double getTotalPrice() {
		return product.getPrice() * quantity;
	}

}
