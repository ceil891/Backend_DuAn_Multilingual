package vn.duan.user.service;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.duan.user.dto.response.EffectivePermissionsResponse;
import vn.duan.user.entity.Permission;
import vn.duan.user.entity.Role;
import vn.duan.user.entity.RolePermission;
import vn.duan.user.entity.TeacherLanguage;
import vn.duan.user.entity.UserRole;
import vn.duan.user.exception.ConflictException;
import vn.duan.user.exception.NotFoundException;
import vn.duan.user.repository.PermissionRepo;
import vn.duan.user.repository.RolePermissionRepo;
import vn.duan.user.repository.RoleRepo;
import vn.duan.user.repository.TeacherLanguageRepo;
import vn.duan.user.repository.UserRoleRepo;

@Service
@Transactional
public class AccessService {
    private static final UUID SYSTEM_ACTOR = UUID.fromString("00000000-0000-0000-0000-000000000000");

    private final RoleRepo roles;
    private final PermissionRepo permissions;
    private final RolePermissionRepo rolePermissions;
    private final UserRoleRepo userRoles;
    private final TeacherLanguageRepo teacherLanguages;

    public AccessService(
            RoleRepo roles,
            PermissionRepo permissions,
            RolePermissionRepo rolePermissions,
            UserRoleRepo userRoles,
            TeacherLanguageRepo teacherLanguages
    ) {
        this.roles = roles;
        this.permissions = permissions;
        this.rolePermissions = rolePermissions;
        this.userRoles = userRoles;
        this.teacherLanguages = teacherLanguages;
    }

    public Role createRole(String code, String name) {
        String normalizedCode = code.trim().toUpperCase(Locale.ROOT);
        if (roles.findByCode(normalizedCode).isPresent()) {
            throw new ConflictException("Role code already exists");
        }
        return roles.save(new Role(normalizedCode, name.trim()));
    }

    public Permission createPermission(String resource, String action, String description) {
        String normalizedResource = resource.trim().toLowerCase(Locale.ROOT);
        String normalizedAction = action.trim().toUpperCase(Locale.ROOT);
        if (permissions.findByResourceAndAction(normalizedResource, normalizedAction).isPresent()) {
            throw new ConflictException("Permission already exists");
        }
        String normalizedDescription = description == null ? null : description.trim();
        return permissions.save(new Permission(normalizedResource, normalizedAction, normalizedDescription));
    }

    public void grantPermission(UUID roleId, UUID permissionId) {
        requireRole(roleId);
        requirePermission(permissionId);
        RolePermission assignment = rolePermissions.findByRoleIdAndPermissionId(roleId, permissionId)
                .orElseGet(() -> new RolePermission(roleId, permissionId));
        if (assignment.isDeleted()) {
            assignment.restore();
        }
        rolePermissions.save(assignment);
    }

    public void revokePermission(UUID roleId, UUID permissionId) {
        rolePermissions.findByRoleIdAndPermissionId(roleId, permissionId)
                .filter(assignment -> !assignment.isDeleted())
                .ifPresent(assignment -> {
                    assignment.softDelete(currentActorId());
                    rolePermissions.save(assignment);
                });
    }

    public void assignRole(UUID userId, UUID roleId) {
        Role role = requireRole(roleId);
        if (!role.isActive() || role.isDeleted()) {
            throw new ConflictException("Inactive role cannot be assigned");
        }
        UserRole assignment = userRoles.findByUserIdAndRoleId(userId, roleId)
                .orElseGet(() -> new UserRole(userId, roleId));
        if (assignment.isDeleted()) {
            assignment.restore();
        }
        userRoles.save(assignment);
    }

    public void removeRole(UUID userId, UUID roleId) {
        userRoles.findByUserIdAndRoleId(userId, roleId)
                .filter(assignment -> !assignment.isDeleted())
                .ifPresent(assignment -> {
                    assignment.softDelete(currentActorId());
                    userRoles.save(assignment);
                });
    }

    public void assignLanguage(UUID teacherId, String languageCode) {
        String normalizedCode = languageCode.trim().toUpperCase(Locale.ROOT);
        if (!normalizedCode.matches("[A-Z]{2,8}")) {
            throw new IllegalArgumentException("Invalid language code");
        }
        TeacherLanguage assignment = teacherLanguages.findByTeacherIdAndLanguageCode(teacherId, normalizedCode)
                .orElseGet(() -> new TeacherLanguage(teacherId, normalizedCode));
        if (assignment.isDeleted()) {
            assignment.restore();
        }
        teacherLanguages.save(assignment);
    }

    public void removeLanguage(UUID teacherId, String languageCode) {
        String normalizedCode = languageCode.trim().toUpperCase(Locale.ROOT);
        teacherLanguages.findByTeacherIdAndLanguageCode(teacherId, normalizedCode)
                .filter(assignment -> !assignment.isDeleted())
                .ifPresent(assignment -> {
                    assignment.softDelete(currentActorId());
                    teacherLanguages.save(assignment);
                });
    }

    @Transactional(readOnly = true)
    public EffectivePermissionsResponse effectivePermissions(UUID userId) {
        List<UUID> assignedRoleIds = userRoles.findByUserIdAndDeletedAtIsNull(userId).stream()
                .map(UserRole::getRoleId)
                .distinct()
                .toList();
        if (assignedRoleIds.isEmpty()) {
            return new EffectivePermissionsResponse(userId, List.of(), List.of());
        }

        List<UUID> activeRoleIds = roles.findByIdInAndActiveTrueAndDeletedAtIsNull(assignedRoleIds).stream()
                .map(Role::getId)
                .sorted(Comparator.comparing(UUID::toString))
                .toList();
        if (activeRoleIds.isEmpty()) {
            return new EffectivePermissionsResponse(userId, List.of(), List.of());
        }

        List<UUID> activePermissionIds = rolePermissions.findByRoleIdInAndDeletedAtIsNull(activeRoleIds).stream()
                .map(RolePermission::getPermissionId)
                .distinct()
                .toList();
        if (activePermissionIds.isEmpty()) {
            return new EffectivePermissionsResponse(userId, activeRoleIds, List.of());
        }
        List<String> effective = permissions.findByIdInAndDeletedAtIsNull(activePermissionIds).stream()
                .map(this::permissionKey)
                .distinct()
                .sorted()
                .toList();
        return new EffectivePermissionsResponse(userId, activeRoleIds, effective);
    }

    private Role requireRole(UUID roleId) {
        return roles.findById(roleId).orElseThrow(() -> new NotFoundException("Role not found"));
    }

    private Permission requirePermission(UUID permissionId) {
        return permissions.findById(permissionId)
                .orElseThrow(() -> new NotFoundException("Permission not found"));
    }

    private String permissionKey(Permission permission) {
        return permission.getResource() + ":" + permission.getAction().toUpperCase(Locale.ROOT);
    }

    private UUID currentActorId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return SYSTEM_ACTOR;
        }
        try {
            return UUID.fromString(authentication.getName());
        } catch (IllegalArgumentException exception) {
            return SYSTEM_ACTOR;
        }
    }
}
