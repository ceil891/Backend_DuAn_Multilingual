package vn.duan.user.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.util.UUID;
import vn.duan.user.entity.Permission;

@Schema(name = "PermissionResponse", description = "Permission identified by resource and action.")
public record PermissionResponse(
        UUID id,
        String resource,
        String action,
        String description,
        Instant createdAt,
        Instant updatedAt
) {
    public static PermissionResponse from(Permission permission) {
        return new PermissionResponse(
                permission.getId(), permission.getResource(), permission.getAction(),
                permission.getDescription(), permission.getCreatedAt(), permission.getUpdatedAt()
        );
    }
}
