package com.example.pfe2.controller;

import com.example.pfe2.dto.LoginUserDto;
import com.example.pfe2.dto.RegisterUserDto;
import com.example.pfe2.dto.VerifyUserDto;
import com.example.pfe2.entity.User;
import com.example.pfe2.repository.DirectionRepository;
import com.example.pfe2.repository.RoleRepository;
import com.example.pfe2.repository.UserRepository;
import com.example.pfe2.service.AuthenticationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Controller
public class AuthController {

    private final AuthenticationService authenticationService;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final DirectionRepository directionRepository;

    private static final Map<String, String> roleRedirectMap = new HashMap<>();

    static {
        roleRedirectMap.put("ROLE_ADMINSTRATEUR_PKI", "/admin-pki/dashboard");
        roleRedirectMap.put("ROLE_ADMIN", "/admin/dashboard");
        roleRedirectMap.put("ROLE_RH", "/rh/dashboard");
        roleRedirectMap.put("ROLE_REDACTEUR", "/redacteur/dashboard");
        roleRedirectMap.put("ROLE_COLLATEUR", "/collateur/dashboard");
        roleRedirectMap.put("ROLE_VERIFICATEUR", "/verificateur/dashboard");
        roleRedirectMap.put("ROLE_SUPER_VERIFICATEUR", "/super-verificateur/dashboard");
        roleRedirectMap.put("ROLE_DIRECTEUR_REGIONAL", "/directeur/dashboard");
    }

    public AuthController(AuthenticationService authenticationService, UserRepository userRepository, RoleRepository roleRepository,DirectionRepository directionRepository) {
        this.authenticationService = authenticationService;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.directionRepository = directionRepository;
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("user", new RegisterUserDto());
        model.addAttribute("directions", directionRepository.findAll());  // ✅ Ajoute les directions ici
        return "register";
    }


    @PostMapping("/register")
    public String register(@ModelAttribute RegisterUserDto userDto) {
        try {
            authenticationService.signup(userDto);
            return "redirect:/verify-code";
        } catch (Exception e) {
            String encodedError = URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8);
            return "redirect:/register?error=" + encodedError;
        }
    }


    @GetMapping("/verify-code")
    public String verifyForm() {
        return "verify-code";
    }

    @PostMapping("/verify")
    public String verifyUser(@ModelAttribute VerifyUserDto verifyUserDto, Model model) {
        boolean verified = authenticationService.verifyUser(verifyUserDto);
        if (verified) {
            model.addAttribute("message", "Compte vérifié avec succès ! Connectez-vous.");
            return "redirect:/login";
        } else {
            model.addAttribute("error", "Code incorrect. Réessayez.");
            return "verify-code";
        }
    }

    @GetMapping("/login")
    public String loginForm() {
        return "login";
    }

    @PostMapping("/login")
    public String login(@ModelAttribute LoginUserDto loginRequestDto, Model model) {
        try {
            User user = authenticationService.authenticate(loginRequestDto);

            if (user != null) {
                System.out.println("Roles de l'utilisateur récupérés : " +
                        user.getRoles().stream()
                                .map(role -> role.getName())
                                .reduce((a, b) -> a + ", " + b).orElse("Aucun"));

                Optional<String> redirectPath = user.getRoles().stream()
                        .map(role -> roleRedirectMap.get(role.getName()))
                        .filter(path -> path != null)
                        .findFirst();

                return redirectPath.map(path -> {
                    System.out.println("Redirection vers : " + path);
                    return "redirect:" + path;
                }).orElse("redirect:/user/dashboard");
            } else {
                model.addAttribute("error", "Nom d'utilisateur ou mot de passe incorrect.");
                return "login";
            }
        } catch (Exception e) {
            model.addAttribute("error", "Erreur d'authentification : " + e.getMessage());
            return "login";
        }
    }
}
