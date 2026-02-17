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

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.server.auth.AnonymousAllowed;

import jakarta.annotation.security.PermitAll;

@AnonymousAllowed
@PermitAll
@Route( value = "cartC" , layout = MainLayoutA.class )
//@Route("cartC")
@PageTitle("cartC")
public class CartViewC extends VerticalLayout implements BeforeEnterObserver {

    private final ShoppingCartService shoppingCartService;

    private Grid<CartItem> grid = new Grid<>(CartItem.class, false);
    private H3 totalLabel = new H3();

    public CartViewC(ShoppingCartService shoppingCartService) {
        this.shoppingCartService = shoppingCartService;

        add(new H3("Your Cart"));

        grid.addColumn(item -> item.getProduct().getName()).setHeader("Product");
        grid.addColumn(CartItem::getQuantity).setHeader("Qty");
        grid.addColumn(CartItem::getTotalPrice).setHeader("Total");

        grid.addComponentColumn(this::buildActions).setHeader("Actions");

        add(grid, totalLabel);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        refresh();
    }

    private Component buildActions(CartItem item) {
        HorizontalLayout actions = new HorizontalLayout();

        Button minus = new Button("-");
        minus.addClickListener(e -> updateQuantity(item, item.getQuantity() - 1));

        Button plus = new Button("+");
        plus.addClickListener(e -> updateQuantity(item, item.getQuantity() + 1));

        Button remove = new Button("Remove");
        remove.addClickListener(e -> removeItem(item));

        actions.add(minus, plus, remove);
        return actions;
    }

    private void updateQuantity(CartItem item, int newQty) {
        User user = getLoggedUser();

        if (user != null) {
            shoppingCartService.updateQuantity(user, item.getProduct().getId(), newQty);
        } else {
            Cart sessionCart = getSessionCart();
            sessionCart.updateQuantity(item.getProduct().getId(), newQty);
        }

        refresh();
    }

    private void removeItem(CartItem item) {
        User user = getLoggedUser();

        if (user != null) {
            shoppingCartService.removeProduct(user, item.getProduct().getId());
        } else {
            Cart sessionCart = getSessionCart();
            sessionCart.removeProduct(item.getProduct().getId());
        }

        refresh();
    }

    private void refresh() {
        User user = getLoggedUser();

        if (user != null) {
            ShoppingCart dbCart = shoppingCartService.getOrCreateCart(user);

            List<CartItem> items = dbCart.getItems()
                    .stream()
                    .map(this::toCartItem)
                    .toList();

            grid.setItems(items);

            double total = items.stream()
                    .mapToDouble(CartItem::getTotalPrice)
                    .sum();

            totalLabel.setText("Total: " + total);

        } else {
            //Cart sessionCart = getSessionCart();
        	Cart sessionCart = getOrCreateSessionCart();
            grid.setItems(sessionCart.getItems().values());
            totalLabel.setText("Total: " + sessionCart.getTotal());
        }
    }

    private User getLoggedUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof ShopmeUserDetails details) {
            return details.getUser();
        }
        return null;
    }

    private Cart getSessionCart() {
        return VaadinSession.getCurrent().getAttribute(Cart.class);
    }

    private CartItem toCartItem(ShoppingCartItem item) {
        CartItem ci = new CartItem(item.getProduct());
        ci.setQuantity(item.getQuantity());
        return ci;
    }
    
    private Cart getOrCreateSessionCart() {
        Cart sessionCart = VaadinSession.getCurrent().getAttribute(Cart.class);
        if (sessionCart == null) {
            sessionCart = new Cart();
            VaadinSession.getCurrent().setAttribute(Cart.class, sessionCart);
        }
        return sessionCart;
    }
    
}

