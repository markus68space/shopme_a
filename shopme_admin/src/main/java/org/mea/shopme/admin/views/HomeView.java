package org.mea.shopme.admin.views;

import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

import jakarta.annotation.security.PermitAll;

@Route(value = "", layout = MainLayoutA.class)
@AnonymousAllowed
@PermitAll
@PageTitle("shopme")
public class HomeView extends VerticalLayout {

	private static final long serialVersionUID = -8978649713292734143L;

	public HomeView() {
			
			add(new H3("Welcome to shopme"));

	}
	
}
