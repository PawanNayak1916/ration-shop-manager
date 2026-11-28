package com.rationshop.ration_shop_manager.controller;

import com.rationshop.ration_shop_manager.service.ShopkeeperService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class ShopkeeperController {
    private final ShopkeeperService shopkeeperService;
    private final SecurityContextRepository securityContextRepository;

    public ShopkeeperController(
            ShopkeeperService shopkeeperService,
            SecurityContextRepository securityContextRepository) {
        this.shopkeeperService = shopkeeperService;
        this.securityContextRepository = securityContextRepository;
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(
            @RequestBody LoginRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse) {
        if (request.username() == null || request.password() == null
                || !shopkeeperService.login(request.username().trim(), request.password())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Invalid username or password"));
        }

        if (httpRequest.getSession(false) != null) {
            httpRequest.changeSessionId();
        }

        var authentication = UsernamePasswordAuthenticationToken.authenticated(
                request.username().trim(), null,
                List.of(new SimpleGrantedAuthority("ROLE_SHOPKEEPER")));
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, httpRequest, httpResponse);

        return ResponseEntity.ok(Map.of("message", "Login successful"));
    }

    @GetMapping("/session")
    public ResponseEntity<Map<String, Boolean>> session() {
        return ResponseEntity.ok(Map.of("authenticated", true));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request) {
        SecurityContextHolder.clearContext();
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return ResponseEntity.noContent().build();
    }

    public record LoginRequest(String username, String password) { }
}
