package com.example.pfe2.service;

import com.example.pfe2.entity.Role;
import com.example.pfe2.repository.RoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class RoleService {

    private final RoleRepository roleRepository;

    @Autowired
    public RoleService(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    public Role findByName(String roleName) {
        // Retourne un rôle par défaut si le rôle n'est pas trouvé
        return roleRepository.findByName(roleName)
                .orElse(new Role());  // Retourne un rôle par défaut ou crée un nouveau rôle
    }

}
