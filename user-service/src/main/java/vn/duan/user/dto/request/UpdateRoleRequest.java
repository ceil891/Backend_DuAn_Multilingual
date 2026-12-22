package vn.duan.user.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(name = "UpdateRoleRequest", description = "Updates a role name without changing its code.")
public record UpdateRoleRequest(
        @Schema(example = "Content editor")
        @NotBlank @Size(max = 120) String name
) {
}
