package vn.duan.user.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.duan.user.entity.RolePermission;

public interface RolePermissionRepo extends JpaRepository<RolePermission, UUID> {
    Optional<RolePermission> findByRoleIdAndPermissionId(UUID roleId, UUID permissionId);

    List<RolePermission> findByRoleIdInAndDeletedAtIsNull(Collection<UUID> roleIds);
}
