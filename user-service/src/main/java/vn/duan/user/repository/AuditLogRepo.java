package vn.duan.user.repository;
import org.springframework.data.jpa.repository.JpaRepository; import vn.duan.user.entity.AuditLog; import java.util.*; import org.springframework.data.domain.*;
public interface AuditLogRepo extends JpaRepository<AuditLog,UUID>{Page<AuditLog> findByActorId(UUID actorId,Pageable page); Page<AuditLog> findByEntityTypeAndEntityId(String entityType,UUID entityId,Pageable page);}
