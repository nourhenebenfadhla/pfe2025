package com.example.pfe2.service;



import com.example.pfe2.entity.Employee;
import com.example.pfe2.entity.Role;
import com.example.pfe2.entity.User;
import com.example.pfe2.repository.EmployeeRepository;
import com.example.pfe2.repository.RoleRepository;
import com.example.pfe2.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Set;



@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;  // Repository pour les utilisateurs

    @Autowired
    private RoleRepository roleRepository;  // Repository pour les rôles

    @Autowired
    private EmployeeRepository employeeRepository; // Repository pour les employés
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }
    public List<User> getAllUsersExcludingAdminRh() {
        List<String> excludedRoles = Arrays.asList("ROLE_ADMIN","ROLE_RH");
        return userRepository.findAllExcludingRoles(excludedRoles);
    }

    @Transactional
    public void registerUser(User user) {
        // Sauvegarder les rôles associés si ce n'est pas déjà fait
        saveRoleIfNeeded(user.getRoles());

        // Sauvegarder l'utilisateur
        userRepository.save(user);
    }
    // Récupérer la liste des utilisateurs
    public void createUserFromEmployee(Employee employee, String rawPassword) {
        User user = new User();
        user.setUsername(employee.getEmail());  // Utiliser l'email de l'employé comme nom d'utilisateur
        user.setPassword(passwordEncoder.encode(rawPassword));  // Encoder le mot de passe
        user.setEnabled(true);  // L'utilisateur est activé par défaut

        // Chercher le rôle ROLE_EMPLOYE dans la base de données
        Role role = roleRepository.findByName("ROLE_EMPLOYE")
                .orElseThrow(() -> new RuntimeException("Rôle 'ROLE_EMPLOYE' non trouvé"));

        // Ajouter le rôle à l'utilisateur
        user.getRoles().add(role);

        // Sauvegarder l'utilisateur
        userRepository.save(user);
    }



    public void activateUser(Long id) {
        User user = userRepository.findById(id).orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
        user.setEnabled(true);
        userRepository.save(user);
    }

    public void deactivateUser(Long id) {
        User user = userRepository.findById(id).orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
        user.setEnabled(false);
        userRepository.save(user);
    }
    public void save(User user) {
        userRepository.save(user);
    }
    private void saveRoleIfNeeded(Set<Role> roles) {
        // Parcourir tous les rôles et vérifier s'ils sont déjà persistants
        for (Role role : roles) {
            if (role.getId() == null) {
                // Sauvegarder le rôle s'il n'a pas encore d'ID (donc il est nouveau)
                roleRepository.save(role);
            }
        }
    }
    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll(); // Récupère tous les employés
    }

    public void activateEmployee(Long id) {
        Employee employee = employeeRepository.findById(id).orElseThrow(() -> new RuntimeException("Employé non trouvé"));
        employee.setEnabled(true); // Active l'employé
        employeeRepository.save(employee);
    }

    public void deactivateEmployee(Long id) {
        Employee employee = employeeRepository.findById(id).orElseThrow(() -> new RuntimeException("Employé non trouvé"));
        employee.setEnabled(false); // Désactive l'employé
        employeeRepository.save(employee);
    }
    // Récupérer l'email de l'utilisateur connecté
    public String getCurrentUserEmail() {
        // Récupère l'utilisateur actuellement authentifié
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        if (principal instanceof UserDetails) {
            UserDetails userDetails = (UserDetails) principal;
            return userDetails.getUsername();  // Renvoie l'email ici (supposé que le username soit l'email)
        }
        return null;
    }
    // Méthode pour obtenir l'email de l'utilisateur authentifié
    public String getEmailByUsername(String username) {
        // Recherche de l'utilisateur par son nom d'utilisateur
        Optional<User> optionalUser = userRepository.findByUsername(username);

        // Vérifier si l'Optional contient un utilisateur
        if (optionalUser.isPresent()) {
            User user = optionalUser.get();  // Récupérer l'utilisateur de l'Optional
            return user.getEmail();  // Retourner l'email de l'utilisateur
        }
        return null;  // Retourner null si l'utilisateur n'est pas trouvé
    }

}




