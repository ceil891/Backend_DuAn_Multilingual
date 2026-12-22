package vn.duan.user.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.duan.user.entity.Permission;

public interface PermissionRepo extends JpaRepository<Permission, UUID> {
    Optional<Permission> findByResourceAndAction(String resource, String action);

    List<Permission> findByIdInAndDeletedAtIsNull(Collection<UUID> ids);
}
