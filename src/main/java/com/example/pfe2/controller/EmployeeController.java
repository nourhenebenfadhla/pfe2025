package com.example.pfe2.controller;

import com.example.pfe2.entity.Direction;
import com.example.pfe2.entity.Employee;
import com.example.pfe2.entity.Role;
import com.example.pfe2.entity.User;
import com.example.pfe2.service.DirectionService;
import com.example.pfe2.service.EmployeeService;
import com.example.pfe2.service.RoleService;
import com.example.pfe2.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Controller
@RequestMapping("/rh/employees")
public class EmployeeController {

    private final EmployeeService employeeService;
    private final DirectionService directionService;
    private final RoleService roleService;
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public EmployeeController(EmployeeService employeeService, DirectionService directionService,
                              RoleService roleService, UserService userService, PasswordEncoder passwordEncoder) {
        this.employeeService = employeeService;
        this.directionService = directionService;
        this.roleService = roleService;
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
    }

    @PreAuthorize("hasAnyRole('RH', 'ADMIN')")
    @GetMapping("/list")
    public String listEmployees(Model model) {
        List<Employee> employees = employeeService.getAllEmployees();
        employees.sort((e1, e2) -> Long.compare(e1.getId(), e2.getId()));
        model.addAttribute("employees", employees);
        return "rh/employees-list";
    }

    @PreAuthorize("hasAnyRole('RH', 'ADMIN')")
    @GetMapping("/{id}")
    public String getEmployeeById(@PathVariable Long id, Model model) {
        Employee employee = employeeService.getEmployeeById(id);
        model.addAttribute("employee", employee);
        return "rh/employee-details";
    }

    @PreAuthorize("hasAnyRole('RH', 'ADMIN')")
    @GetMapping("/add")
    public String showAddEmployeeForm(Model model) {
        model.addAttribute("employee", new Employee());
        model.addAttribute("password", "");
        model.addAttribute("directions", directionService.getAllDirections());
        return "rh/add-employee";
    }

    @PreAuthorize("hasAnyRole('RH', 'ADMIN')")
    @PostMapping("/add")
    public String addEmployee(@ModelAttribute Employee employee, @RequestParam String password,
                              @RequestParam String confirmPassword, @RequestParam String grade) {
        // Vérifier si les mots de passe sont identiques
        if (!password.equals(confirmPassword)) {
            return "redirect:/rh/employees/add?error=Passwords do not match";
        }

        // Créer le rôle correspondant basé sur le grade
        Role role = roleService.findByName(grade);
        Set<Role> roles = new HashSet<>();
        roles.add(role);

        // Crypter le mot de passe de l'employé
        String encryptedPassword = passwordEncoder.encode(password);

        // Assigner le mot de passe crypté et les rôles à l'employé
        employee.setPassword(encryptedPassword);
        employee.setRoles(roles);

        // Ajouter la direction à l'employé
        Direction direction = directionService.getDirectionById(employee.getDirection().getId());
        employee.setDirection(direction);

        // Sauvegarder l'employé dans la base de données
        employeeService.save(employee);

        // Créer un utilisateur dans la table User pour la connexion
        User newUser = new User();
        newUser.setUsername(employee.getUsername());  // Utiliser l'email comme identifiant
        newUser.setPassword(encryptedPassword);    // Le même mot de passe crypté
        newUser.setEmail(employee.getEmail());
        newUser.setRoles(roles);                   // Assigner le rôle
        userService.save(newUser);  // Enregistrer l'utilisateur dans la base de données

        // Rediriger vers la liste des employés
        return "redirect:/rh/employees/list";
    }

    @PreAuthorize("hasAnyRole('RH', 'ADMIN')")
    @GetMapping("/delete/{id}")
    public String deleteEmployee(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            employeeService.deleteEmployee(id);
            redirectAttributes.addFlashAttribute("success", "Employé supprimé avec succès !");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur lors de la suppression de l'employé !");
        }
        return "redirect:/rh/employees/list";
    }

    @PreAuthorize("hasAnyRole('RH', 'ADMIN')")
    @GetMapping("/edit/{id}")
    public String showEditEmployeeForm(@PathVariable Long id, Model model) {
        Employee employee = employeeService.getEmployeeById(id);
        if (employee != null) {
            model.addAttribute("employee", employee);
            List<Direction> directions = directionService.getAllDirections();
            model.addAttribute("directions", directions);
            return "rh/edit-employee";
        } else {
            return "redirect:/rh/employees/list";
        }
    }

    @PreAuthorize("hasAnyRole('RH', 'ADMIN')")
    @PostMapping("/edit/{id}")
    public String editEmployee(@PathVariable Long id, @ModelAttribute("employee") Employee employee,
                               RedirectAttributes redirectAttributes) {
        try {
            employee.setId(id); // Assurer que l'ID de l'employé est conservé lors de l'édition
            employeeService.updateEmployee(employee); // Sauvegarder les modifications
            redirectAttributes.addFlashAttribute("success", "Employé modifié avec succès !");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur lors de la modification de l'employé !");
        }
        return "redirect:/rh/employees/list";
    }
}
