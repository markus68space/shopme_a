package org.mea.shopme.admin.security;

import org.mea.shopme.core.cart.Cart;
import org.mea.shopme.core.cart.ShoppingCartService;
import org.mea.shopme.core.user.ShopmeUserDetails;
import org.mea.shopme.core.user.User;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterListener;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.server.VaadinSession;

import jakarta.servlet.http.HttpSession;

import com.vaadin.flow.server.*;

@Component
public class CartMergeBeforeEnterListener implements BeforeEnterListener {

    private final ShoppingCartService shoppingCartService;

    public CartMergeBeforeEnterListener(ShoppingCartService shoppingCartService) {
        this.shoppingCartService = shoppingCartService;
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {

        VaadinSession vaadinSession = VaadinSession.getCurrent();
        HttpSession httpSession = ((VaadinServletRequest) VaadinRequest.getCurrent())
                .getHttpServletRequest()
                .getSession();

        // Only run once after login
        Boolean justLoggedIn = (Boolean) httpSession.getAttribute("justLoggedIn");
        if (justLoggedIn == null || !justLoggedIn) {
            return;
        }

        // Clear the flag
        httpSession.setAttribute("justLoggedIn", false);

        // Now authentication is available
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (!(auth.getPrincipal() instanceof ShopmeUserDetails details)) {
            return;
        }

        User user = details.getUser();

        Cart sessionCart = vaadinSession.getAttribute(Cart.class);

        if (sessionCart != null && !sessionCart.getItems().isEmpty()) {
            shoppingCartService.mergeCart(user, sessionCart);
            vaadinSession.setAttribute(Cart.class, null);
        }

        vaadinSession.setAttribute("cartMerged", true);
    }
}



