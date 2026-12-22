package vn.duan.user.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.UUID;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vn.duan.user.dto.response.AuditLogResponse;
import vn.duan.user.dto.response.ApiErrorResponse;
import vn.duan.user.dto.response.EffectivePermissionsResponse;
import vn.duan.user.dto.response.PageResponse;
import vn.duan.user.service.AccessService;
import vn.duan.user.service.AuditLogService;

@RestController
@RequestMapping("/api")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Audit and caller permissions")
@ApiResponses({
        @ApiResponse(responseCode = "400", description = "Invalid paging or filter parameter", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "Authentication is required or invalid", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
        @ApiResponse(responseCode = "403", description = "The caller does not have permission", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
        @ApiResponse(responseCode = "500", description = "Unexpected server error", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
})
public class AuditController {
    private final AuditLogService audit;
    private final AccessService access;

    public AuditController(AuditLogService audit, AccessService access) {
        this.audit = audit;
        this.access = access;
    }

    @GetMapping("/users/me/permissions")
    @Operation(summary = "Get effective permissions for the current user")
    public EffectivePermissionsResponse mine(Authentication authentication) {
        return access.effectivePermissions(UUID.fromString(authentication.getName()));
    }

    @GetMapping("/audit-logs")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "List audit logs", description = "Results are ordered newest first.")
    public PageResponse<AuditLogResponse> list(
            @RequestParam(required = false) UUID actorId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size
    ) {
        PageRequest pageable = PageRequest.of(
                Math.max(page, 0),
                Math.min(100, Math.max(size, 1)),
                Sort.by("createdAt").descending()
        );
        return PageResponse.of(audit.find(actorId, pageable).map(AuditLogResponse::from));
    }
}
