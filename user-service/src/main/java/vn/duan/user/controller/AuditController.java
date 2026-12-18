package vn.duan.user.controller;
import java.util.UUID; import org.springframework.data.domain.*; import org.springframework.security.access.prepost.PreAuthorize; import org.springframework.security.core.Authentication; import org.springframework.web.bind.annotation.*; import vn.duan.user.dto.response.*; import vn.duan.user.service.*;
@RestController @RequestMapping("/api") public class AuditController {
 private final AuditLogService audit; private final AccessService access;
 public AuditController(AuditLogService a,AccessService s){audit=a;access=s;}
 @GetMapping("/users/me/permissions") public EffectivePermissionsResponse mine(Authentication auth){return EffectivePermissionsResponse.from(access.effectivePermissions(UUID.fromString(auth.getName())));}
 @GetMapping("/audit-logs") @PreAuthorize("hasRole('ADMIN')") public PageResponse<AuditLogResponse> list(@RequestParam(required=false) UUID actorId,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="50") int size){var p=audit.find(actorId,PageRequest.of(Math.max(page,0),Math.min(100,Math.max(size,1)),Sort.by("createdAt").descending()));return PageResponse.of(p.map(AuditLogResponse::from));}
}
