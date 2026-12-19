package com.example.enterpriseusermanagement.controller;

import com.example.enterpriseusermanagement.entity.Permission;
import com.example.enterpriseusermanagement.entity.Role;
import com.example.enterpriseusermanagement.service.RoleService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
@PreAuthorize("hasAuthority('ROLE_MANAGE')")
public class RoleController {

    private final RoleService roleService;

    public RoleController(RoleService roleService) {
        this.roleService = roleService;
    }

    @GetMapping("/roles")
    public List<Role> getAllRoles() {
        return roleService.getAllRoles();
    }

    @PostMapping("/roles")
    public ResponseEntity<Role> createRole(@RequestBody Role role) {
        return ResponseEntity.status(HttpStatus.CREATED).body(roleService.createRole(role.getName()));
    }

    @GetMapping("/permissions")
    public List<Permission> getAllPermissions() {
        return roleService.getAllPermissions();
    }

    @PostMapping("/permissions")
    public ResponseEntity<Permission> createPermission(@RequestBody Permission permission) {
        return ResponseEntity.status(HttpStatus.CREATED).body(roleService.createPermission(permission.getName()));
    }

    @PutMapping("/roles/{roleName}/permissions")
    public Role assignPermissions(@PathVariable String roleName, @RequestBody List<String> permissionNames) {
        return roleService.assignPermissions(roleName, permissionNames);
    }
}
