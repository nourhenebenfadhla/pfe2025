package com.example.pfe2.service;

import com.example.pfe2.dto.LoginUserDto;
import com.example.pfe2.dto.RegisterUserDto;
import com.example.pfe2.dto.VerifyUserDto;
import com.example.pfe2.entity.Direction;
import com.example.pfe2.entity.Role;
import com.example.pfe2.entity.User;
import com.example.pfe2.repository.DirectionRepository;
import com.example.pfe2.repository.RoleRepository;
import com.example.pfe2.repository.UserRepository;
import jakarta.mail.MessagingException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Optional;
import java.util.Random;
import java.util.Set;

@Service
public class AuthenticationService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final DirectionRepository directionRepository;
    private final EmailService emailService;
    private final RoleRepository roleRepository;
    public AuthenticationService(RoleRepository roleRepository,
                                 UserRepository userRepository,
                                 DirectionRepository directionRepository,
                                 PasswordEncoder passwordEncoder,
                                 EmailService emailService) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
        this.roleRepository = roleRepository;
        this.directionRepository=directionRepository;
    }

    // Méthode pour inscrire un utilisateur
    public String signup(RegisterUserDto input) {
        // Normaliser le nom du rôle
        String rawRoleName = input.getRole().toUpperCase().replace("-", "_");
        final String selectedRoleName = rawRoleName.startsWith("ROLE_") ? rawRoleName : "ROLE_" + rawRoleName;

        // Vérifier que le rôle existe dans la base de données
        Role selectedRole = roleRepository.findByName(selectedRoleName)
                .orElseThrow(() -> new RuntimeException("Role not found: " + selectedRoleName));
        // ⬇️ AJOUTE ICI la récupération de la direction
        Direction direction = directionRepository.findById(input.getDirectionId())
                .orElseThrow(() -> new RuntimeException("Direction introuvable"));
        // Ajouter le rôle à l'ensemble des rôles
        Set<Role> roles = new HashSet<>();
        roles.add(selectedRole);

        // Créer l'utilisateur avec le rôle sélectionné
        User user = new User(
                input.getUsername(),
                input.getEmail(),
                passwordEncoder.encode(input.getPassword()),
                roles,
                false,
                generateVerificationCode(),
                LocalDateTime.now().plusMinutes(15),
                input.getGrade()
        );

        // Envoyer le code de vérification par email
        sendVerificationCode(user);

        // Sauver l'utilisateur dans la base de données
        userRepository.save(user);

        // Retourner la redirection vers la page de vérification
        return "redirect:/verify-code";
    }


    // Méthode pour authentifier un utilisateur
    public User authenticate(LoginUserDto loginRequestDto) {
        User user = userRepository.findByUsername(loginRequestDto.getUsername())
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        // 🔐 Empêche les utilisateurs non activés de se connecter
        if (!user.isEnabled()) {
            throw new RuntimeException("Votre compte n'est pas encore activé. Veuillez vérifier votre email.");
        }

        // ✔️ Vérifie le mot de passe encodé
        if (passwordEncoder.matches(loginRequestDto.getPassword(), user.getPassword())) {
            return user;
        }

        throw new RuntimeException("Mot de passe incorrect");
    }


    // Méthode pour vérifier un utilisateur après avoir saisi le code
    public boolean verifyUser(VerifyUserDto verifyUserDto) {
        Optional<User> user = userRepository.findByEmail(verifyUserDto.getEmail());
        if (user.isPresent() && user.get().getVerificationCode().equals(verifyUserDto.getVerificationCode())) {
            user.get().setEnabled(true);
            userRepository.save(user.get());
            return true;
        }
        return false;
    }



    // Générer un code de vérification aléatoire
    public String generateVerificationCode() {
        Random random = new Random();
        return String.valueOf(100000 + random.nextInt(900000));
    }

    // Méthode pour envoyer le code de vérification par email
    private void sendVerificationCode(User user) {
        String htmlMessage = """
                    <html>
                        <body style="font-family: Arial, sans-serif; line-height: 1.6;">
                            <div style="border: 1px solid #ccc; padding: 20px; max-width: 600px; margin: auto;">
                                <div style="text-align: center;">
                                   <img src="https://i.postimg.cc/VLsJ53w2/logo.jpg" alt="ONPF Logo" style="max-height: 80px;" />
                                                
                                    <h2 style="color: #2c3e50;">Vérification de votre compte</h2>
                                </div>
                                <p>Bonjour,</p>
                                <p>Nous avons bien reçu votre demande de création de compte au sein de l'Office National de la Propriété Foncière (ONPF).</p>
                                <p>Voici votre code de vérification :</p>
                                <div style="text-align: center; font-size: 24px; font-weight: bold; margin: 20px 0; color: #2980b9;">
                                    %s
                                </div>
                                <p>Veuillez saisir ce code dans l'application pour finaliser la vérification de votre adresse e-mail.</p>
                                <p>Si vous n'êtes pas à l'origine de cette demande, veuillez ignorer ce message.</p>
                                <br />
                                <p>Cordialement,</p>
                                <p><strong>ONPF - Office National de la Propriété Foncière</strong></p>
                                <p>Email : contact@onpf.tn | Téléphone : +216 71 123 456</p>
                                <hr />
                                <p style="font-size: 12px; color: gray;">Ce message a été généré automatiquement, merci de ne pas y répondre.</p>
                            </div>
                        </body>
                    </html>
                """.formatted(user.getVerificationCode());

        emailService.sendVerificationCode(user.getEmail(), "Vérification de votre compte ONPF", htmlMessage);
    }

}
