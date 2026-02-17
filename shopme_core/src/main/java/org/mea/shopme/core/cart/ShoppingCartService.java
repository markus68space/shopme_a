package org.mea.shopme.core.cart;

import org.mea.shopme.core.product.Product;
import org.mea.shopme.core.cart.ShoppingCart;
import org.mea.shopme.core.cart.ShoppingCartItem;
import org.mea.shopme.core.user.User;
import org.mea.shopme.core.product.ProductRepository;
import org.mea.shopme.core.cart.ShoppingCartItemRepository;
import org.mea.shopme.core.cart.ShoppingCartRepository;
import org.mea.shopme.core.cart.Cart;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.Optional;

@Service
public class ShoppingCartService {

    private final ShoppingCartRepository cartRepository;
    private final ShoppingCartItemRepository itemRepository;
    private final ProductRepository productRepository;

    public ShoppingCartService(
            ShoppingCartRepository cartRepository,
            ShoppingCartItemRepository itemRepository,
            ProductRepository productRepository
    ) {
        this.cartRepository = cartRepository;
        this.itemRepository = itemRepository;
        this.productRepository = productRepository;
    }

    /**
     * Load the user's cart or create a new one.
     */
    /*
    public ShoppingCart getOrCreateCart(User user) {
        Optional<ShoppingCart> existing = cartRepository.findByUser(user);

        if (existing.isPresent()) {
            return existing.get();
        }

        ShoppingCart cart = new ShoppingCart();
        cart.setUser(user);
        
        System.out.println("CART: existing? " + (existing != null));
 
        return cartRepository.save(cart);
    }
    */
    
    @Transactional(readOnly = true)
    public ShoppingCart getOrCreateCart(User user) {
        return cartRepository.findByUserWithItems(user)
                .orElseGet(() -> {
                    ShoppingCart cart = new ShoppingCart();
                    cart.setUser(user);
                    return cartRepository.save(cart);
                });
    }
        

    /**
     * Add a product to the cart or increase quantity if it already exists.
     */
    @Transactional
    public void addProduct(User user, Long productId, int quantity) {
        ShoppingCart cart = getOrCreateCart(user);

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));

        // Check if item already exists
        ShoppingCartItem existingItem = null;
        for (ShoppingCartItem item : cart.getItems()) {
            if (item.getProduct().getId().equals(productId)) {
                existingItem = item;
                break;
            }
        }

        if (existingItem != null) {
            existingItem.setQuantity(existingItem.getQuantity() + quantity);
            itemRepository.save(existingItem);
        } else {
            ShoppingCartItem newItem = new ShoppingCartItem();
            newItem.setCart(cart);
            newItem.setProduct(product);
            newItem.setQuantity(quantity);
            newItem.setUnitPrice(product.getPrice());

            cart.getItems().add(newItem);
            itemRepository.save(newItem);
        }
        
        System.out.println("ADD: product " + productId + " qty " + quantity);

    }

    /**
     * Update quantity of an item.
     */
    /*
    public void updateQuantity(User user, Long productId, int quantity) {
        ShoppingCart cart = getOrCreateCart(user);

        for (ShoppingCartItem item : cart.getItems()) {
            if (item.getProduct().getId().equals(productId)) {
                item.setQuantity(quantity);
                itemRepository.save(item);
                return;
            }
        }
    }
    */
    
    @Transactional
    public void updateQuantity(User user, Long productId, int quantity) {
        ShoppingCart cart = getOrCreateCart(user);

        for (ShoppingCartItem item : cart.getItems()) {
            if (item.getProduct().getId().equals(productId)) {
                if (quantity <= 0) {
                    cart.getItems().remove(item);
                } else {
                    item.setQuantity(quantity);
                }
                return;
            }
        }
    }


    /**
     * Remove an item from the cart.
     */
    /*
    public void removeProduct(User user, Long productId) {
        ShoppingCart cart = getOrCreateCart(user);

        ShoppingCartItem toRemove = null;

        for (ShoppingCartItem item : cart.getItems()) {
            if (item.getProduct().getId().equals(productId)) {
                toRemove = item;
                break;
            }
        }

        if (toRemove != null) {
            cart.getItems().remove(toRemove);
            itemRepository.delete(toRemove);
            cartRepository.save(cart);
        }
    }
    */
    
    @Transactional
    public void removeProduct(User user, Long productId) {
        ShoppingCart cart = getOrCreateCart(user);

        cart.getItems().removeIf(item ->
                item.getProduct().getId().equals(productId)
        );
    }

    /**
     * Clear all items from the cart.
     */
    @Transactional
    public void clearCart(User user) {
        ShoppingCart cart = getOrCreateCart(user);

        for (ShoppingCartItem item : cart.getItems()) {
            itemRepository.delete(item);
        }

        cart.getItems().clear();
        cartRepository.save(cart);
    }

    /**
     * Merge Cart ( session ) into persistent ShoppingCart after login.
     */
    @Transactional
    public void mergeCart(User user, Cart sessionCart) {
        if (sessionCart == null || sessionCart.getItems().isEmpty()) {
            return;
        }
        
        // Load or create persistent cart
        ShoppingCart shoppingCart = getOrCreateCart(user);
        
        // Loop through session items
        for (Map.Entry<Long, CartItem> entry : sessionCart.getItems().entrySet()) {
        	Long productId = entry.getKey();
        	CartItem sessionItem = entry.getValue();
        	int quantity = sessionItem.getQuantity();
        	// Reuse existing logic to add items to persistent cart
        	addProduct(user, productId, quantity);
        	
        }

        // Clear session cart after merge
        sessionCart.clear();
        
        System.out.println("MERGE: saving cart for user " + user.getEmail());

    }
}

