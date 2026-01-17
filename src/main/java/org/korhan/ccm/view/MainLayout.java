package org.korhan.ccm.view;

import org.korhan.ccm.session.SessionUtils;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.theme.lumo.LumoUtility;

public class MainLayout extends AppLayout {
    public MainLayout() {
        addToNavbar(buildHeader());
    }

    private HorizontalLayout buildHeader() {
        H1 title = new H1("CCM Case Desk");
        title.addClassNames(LumoUtility.FontSize.LARGE, LumoUtility.Margin.MEDIUM);

        RouterLink casesLink = new RouterLink("Cases", CasesView.class);

        Button logout = new Button("Logout", event -> {
            SessionUtils.clear();
            UI.getCurrent().navigate(LoginView.class);
        });
        logout.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        HorizontalLayout header = new HorizontalLayout(title, casesLink, logout);
        header.setDefaultVerticalComponentAlignment(VerticalLayout.Alignment.CENTER);
        header.setWidthFull();
        header.expand(title);
        return header;
    }
}
