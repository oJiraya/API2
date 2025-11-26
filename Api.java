package com.api.demo.controller;

import com.api.demo.dto.Login;
import com.api.demo.model.User;
import com.api.demo.repo.UserRepo;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

@RestController
@RequestMapping("/api")
public class Api {

    private final UserRepo repo;

    public Api(UserRepo repo) {
        this.repo = repo;
    }

    @PostMapping("/cadastro")
    public ResponseEntity<?> cadastro(@RequestBody User user) {
        if (repo.existsByUser(user.getUser())) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body("Usuário já existe.");
        }

        User u = repo.save(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(u);
    }

    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody Login login, HttpSession session) {
        Optional<User> u = repo.findByUserAndPass(login.getUser(), login.getPass());

        if (u.isEmpty()) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("Dados inválidos.");
        }

        session.setAttribute("uid", u.get().getId());
        session.setAttribute("time", Instant.now());
        session.setMaxInactiveInterval(60);

        return ResponseEntity.ok("Login ok. Sessão válida por 1 minuto.");
    }

    @GetMapping("/acesso")
    public ResponseEntity<String> acesso(HttpSession session) {
        Object uid = session.getAttribute("uid");
        Object time = session.getAttribute("time");

        if (uid == null || time == null) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("Você não está logado.");
        }

        Instant inicio = (Instant) time;
        long segundos = Duration.between(inicio, Instant.now()).getSeconds();

        if (segundos > 60) {
            session.invalidate();
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("Sessão expirada. Faça login novamente.");
        }

        return ResponseEntity.ok("Acesso garantido!");
    }
}
