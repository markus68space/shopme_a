package org.mea.shopme.core.cart;

import java.util.ArrayList;
import java.util.List;

import org.mea.shopme.core.user.User;

import lombok.*;

import jakarta.persistence.*;

@Entity
@Table( name = "shopping_carts")
@Data
public class ShoppingCart {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@OneToOne
	@JoinColumn(name = "user_id", unique = true)
	private User user;
	
	@OneToMany(
			mappedBy = "cart",
			cascade = CascadeType.ALL,
			orphanRemoval = true
	)
	private List<ShoppingCartItem> items = new ArrayList<>();
	
	public void addItem(ShoppingCartItem item) {
		items.add(item);
		item.setCart(this);
	}
	
	public void removeItem(ShoppingCartItem item) {
		items.remove(item);
		item.setCart(null);
	}
	
}
