package vn.duan.user.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(name = "UpdateProfileRequest", description = "Editable fields for the current user's profile.")
public record UpdateProfileRequest(
        @Schema(example = "Alex Nguyen")
        @NotBlank @Size(max = 120) String displayName,
        @Schema(example = "https://cdn.example.com/avatar.png")
        @Size(max = 500) String avatarUrl,
        @Schema(example = "vi", description = "Interface locale code; independent of learning language.")
        @Pattern(regexp = "[A-Za-z]{2,12}") String interfaceLanguage
) {
}
