package vn.duan.user.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(name = "CreateRoleRequest", description = "Creates a role in the access catalog.")
public record CreateRoleRequest(
        @Schema(example = "CONTENT_EDITOR")
        @NotBlank @Size(max = 60) String code,
        @Schema(example = "Content editor")
        @NotBlank @Size(max = 120) String name
) {
}
