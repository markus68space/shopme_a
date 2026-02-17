package org.mea.shopme.admin.views;

import com.vaadin.flow.component.login.LoginForm;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@Route("login")
@PageTitle("login")
public class LoginView extends VerticalLayout {

	public LoginView() {
		LoginForm loginForm = new LoginForm();
		loginForm.setAction("login");
		add(loginForm);
	}
}
