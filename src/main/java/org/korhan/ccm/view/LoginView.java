package org.korhan.ccm.view;

import org.korhan.ccm.api.CcmApiClient;
import org.korhan.ccm.session.SessionUtils;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.springframework.web.client.RestClientResponseException;

@Route("login")
@PageTitle("Login | CCM")
public class LoginView extends VerticalLayout implements BeforeEnterObserver {
    private final CcmApiClient apiClient;

    public LoginView(CcmApiClient apiClient) {
        this.apiClient = apiClient;

        setSizeFull();
        setJustifyContentMode(JustifyContentMode.CENTER);
        setDefaultHorizontalComponentAlignment(Alignment.CENTER);

        H2 title = new H2("CCM Access");

        TextField username = new TextField("Username");
        username.setWidth("300px");

        PasswordField password = new PasswordField("Password");
        password.setWidth("300px");

        Button login = new Button("Sign in", event -> attemptLogin(username.getValue(), password.getValue()));
        login.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        add(title, username, password, login);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (SessionUtils.isAuthenticated()) {
            event.forwardTo(CasesView.class);
        }
    }

    private void attemptLogin(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            Notification.show("Enter username and password");
            return;
        }

        SessionUtils.setCredentials(username.trim(), password);
        try {
            apiClient.getCases(null, null, null, null, null, null, null);
            getUI().ifPresent(ui -> ui.navigate(CasesView.class));
        } catch (RestClientResponseException ex) {
            SessionUtils.clear();
            Notification.show("Login failed: " + ex.getRawStatusCode());
        } catch (Exception ex) {
            SessionUtils.clear();
            Notification.show("Login failed");
        }
    }
}
