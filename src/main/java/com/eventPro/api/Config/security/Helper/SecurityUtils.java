package com.eventPro.api.Config.security.Helper;

public final class SecurityUtils {
    private SecurityUtils() {}

    public static String getCurrentKeycloakId() {
        return CurrentUser.get().getKeycloakId();
    }
}