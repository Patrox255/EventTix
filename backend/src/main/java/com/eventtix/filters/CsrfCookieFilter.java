package com.eventtix.filters;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class CsrfCookieFilter extends OncePerRequestFilter {
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
//        CsrfToken csrfToken = (CsrfToken) request.getAttribute(CsrfToken.class.getName());
//
//        if (csrfToken != null && csrfToken.getHeaderName() != null) {
//            response.setHeader(csrfToken.getHeaderName(), csrfToken.getToken());
//        }
//
//        filterChain.doFilter(request, response);

        // WYMAGANE: To wymusza na Springu wygenerowanie/odczytanie tokena i zapisanie go w Cookie
        CsrfToken csrfToken = (CsrfToken) request.getAttribute(CsrfToken.class.getName());
        if (csrfToken != null) {
            // Sam fakt wywołania .getToken() sprawia, że Spring wysyła ciastko
            csrfToken.getToken();
        }

        filterChain.doFilter(request, response);
    }
}
