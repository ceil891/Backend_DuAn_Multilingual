package vn.duan.user.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.util.UUID;
import vn.duan.user.entity.ProfileStatus;
import vn.duan.user.entity.UserProfile;

@Schema(name = "UserProfileResponse")
public record UserProfileResponse(
        UUID userId,
        String displayName,
        String avatarUrl,
        String interfaceLanguage,
        ProfileStatus status,
        Instant createdAt,
        Instant updatedAt
) {
    public static UserProfileResponse from(UserProfile profile) {
        return new UserProfileResponse(
                profile.getUserId(),
                profile.getDisplayName(),
                profile.getAvatarUrl(),
                profile.getInterfaceLanguage(),
                profile.getStatus(),
                profile.getCreatedAt(),
                profile.getUpdatedAt()
        );
    }
}
