package vn.duan.user.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.util.UUID;
import vn.duan.user.entity.AuditLog;

@Schema(name = "AuditLogResponse", description = "Append-only audit event. Snapshot values are serialized JSON strings.")
public record AuditLogResponse(
        UUID id,
        UUID actorId,
        String action,
        String entityType,
        UUID entityId,
        String oldValue,
        String newValue,
        String requestId,
        String sourceService,
        Instant createdAt
) {
    public static AuditLogResponse from(AuditLog auditLog) {
        return new AuditLogResponse(
                auditLog.getId(),
                auditLog.getActorId(),
                auditLog.getAction(),
                auditLog.getEntityType(),
                auditLog.getEntityId(),
                auditLog.getOldValue(),
                auditLog.getNewValue(),
                auditLog.getRequestId(),
                auditLog.getSourceService(),
                auditLog.getCreatedAt()
        );
    }
}
