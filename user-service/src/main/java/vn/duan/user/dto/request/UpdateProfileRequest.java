package vn.duan.user.dto.request;
import jakarta.validation.constraints.*;
public record UpdateProfileRequest(@NotBlank @Size(max=120) String displayName,@Size(max=500) String avatarUrl,@Pattern(regexp="[A-Za-z]{2,12}") String interfaceLanguage) {}
