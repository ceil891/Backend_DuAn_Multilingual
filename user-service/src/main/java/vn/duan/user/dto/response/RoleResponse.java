package vn.duan.user.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.util.UUID;
import vn.duan.user.entity.Role;

@Schema(name = "RoleResponse", description = "Role catalog entry.")
public record RoleResponse(
        UUID id,
        String code,
        String name,
        boolean active,
        Instant createdAt,
        Instant updatedAt
) {
    public static RoleResponse from(Role role) {
        return new RoleResponse(
                role.getId(), role.getCode(), role.getName(), role.isActive(),
                role.getCreatedAt(), role.getUpdatedAt()
        );
    }
}
