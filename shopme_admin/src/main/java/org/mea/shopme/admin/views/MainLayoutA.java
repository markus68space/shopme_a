package org.mea.shopme.admin.views;

import org.mea.shopme.core.cart.Cart;
import org.mea.shopme.core.cart.ShoppingCartService;
import org.mea.shopme.core.user.ShopmeUserDetails;
import org.mea.shopme.core.user.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Footer;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Header;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.router.AfterNavigationEvent;
import com.vaadin.flow.router.AfterNavigationObserver;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.flow.spring.annotation.SpringComponent;
import com.vaadin.flow.spring.annotation.UIScope;
import com.vaadin.flow.spring.security.AuthenticationContext;

import jakarta.annotation.security.PermitAll;


@AnonymousAllowed
@PermitAll
public class MainLayoutA extends AppLayout implements AfterNavigationObserver {
	
	private static final long serialVersionUID = 1215735722147157155L;

	private Span emailLabel = new Span("anonymous");
	
	@Autowired
	private AuthenticationContext authContext;
	
	@Autowired
	private ShoppingCartService	shoppingCartService;
	
	@Autowired
	private Cart cart;

	public MainLayoutA() {
	
		// header
		H3 title = new H3("Shopme");
		Anchor anchor = new Anchor("",title);
		anchor.getStyle().setColor("blue");
		Header header = new Header();
		header.add(anchor);
		
		// DEBUG
		Tabs menu = new Tabs(	
			new Tab( new RouterLink( "products" , ProductView.class ) ),
			new Tab( new RouterLink( "cart" , CartView.class ) ),
			new Tab( new RouterLink( "cartC" , CartViewC.class ) )
				);
		// DEBUG
		//addToNavbar(header, menu);
		
		Tabs sessionMenu = new Tabs(
				new Tab( new RouterLink( "registration" , RegistrationView.class ) ),
				new Tab( new RouterLink( "products" , ProductView.class ) ),
				new Tab( new RouterLink( "cart" , CartView.class ) )
				);
		
		Tabs persistenceMenu = new Tabs(	
				new Tab( new RouterLink( "products" , ProductView.class ) ),
				new Tab( new RouterLink( "cartC" , CartViewC.class ) ) 
				);
		
		Tabs adminPersistenceMenu = new Tabs(
				new Tab( new RouterLink( "products" , ProductView.class ) ),
				new Tab( new RouterLink( "cartC" , CartViewC.class ) ),
				new Tab( new RouterLink( "adminProductsA" , ProductListViewA.class ) )
				);
		
		// handle admin login
		if ( isAdminLoggedIn() ) {
			addToNavbar( header , adminPersistenceMenu );
		} else {
		// handle user login 
        if ( isUserLoggedIn() ) {
        	addToNavbar( header , persistenceMenu );
        } else {
        	addToNavbar( header , sessionMenu );
        }
		}
		
		// drawer side menu ( old view ) consume space
		/*
		VerticalLayout drawerContent = new VerticalLayout(); 
		drawerContent.setPadding(false); 
		drawerContent.setSpacing(false); 
		drawerContent.add( new RouterLink("Home", HomeView.class),
				new RouterLink("productsA", ProductViewA.class), 
				new RouterLink("cart", CartViewA.class) ); 
		addToDrawer(drawerContent);
		*/
		
		/*
		// SideNav consume space
		SideNav nav = new SideNav("Menu"); 
		nav.addItem(new SideNavItem("Home", HomeView.class)); 
		nav.addItem(new SideNavItem("productsA", ProductViewA.class)); 
		nav.addItem(new SideNavItem("cartA", CartViewA.class)); 
		addToDrawer(nav);
		*/
		
		// footer
		Footer footer = new Footer(new Span("© 2026 Shopme"));
		
		//addToFooter(footer);
		
		
		/* define MainLayout UI */
		// spacer
		Div spacer = new Div();
		spacer.getStyle().set("flex-grow", "1");
		// loginButton
		Button loginButton = new Button("login");
		loginButton.addClickListener(event -> {
			//UI.getCurrent().getPage().setLocation("/login");
			loginButton.getUI().ifPresent(ui -> 
				ui.navigate("login")
			);
		});
		// logoutButton
		Button logoutButton = new Button("logout");
		logoutButton.addClickListener(event -> {			
		// vaadin logout method
		authContext.logout();			
		});
		
		addToNavbar( spacer , new Span("Welcome ") , emailLabel , 
				loginButton , logoutButton );
	
		// Update AFTER navigation (when security context is ready) 
        UI.getCurrent().addAfterNavigationListener(e -> updateEmail(emailLabel));
	
        // handle user login 
        if ( isUserLoggedIn() ) {
        	loginButton.setVisible(false);
        	logoutButton.setVisible(true);
        } else {
        	loginButton.setVisible(true);
        	logoutButton.setVisible(false);
        }
        
	}
	
	public void updateEmail(Span emailLabel) {
		String email;
		
		email = SecurityContextHolder.getContext()
				.getAuthentication()
				.getName();
		
		emailLabel.setText(email);
	}
	
	
	public boolean isUserLoggedIn() {
	    var auth = SecurityContextHolder.getContext().getAuthentication();
	    return auth != null 
	            && auth.isAuthenticated() 
	            && !(auth.getPrincipal() instanceof String 
	                 && auth.getPrincipal().equals("anonymousUser"));
	}
	
	public boolean isAdminLoggedIn() {
	    var auth = SecurityContextHolder.getContext().getAuthentication();
	    
	    if ( auth == null || !auth.isAuthenticated() ) {
	    	return false;
	    }
	    
	    return auth.getAuthorities().stream()
	    	.anyMatch(a -> a.getAuthority().equals("ROLE_admin"));
	}
	
	// NOT TO use conflicts with spring-boot session 
	private Cart getOrCreateSessionCart() {
	    Cart sessionCart = VaadinSession.getCurrent().getAttribute(Cart.class);
	    if (sessionCart == null) {
	        sessionCart = new Cart();
	        VaadinSession.getCurrent().setAttribute(Cart.class, sessionCart);
	    }
	    return sessionCart;
	}
	
	@Override
	public void afterNavigation(AfterNavigationEvent event) {

		
	    // Always ensure session cart exists
	    //Cart sessionCart = getOrCreateSessionCart();
		// @SessionScope and @Autowired
		Cart sessionCart = cart;
		
		if ( sessionCart == null) throw new RuntimeException("afternavigation session Cart is null ");

	    // 1. Get authentication
	    Authentication authentication =
	            SecurityContextHolder.getContext().getAuthentication();

	    if (authentication == null || !authentication.isAuthenticated()) {
	        return; // user is anonymous → nothing to merge
	    }

	    // 2. Extract UserDetails
	    Object principal = authentication.getPrincipal();
	    if (!(principal instanceof ShopmeUserDetails details)) {
	        return;
	    }

	    // 3. Get JPA User
	    User user = details.getUser();
	    if (user == null) {
	        return;
	    }
	    
	    System.out.println("afternavigation sessionCart items count = " + sessionCart.getItems().size());

	    // 4. Merge session cart into DB cart
	    if (!sessionCart.getItems().isEmpty()) {
	        shoppingCartService.mergeCart(user, sessionCart);
	        System.out.println("afterNavigation merge done");
	    }

	    System.out.println("afterNavigation " + user.getEmail());
	    
		
	}


}


