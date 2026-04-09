package br.com.sipna.spring.controller;

import br.com.sipna.model.Usuario;
import br.com.sipna.service.UsuarioService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UsuarioService usuarioService = new UsuarioService();

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> body) {
        String username = body.getOrDefault("username", "").trim();
        String password = body.getOrDefault("password", "").trim();

        Usuario user = usuarioService.login(username, password);
        if (user == null) {
            throw new IllegalArgumentException("Usuário ou senha inválidos");
        }

        return Map.of(
                "nome", user.getUsername(),
                "usuario", user.getUsername(),
                "perfil", user.getPerfil().name().toLowerCase()
        );
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public Map<String, String> unauthorized(IllegalArgumentException ex) {
        return Map.of("erro", ex.getMessage());
    }
}
