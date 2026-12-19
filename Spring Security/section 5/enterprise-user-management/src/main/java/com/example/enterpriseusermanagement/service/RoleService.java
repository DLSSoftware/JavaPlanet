package com.example.enterpriseusermanagement.service;

import com.example.enterpriseusermanagement.entity.Permission;
import com.example.enterpriseusermanagement.entity.Role;
import com.example.enterpriseusermanagement.repository.PermissionRepository;
import com.example.enterpriseusermanagement.repository.RoleRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class RoleService {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;

    public RoleService(RoleRepository roleRepository, PermissionRepository permissionRepository) {
        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
    }

    @Transactional(readOnly = true)
    public List<Role> getAllRoles() {
        return roleRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Permission> getAllPermissions() {
        return permissionRepository.findAll();
    }

    @Transactional
    public Role createRole(String name) {
        if (name == null || name.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Role name is required");
        }
        if (roleRepository.existsByName(name)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Role already exists: " + name);
        }
        return roleRepository.save(new Role(name));
    }

    @Transactional
    public Permission createPermission(String name) {
        if (name == null || name.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Permission name is required");
        }
        if (permissionRepository.existsByName(name)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Permission already exists: " + name);
        }
        return permissionRepository.save(new Permission(name));
    }

    /** Replaces the permissions of a role. This is the "dynamic access policy". */
    @Transactional
    public Role assignPermissions(String roleName, List<String> permissionNames) {
        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Role not found: " + roleName));

        Set<Permission> permissions = new HashSet<>();
        for (String permissionName : permissionNames) {
            Permission permission = permissionRepository.findByName(permissionName)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Permission not found: " + permissionName));
            permissions.add(permission);
        }
        role.setPermissions(permissions);
        return roleRepository.save(role);
    }
}
