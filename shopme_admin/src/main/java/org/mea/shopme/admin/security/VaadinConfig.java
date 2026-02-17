package org.mea.shopme.admin.security;

import org.springframework.context.annotation.Configuration;

import com.vaadin.flow.server.ServiceInitEvent;
import com.vaadin.flow.server.VaadinServiceInitListener;

@Configuration
public class VaadinConfig implements VaadinServiceInitListener {

    private final CartMergeBeforeEnterListener cartMergeListener;

    public VaadinConfig(CartMergeBeforeEnterListener cartMergeListener) {
        this.cartMergeListener = cartMergeListener;
    }

    @Override
    public void serviceInit(ServiceInitEvent event) {
    	System.out.println(">>> VaadinConfig: serviceInit called");
        event.getSource().addUIInitListener(uiEvent -> {
        	System.out.println(">>> VaadinConfig: UIInitListener added");
            uiEvent.getUI().addBeforeEnterListener(cartMergeListener);
        });
    }
}
