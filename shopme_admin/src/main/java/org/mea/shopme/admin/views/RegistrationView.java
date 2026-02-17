package org.mea.shopme.admin.views;

import org.mea.shopme.core.user.RegistrationService;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

@AnonymousAllowed
@Route( value = "registration" , layout = MainLayoutA.class )
@PageTitle( "registration")
public class RegistrationView extends VerticalLayout {
	
	public RegistrationView(
			RegistrationService registrationService ) {
		
		setAlignItems(Alignment.CENTER);
		
		H3 title = new H3("Create your account");
		
		TextField emailTF = new TextField("Email");
		emailTF.setRequired(true);
		
		PasswordField passwordPF = new PasswordField("Password");
		passwordPF.setRequired(true);
		
		TextField firstNameTF = new TextField("Firstname");
		TextField lastNameTF = new TextField("LastName");
		
		Button registerButton = new Button("Register");
		registerButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
		
		registerButton.addClickListener(event -> {
			try {
				
				registrationService.register( 
						emailTF.getValue(), 
						passwordPF.getValue(), 
						firstNameTF.getValue(), 
						lastNameTF.getValue()
				);
				

			} catch (IllegalArgumentException ex) {
				Notification.show(ex.getMessage(), 5000, Notification.Position.MIDDLE);
			} catch (Exception ex) {
				Notification.show("Registration failed", 5000, Notification.Position.MIDDLE);
			}
		});
		
		add( title , emailTF , passwordPF , firstNameTF , lastNameTF , registerButton );
		
	}
	
}
