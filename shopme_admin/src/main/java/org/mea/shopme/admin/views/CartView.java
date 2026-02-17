package org.mea.shopme.admin.views;

import java.util.List;

import org.mea.shopme.core.cart.Cart;
import org.mea.shopme.core.cart.CartItem;
import org.mea.shopme.core.cart.ShoppingCart;
import org.mea.shopme.core.cart.ShoppingCartItem;
import org.mea.shopme.core.cart.ShoppingCartService;
import org.mea.shopme.core.user.ShopmeUserDetails;
import org.mea.shopme.core.user.User;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.server.auth.AnonymousAllowed;

import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;

@AnonymousAllowed
//@PermitAll
//@RolesAllowed("user")
@Route( value = "cart" , layout = MainLayoutA.class )
//@Route("cart")
@PageTitle("Your Cart")
public class CartView extends VerticalLayout {

    private final Cart cart;
    
    private final ShoppingCartService shoppingCartService;
    
    private H3 totalLabel;

    public CartView(Cart cart,
    		ShoppingCartService shoppingCartService) {
        
    	this.cart = cart;
    	
    	//this.cart = VaadinSession.getCurrent().getAttribute(Cart.class);
    	
        this.shoppingCartService = shoppingCartService;

        add(new H3("Your Cart"));
        
        String email = SecurityContextHolder.getContext()
				.getAuthentication()
				.getName();
		
		add(new Span(email));
		
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		boolean loggedIn = auth != null && auth.isAuthenticated() 
				&& auth.getPrincipal() instanceof ShopmeUserDetails;
		User user = null;
		if (loggedIn) {
			user = ((ShopmeUserDetails) auth.getPrincipal()).getUser();
		}
		
		User finalUser = user; // effectively final for lambda

        Grid<CartItem> grid = new Grid<>(CartItem.class, false);

        grid.addColumn(item -> item.getProduct().getName()).setHeader("Product");
        grid.addColumn(CartItem::getQuantity).setHeader("Qty");
        grid.addColumn(CartItem::getTotalPrice).setHeader("Total");

        grid.addComponentColumn(item -> {
            HorizontalLayout actions = new HorizontalLayout();

            Button minus = new Button("-");
            minus.addClickListener(e1 -> {
            	/*
                item.decrease();
                refresh(grid);
                */
            	
            	if (finalUser != null) {
            		// logged-in → update DB cart
            		shoppingCartService.updateQuantity(finalUser,
            				item.getProduct().getId(),
            				item.getQuantity() - 1);
            	} else {
            		// anonymous → update session cart
            		item.decrease();
            	}
            	refresh(grid, finalUser);
            	
            });

            Button plus = new Button("+");
            plus.addClickListener(e2 -> {
            	/*
            	item.increase();
                refresh(grid);
                */
            	if (finalUser != null) {
            		shoppingCartService.updateQuantity(finalUser,
            				item.getProduct().getId(),
            				item.getQuantity() + 1);
            	} else {
            		item.increase();
            	}
            	refresh(grid, finalUser);
            });

            Button remove = new Button("Remove");
            remove.addClickListener(e3 -> {
            	/*
                cart.removeProduct(item.getProduct().getId());
                refresh(grid);
                */
            	if (finalUser != null) {
            		shoppingCartService.removeProduct(finalUser,
            				item.getProduct().getId());
            	} else {
            		cart.removeProduct(item.getProduct().getId());
            	}
            	refresh(grid, finalUser);
            });

            actions.add(minus, plus, remove);
            
            return actions;
            
        }).setHeader("Actions");

        grid.setItems(cart.getItems().values());
        
        //refresh(grid,user);

        add(grid);

        totalLabel = new H3("Total: " + cart.getTotal());
        add(totalLabel);
    }

    private void refresh(Grid<CartItem> grid) {
        grid.setItems(cart.getItems().values());
        
        totalLabel.setText("Total: " + cart.getTotal());
    }
    
    private void refresh(Grid<CartItem> grid, User user) {
    	if (user != null) {
    		// logged-in → load DB cart
    		ShoppingCart dbCart = shoppingCartService.getOrCreateCart(user);
    		
    		List<CartItem> items = dbCart.getItems()
    				.stream()
    				.map(this::toCartItem)
    				.toList();
    		
    		grid.setItems(items);
    		
    	} else {
    		// anonymous → load session cart
    		grid.setItems(cart.getItems().values());
    	}
    	
    	totalLabel.setText("Total: " + cart.getTotal());
    }
    
    private CartItem toCartItem(ShoppingCartItem item) {
        CartItem ci = new CartItem(item.getProduct());
        ci.setQuantity(item.getQuantity());
        return ci;
    }

    
}

