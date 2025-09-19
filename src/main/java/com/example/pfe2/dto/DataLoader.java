package com.example.pfe2.dto;

import com.example.pfe2.entity.Role;
import com.example.pfe2.entity.User;
import com.example.pfe2.repository.UserRepository;
import com.example.pfe2.repository.RoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataLoader implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Création des rôles s'ils n'existent pas
        createRoleIfNotExists(Role.ROLE_ADMINSTRATEUR_PKI);
        createRoleIfNotExists(Role.ROLE_VERIFICATEUR);
        createRoleIfNotExists(Role.ROLE_SUPER_VERIFICATEUR);
        createRoleIfNotExists(Role.ROLE_REDACTEUR);
        createRoleIfNotExists(Role.ROLE_COLLATEUR);
        createRoleIfNotExists(Role.ROLE_RH);
        createRoleIfNotExists(Role.ROLE_ADMIN);
        createRoleIfNotExists(Role.ROLE_DIRECTEUR_REGIONAL);


        // Création de l'utilisateur admin s'il n'existe pas
        if (userRepository.findByUsername("admin").isEmpty()) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setEmail("admin@example.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setEnabled(true);

            // Utilisation de findByName() pour obtenir le rôle géré
            Role adminRole = roleRepository.findByName(Role.ROLE_ADMIN)
                    .orElseThrow(() -> new RuntimeException("Role not found"));
            admin.getRoles().add(adminRole);

            // Persister l'utilisateur admin
            userRepository.save(admin);
        }

        // Création de l'utilisateur RH s'il n'existe pas
        if (userRepository.findByUsername("rh").isEmpty()) {
            User rhUser = new User();
            rhUser.setUsername("rh");
            rhUser.setEmail("rh@example.com");
            rhUser.setPassword(passwordEncoder.encode("rh123"));
            rhUser.setEnabled(true);

            // Utilisation de findByName() pour obtenir le rôle géré
            Role rhRole = roleRepository.findByName(Role.ROLE_RH)
                    .orElseThrow(() -> new RuntimeException("Role not found"));
            rhUser.getRoles().add(rhRole);

            // Persister l'utilisateur RH
            userRepository.save(rhUser);
        }
    }

    // Méthode pour créer des rôles s'ils n'existent pas
    private void createRoleIfNotExists(String roleName) {
        Role role = roleRepository.findByName(roleName).orElse(null);
        if (role == null) {
            // Assurez-vous que le rôle est bien géré en le persistant après la création
            role = new Role(roleName);
            roleRepository.save(role);
        }
    }
}
