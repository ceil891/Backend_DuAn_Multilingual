package vn.duan.user.dto.response;
import java.time.Instant; import java.util.UUID; import vn.duan.user.entity.AuditLog;
public record AuditLogResponse(UUID id,UUID actorId,String action,String entityType,UUID entityId,String oldValue,String newValue,Instant createdAt){public static AuditLogResponse from(AuditLog a){return new AuditLogResponse(a.getId(),a.getActorId(),a.getAction(),a.getEntityType(),a.getEntityId(),a.getOldValue(),a.getNewValue(),a.getCreatedAt());}}
