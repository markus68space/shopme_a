package org.mea.shopme.admin.views;

import org.mea.shopme.core.cart.Cart;
import org.mea.shopme.core.cart.ShoppingCartService;
import org.mea.shopme.core.product.Product;
import org.mea.shopme.core.product.ProductService;
import org.mea.shopme.core.user.ShopmeUserDetails;
import org.mea.shopme.core.user.User;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.server.auth.AnonymousAllowed;

import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;

@AnonymousAllowed
//@RolesAllowed("user")
//@PermitAll
@Route( value = "products" , layout = MainLayoutA.class )
//@Route("products")
@PageTitle("Products")
public class ProductView extends VerticalLayout {

	private final ProductService productService;
	private final Cart cart;
	
	private final ShoppingCartService shoppinCartService;
	
	public ProductView(ProductService productService, Cart cart,
			ShoppingCartService shoppingCartService) {
		this.productService = productService;
		this.cart = cart;
		
		this.shoppinCartService = shoppingCartService;
		
		add(new H3("Products"));
		
		String email = SecurityContextHolder.getContext()
				.getAuthentication()
				.getName();
		
		add(new Span(email));
		
		Grid<Product> grid = new Grid<>(Product.class,false);
		grid.addColumn(Product::getName).setHeader("Name");
		grid.addColumn(Product::getDescription).setHeader("Description");
		grid.addColumn(Product::getPrice).setHeader("Price");
		
		grid.addComponentColumn(product -> {
			Button add = new Button("Add to cart");
			add.addClickListener(event -> {
				/*
				cart.addProduct(product);
				Notification.show(product.getName() + " added to cart");
				*/
				Authentication auth = SecurityContextHolder.getContext().getAuthentication();
				if (auth != null && auth.isAuthenticated() &&
						auth.getPrincipal() instanceof ShopmeUserDetails details) {
					User user = details.getUser();
					shoppingCartService.addProduct(user, product.getId(), 1);
				} else {
					// anonymous user → use session cart
					//Cart sessionCart = VaadinSession.getCurrent().getAttribute(Cart.class);
					cart.addProduct(product);
					Notification.show(product.getName() + " added to cart");
				}
			});
			return add;
		})
		.setHeader("Actions");
		
		grid.setItems(productService.getAllProducts());
		
		add(grid);
		
	}
}
