package org.korhan.ccm.session;

import com.vaadin.flow.server.VaadinSession;

import java.util.Optional;

public final class SessionUtils {
    private static final String CREDENTIALS_KEY = SessionCredentials.class.getName();

    private SessionUtils() {
    }

    public static void setCredentials(String username, String password) {
        VaadinSession.getCurrent().setAttribute(CREDENTIALS_KEY, new SessionCredentials(username, password));
    }

    public static Optional<SessionCredentials> getCredentials() {
        Object value = VaadinSession.getCurrent().getAttribute(CREDENTIALS_KEY);
        if (value instanceof SessionCredentials credentials) {
            return Optional.of(credentials);
        }
        return Optional.empty();
    }

    public static boolean isAuthenticated() {
        return getCredentials().isPresent();
    }

    public static void clear() {
        VaadinSession.getCurrent().setAttribute(CREDENTIALS_KEY, null);
    }
}
