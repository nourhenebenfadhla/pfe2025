package com.example.pfe2.controller;

import com.example.pfe2.entity.Employee;
import com.example.pfe2.entity.User;
import com.example.pfe2.service.EmployeeService;
import com.example.pfe2.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Comparator;
import java.util.List;

@Controller
@RequestMapping("/admin/comptes")
public class CompteController {

    private final UserService userService;
    private final EmployeeService employeeService;
    public CompteController(UserService userService ,EmployeeService employeeService) {
        this.userService = userService;
        this.employeeService=employeeService;
    }

    // Active un compte employé
    @GetMapping("/activate/employee/{id}")
    public String activateEmployee(@PathVariable Long id) {
        userService.activateEmployee(id); // Utilise UserService pour activer l'employé
        return "redirect:/admin/comptes";
    }

    // Désactive un compte employé
    @GetMapping("/deactivate/employee/{id}")
    public String deactivateEmployee(@PathVariable Long id) {
        userService.deactivateEmployee(id); // Utilise UserService pour désactiver l'employé
        return "redirect:/admin/comptes";
    }

    @GetMapping
    public String listComptes(Model model) {
        List<User> users = userService.getAllUsersExcludingAdminRh();
        List<Employee> employees = employeeService.getAllEmployees(); // Récupère tous les employés

        // Trier les employés par ID (ou par un autre critère)
        employees.sort(Comparator.comparing(Employee::getId)); // Remplacez `getId` par l'attribut souhaité

        model.addAttribute("users", users);
        model.addAttribute("employees", employees); // Ajoute la liste des employés triée au modèle
        return "admin/gestion-comptes"; // Assurez-vous que la vue "gestion-comptes" existe
    }

    // Active un compte utilisateur
    @GetMapping("/activate/user/{id}")
    public String activateUser(@PathVariable Long id) {
        userService.activateUser(id);
        return "redirect:/admin/comptes";
    }

    // Désactive un compte utilisateur
    @GetMapping("/deactivate/user/{id}")
    public String deactivateUser(@PathVariable Long id) {
        userService.deactivateUser(id);
        return "redirect:/admin/comptes";
    }
}
