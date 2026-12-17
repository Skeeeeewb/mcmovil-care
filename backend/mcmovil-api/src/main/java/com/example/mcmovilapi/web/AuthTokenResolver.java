package com.example.mcmovilapi.web;

import jakarta.servlet.http.HttpServletRequest;

public final class AuthTokenResolver {

    private AuthTokenResolver() {
    }

    public static String extraerToken(HttpServletRequest request) {
        String auth = request.getHeader("Authorization");
        if (auth != null && auth.startsWith("Bearer ")) {
            return auth.substring(7).trim();
        }
        return null;
    }
}
