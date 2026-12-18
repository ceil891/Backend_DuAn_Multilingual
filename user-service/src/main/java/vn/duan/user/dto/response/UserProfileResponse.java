package vn.duan.user.dto.response;
import java.time.Instant; import java.util.UUID; import vn.duan.user.entity.*;
public record UserProfileResponse(UUID userId,String displayName,String avatarUrl,String interfaceLanguage,ProfileStatus status,Instant createdAt,Instant updatedAt){public static UserProfileResponse from(UserProfile u){return new UserProfileResponse(u.getUserId(),u.getDisplayName(),u.getAvatarUrl(),u.getInterfaceLanguage(),u.getStatus(),u.getCreatedAt(),u.getUpdatedAt());}}
