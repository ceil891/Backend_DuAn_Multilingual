package vn.duan.user.service;
import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional; import vn.duan.user.entity.*; import vn.duan.user.repository.*; import vn.duan.user.dto.request.UpdateProfileRequest; import vn.duan.user.exception.NotFoundException; import java.util.*;
@Service
public class UserProfileService {
 private final UserProfileRepo profiles; private final AuditLogService audit;
 public UserProfileService(UserProfileRepo p,AuditLogService a){profiles=p;audit=a;}
 @Transactional(readOnly=true) public UserProfile get(UUID id){return profiles.findByUserIdAndDeletedAtIsNull(id).orElseThrow(()->new NotFoundException("User profile not found"));}
 @Transactional public UserProfile update(UUID id,UUID actor,UpdateProfileRequest req){UserProfile p=get(id);var before=audit.snapshot(p);p.update(req.displayName(),req.avatarUrl(),req.interfaceLanguage());p=profiles.save(p);audit.record(actor,"UPDATE","USER_PROFILE",p.getUserId(),before,audit.snapshot(p));return p;}
 @Transactional public UserProfile createIfMissing(UUID id,String displayName){return profiles.findByUserIdAndDeletedAtIsNull(id).orElseGet(()->profiles.save(new UserProfile(id,displayName)));}
 @Transactional public UserProfile changeStatus(UUID id,UUID actor,ProfileStatus status){UserProfile p=get(id);var before=audit.snapshot(p);p.setStatus(status);p=profiles.save(p);audit.record(actor,"STATUS_CHANGE","USER_PROFILE",p.getUserId(),before,audit.snapshot(p));return p;}
 public org.springframework.data.domain.Page<UserProfile> list(org.springframework.data.domain.Pageable page){return profiles.findByDeletedAtIsNull(page);}
}
