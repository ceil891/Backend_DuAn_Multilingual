package vn.duan.user.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import vn.duan.user.entity.ProfileStatus;

@Schema(name = "ChangeUserStatusRequest")
public record ChangeUserStatusRequest(
        @Schema(example = "DISABLED", allowableValues = {"ACTIVE", "DISABLED"})
        @NotNull ProfileStatus status
) {
}
