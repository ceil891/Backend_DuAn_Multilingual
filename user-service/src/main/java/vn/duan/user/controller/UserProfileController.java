package vn.duan.user.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vn.duan.user.dto.request.ChangeUserStatusRequest;
import vn.duan.user.dto.request.UpdateProfileRequest;
import vn.duan.user.dto.response.PageResponse;
import vn.duan.user.dto.response.ApiErrorResponse;
import vn.duan.user.dto.response.UserProfileResponse;
import vn.duan.user.entity.ProfileStatus;
import vn.duan.user.service.UserProfileService;

@RestController
@RequestMapping("/api/users")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "User profiles")
@ApiResponses({
        @ApiResponse(responseCode = "400", description = "Invalid request", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "Authentication is required or invalid", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
        @ApiResponse(responseCode = "403", description = "The caller does not have permission", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "The profile was not found", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
        @ApiResponse(responseCode = "409", description = "The request conflicts with current data", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
        @ApiResponse(responseCode = "500", description = "Unexpected server error", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
})
public class UserProfileController {
    private final UserProfileService service;

    public UserProfileController(UserProfileService service) {
        this.service = service;
    }

    @GetMapping("/me")
    @Operation(summary = "Get the current user's profile")
    public UserProfileResponse me(Authentication authentication) {
        UUID userId = UUID.fromString(authentication.getName());
        return UserProfileResponse.from(service.createIfMissing(userId, null));
    }

    @PutMapping("/me")
    @Operation(summary = "Update the current user's profile")
    public UserProfileResponse updateMe(
            Authentication authentication,
            @Valid @RequestBody UpdateProfileRequest request
    ) {
        UUID userId = UUID.fromString(authentication.getName());
        return UserProfileResponse.from(service.update(userId, userId, request));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "List user profiles", description = "Sorted by creation time, newest first.")
    public PageResponse<UserProfileResponse> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        PageRequest pageable = PageRequest.of(
                Math.max(0, page),
                Math.min(100, Math.max(1, size)),
                Sort.by("createdAt").descending()
        );
        return PageResponse.of(service.list(pageable).map(UserProfileResponse::from));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or authentication.name == #id.toString()")
    @Operation(summary = "Get a user profile by ID")
    public UserProfileResponse get(@PathVariable UUID id) {
        return UserProfileResponse.from(service.get(id));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Change a user's profile status")
    public UserProfileResponse status(
            @PathVariable UUID id,
            Authentication authentication,
            @Valid @RequestBody ChangeUserStatusRequest request
    ) {
        UUID actorId = UUID.fromString(authentication.getName());
        ProfileStatus status = request.status();
        return UserProfileResponse.from(service.changeStatus(id, actorId, status));
    }
}
