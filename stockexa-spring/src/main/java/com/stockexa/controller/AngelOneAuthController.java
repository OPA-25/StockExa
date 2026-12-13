package com.stockexa.controller;



import com.stockexa.entity.AngelOneSession;
import com.stockexa.service.AngelOneAuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/angelone")
@CrossOrigin(origins = "http://localhost:3000")
public class AngelOneAuthController {

    private final AngelOneAuthService authService;

    public AngelOneAuthController(AngelOneAuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<AngelOneSession> login() {
        return ResponseEntity.ok(authService.login());
    }

    @GetMapping("/status")
    public ResponseEntity<AngelOneSession> status() {
        AngelOneSession session = authService.getCurrentSession();
        return session != null ? ResponseEntity.ok(session) : ResponseEntity.notFound().build();
    }
}
