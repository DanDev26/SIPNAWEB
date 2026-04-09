package br.com.sipna.spring.controller;

import br.com.sipna.model.Perfil;
import br.com.sipna.model.Usuario;
import br.com.sipna.service.UsuarioService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService = new UsuarioService();

    @GetMapping
    public List<Map<String, Object>> listar() {
        return usuarioService.listarUsuarios()
                .stream()
                .map(this::toPayload)
                .toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> criar(@RequestBody Map<String, String> body) {
        String username = body.getOrDefault("username", "").trim();
        String password = body.getOrDefault("password", "").trim();
        String perfil = body.getOrDefault("perfil", "").trim().toUpperCase();

        if (usuarioService.usuarioJaExiste(username)) {
            throw new IllegalStateException("Usuário já cadastrado");
        }

        usuarioService.cadastrarUsuario(username, password, Perfil.valueOf(perfil));
        Usuario created = usuarioService.login(username, password);
        return toPayload(created);
    }

    @DeleteMapping("/{username}")
    public Map<String, Object> remover(@PathVariable String username) {
        boolean removed = usuarioService.removerUsuario(username);
        if (!removed) {
            throw new IllegalArgumentException("Usuário não encontrado");
        }
        return Map.of("ok", true);
    }

    private Map<String, Object> toPayload(Usuario user) {
        return Map.of(
                "nome", user.getUsername(),
                "usuario", user.getUsername(),
                "perfil", user.getPerfil().name().toLowerCase()
        );
    }

    @ExceptionHandler(IllegalStateException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, String> conflict(IllegalStateException ex) {
        return Map.of("erro", ex.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> badRequest(IllegalArgumentException ex) {
        return Map.of("erro", ex.getMessage());
    }
}
