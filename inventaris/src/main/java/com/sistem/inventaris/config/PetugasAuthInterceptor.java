package com.sistem.inventaris.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class PetugasAuthInterceptor implements HandlerInterceptor {

    public static final String SESSION_ID = "PETUGAS_LOGIN_ID";
    public static final String SESSION_NAMA = "PETUGAS_LOGIN_NAMA";

    @Override
    public boolean preHandle(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler) throws Exception {

        if (request.getSession(false) != null
                && request.getSession(false).getAttribute(SESSION_ID) != null) {
            return true;
        }

        response.sendRedirect(request.getContextPath() + "/petugas/login");
        return false;
    }
}
