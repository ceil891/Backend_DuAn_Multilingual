package vn.duan.user.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.duan.user.entity.UserRole;

public interface UserRoleRepo extends JpaRepository<UserRole, UUID> {
    Optional<UserRole> findByUserIdAndRoleId(UUID userId, UUID roleId);

    List<UserRole> findByUserIdAndDeletedAtIsNull(UUID userId);
}
