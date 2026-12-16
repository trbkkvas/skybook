package com.skybook.config;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

import java.io.IOException;

public class RoleBasedAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) throws IOException, ServletException {

        String redirectUrl = "/";

        for (GrantedAuthority authority : authentication.getAuthorities()) {
            String role = authority.getAuthority();

            if (RoleConstants.AUTHORITY_ADMIN.equals(role)) {
                redirectUrl = "/admin";
                break;
            }

            if (RoleConstants.AUTHORITY_CONTENT_MANAGER.equals(role)) {
                redirectUrl = "/manager";
                break;
            }

            if (RoleConstants.AUTHORITY_USER.equals(role)) {
                redirectUrl = "/bookings/my";
                break;
            }
        }

        response.sendRedirect(redirectUrl);
    }
}
