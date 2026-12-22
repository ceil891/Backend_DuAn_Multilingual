package vn.duan.user.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import java.util.UUID;

@Schema(name = "EffectivePermissionsResponse", description = "Current active roles and effective permissions for a user.")
public record EffectivePermissionsResponse(
        UUID userId,
        List<UUID> roleIds,
        List<String> permissions
) {
}
