package vn.duan.user.service;
import com.fasterxml.jackson.core.JsonProcessingException; import com.fasterxml.jackson.databind.ObjectMapper; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional; import vn.duan.user.entity.AuditLog; import vn.duan.user.repository.AuditLogRepo; import java.util.*;
@Service public class AuditLogService {
 private final AuditLogRepo repo; private final ObjectMapper mapper;
 public AuditLogService(AuditLogRepo r,ObjectMapper m){repo=r;mapper=m;}
 public String snapshot(Object o){try{return mapper.writeValueAsString(o);}catch(JsonProcessingException e){throw new IllegalStateException("Cannot create audit snapshot",e);}}
 @Transactional public void record(UUID actor,String action,String type,UUID id,String before,String after){repo.save(new AuditLog(actor,action,type,id,before,after,null,"user-service"));}
 public org.springframework.data.domain.Page<AuditLog> find(UUID actor,org.springframework.data.domain.Pageable pageable){return actor==null?repo.findAll(pageable):repo.findByActorId(actor,pageable);}
}
