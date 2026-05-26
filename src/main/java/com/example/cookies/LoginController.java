package com.example.cookies;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class LoginController {

    // LOGIN
    @GetMapping("/login")
    public String login(
            @RequestParam String usuario,
            HttpServletResponse response) {

        // Generar token
        String token = JWTUtil.generateToken(usuario);

        // Crear cookie con token
        Cookie cookie = new Cookie("jwt", token);

        cookie.setHttpOnly(true);
        cookie.setPath("/");
        cookie.setMaxAge(60 * 60);

        response.addCookie(cookie);

        return "JWT generado para: " + usuario;
    }

    // PERFIL
    @GetMapping("/perfil")
    public String perfil(HttpServletRequest request) {

        Cookie[] cookies = request.getCookies();

        if (cookies != null) {

            for (Cookie cookie : cookies) {

                if (cookie.getName().equals("jwt")) {

                    String token = cookie.getValue();

                    if (JWTUtil.validateToken(token)) {

                        String usuario = JWTUtil.extractUsername(token);

                        return "Bienvenido " + usuario;
                    }
                }
            }
        }

        return "Token invalido o inexistente";
    }

    // LOGOUT
    @GetMapping("/logout")
    public String logout(HttpServletResponse response) {

        Cookie cookie = new Cookie("jwt", null);

        cookie.setMaxAge(0);
        cookie.setPath("/");

        response.addCookie(cookie);

        return "Sesion cerrada";
    }
}