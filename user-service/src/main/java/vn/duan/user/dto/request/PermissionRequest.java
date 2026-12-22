package vn.duan.user.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(name = "PermissionRequest", description = "Creates a resource/action permission.")
public record PermissionRequest(
        @Schema(example = "content")
        @NotBlank @Size(max = 80) String resource,
        @Schema(example = "APPROVE")
        @NotBlank @Size(max = 40) String action,
        @Schema(example = "Approve submitted learning content")
        @Size(max = 200) String description
) {
}
