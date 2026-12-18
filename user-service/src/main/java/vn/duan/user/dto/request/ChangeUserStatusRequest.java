package vn.duan.user.dto.request;
import jakarta.validation.constraints.NotNull; import vn.duan.user.entity.ProfileStatus;
public record ChangeUserStatusRequest(@NotNull ProfileStatus status) {}
