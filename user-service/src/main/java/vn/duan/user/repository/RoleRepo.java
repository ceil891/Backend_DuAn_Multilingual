package vn.duan.user.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.duan.user.entity.Role;

public interface RoleRepo extends JpaRepository<Role, UUID> {
    Optional<Role> findByCode(String code);

    List<Role> findByIdInAndActiveTrueAndDeletedAtIsNull(Collection<UUID> ids);
}
