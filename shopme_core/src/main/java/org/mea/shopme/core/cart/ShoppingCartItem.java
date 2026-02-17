package org.mea.shopme.core.cart;

import org.mea.shopme.core.product.Product;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "shopping_cart_items")
@Data
public class ShoppingCartItem {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@ManyToOne
	@JoinColumn(name = "cart_id")
	private ShoppingCart cart;
	@ManyToOne
	@JoinColumn(name = "product_id")
	private Product product;
	private int quantity;
	@Column(name = "unit_price")
	private double unitPrice;
}
