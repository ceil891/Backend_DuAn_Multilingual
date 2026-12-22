package vn.duan.user.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.duan.user.dto.request.CreateRoleRequest;
import vn.duan.user.dto.request.PermissionRequest;
import vn.duan.user.dto.request.UpdateRoleRequest;
import vn.duan.user.dto.response.PermissionResponse;
import vn.duan.user.dto.response.RoleResponse;
import vn.duan.user.dto.response.ApiErrorResponse;
import vn.duan.user.entity.Role;
import vn.duan.user.exception.NotFoundException;
import vn.duan.user.repository.PermissionRepo;
import vn.duan.user.repository.RoleRepo;
import vn.duan.user.service.AccessService;

@RestController
@RequestMapping("/api")
@PreAuthorize("hasRole('ADMIN')")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Access control", description = "Admin role, permission and assignment APIs.")
@ApiResponses({
        @ApiResponse(responseCode = "400", description = "Invalid request", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "Authentication is required or invalid", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
        @ApiResponse(responseCode = "403", description = "The caller does not have permission", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "The resource was not found", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
        @ApiResponse(responseCode = "409", description = "The request conflicts with current data", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
        @ApiResponse(responseCode = "500", description = "Unexpected server error", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
})
public class AccessController {
    private final AccessService service;
    private final RoleRepo roles;
    private final PermissionRepo permissions;

    public AccessController(AccessService service, RoleRepo roles, PermissionRepo permissions) {
        this.service = service;
        this.roles = roles;
        this.permissions = permissions;
    }

    @GetMapping("/roles")
    @Operation(summary = "List roles")
    public List<RoleResponse> roles() {
        return roles.findAll().stream().map(RoleResponse::from).toList();
    }

    @PostMapping("/roles")
    @Operation(summary = "Create a role")
    public ResponseEntity<RoleResponse> createRole(@Valid @RequestBody CreateRoleRequest request) {
        return ResponseEntity.status(201).body(RoleResponse.from(service.createRole(request.code(), request.name())));
    }

    @GetMapping("/roles/{id}")
    @Operation(summary = "Get a role")
    public RoleResponse role(@PathVariable UUID id) {
        return RoleResponse.from(roles.findById(id).orElseThrow(() -> new NotFoundException("Role not found")));
    }

    @PatchMapping("/roles/{id}")
    @Operation(summary = "Update a role name")
    public RoleResponse updateRole(@PathVariable UUID id, @Valid @RequestBody UpdateRoleRequest request) {
        Role role = roles.findById(id).orElseThrow(() -> new NotFoundException("Role not found"));
        role.update(request.name().trim(), role.isActive());
        return RoleResponse.from(roles.save(role));
    }

    @DeleteMapping("/roles/{id}")
    @Operation(summary = "Deactivate a role")
    public ResponseEntity<Void> deactivateRole(@PathVariable UUID id) {
        Role role = roles.findById(id).orElseThrow(() -> new NotFoundException("Role not found"));
        role.update(role.getName(), false);
        roles.save(role);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/permissions")
    @Operation(summary = "List permissions")
    public List<PermissionResponse> permissions() {
        return permissions.findAll().stream().map(PermissionResponse::from).toList();
    }

    @PostMapping("/permissions")
    @Operation(summary = "Create a permission")
    public ResponseEntity<PermissionResponse> createPermission(@Valid @RequestBody PermissionRequest request) {
        return ResponseEntity.status(201)
                .body(PermissionResponse.from(service.createPermission(
                        request.resource(), request.action(), request.description()
                )));
    }

    @PutMapping("/roles/{roleId}/permissions/{permissionId}")
    @Operation(summary = "Grant a permission to a role")
    public ResponseEntity<Void> grantPermission(@PathVariable UUID roleId, @PathVariable UUID permissionId) {
        service.grantPermission(roleId, permissionId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/roles/{roleId}/permissions/{permissionId}")
    @Operation(summary = "Revoke a permission from a role")
    public ResponseEntity<Void> revokePermission(@PathVariable UUID roleId, @PathVariable UUID permissionId) {
        service.revokePermission(roleId, permissionId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/users/{userId}/roles/{roleId}")
    @Operation(summary = "Assign a role to a user")
    public ResponseEntity<Void> assignRole(@PathVariable UUID userId, @PathVariable UUID roleId) {
        service.assignRole(userId, roleId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/users/{userId}/roles/{roleId}")
    @Operation(summary = "Revoke a role from a user")
    public ResponseEntity<Void> removeRole(@PathVariable UUID userId, @PathVariable UUID roleId) {
        service.removeRole(userId, roleId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/teachers/{teacherId}/languages/{languageCode}")
    @Operation(summary = "Assign a language to a teacher")
    public ResponseEntity<Void> assignLanguage(
            @PathVariable UUID teacherId,
            @PathVariable String languageCode
    ) {
        service.assignLanguage(teacherId, languageCode);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/teachers/{teacherId}/languages/{languageCode}")
    @Operation(summary = "Revoke a language from a teacher")
    public ResponseEntity<Void> removeLanguage(
            @PathVariable UUID teacherId,
            @PathVariable String languageCode
    ) {
        service.removeLanguage(teacherId, languageCode);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/users/{userId}/permissions")
    @Operation(summary = "Get effective permissions for a user")
    public vn.duan.user.dto.response.EffectivePermissionsResponse effectivePermissions(@PathVariable UUID userId) {
        return service.effectivePermissions(userId);
    }
}
