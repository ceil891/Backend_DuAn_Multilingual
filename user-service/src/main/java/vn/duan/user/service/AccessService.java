package vn.duan.user.service;
import vn.duan.user.exception.ConflictException;
import vn.duan.user.exception.NotFoundException;
import org.springframework.stereotype.Service;
import vn.duan.user.entity.*;
import vn.duan.user.repository.*; import org.springframework.transaction.annotation.Transactional; import java.util.*;
@Service @Transactional
public class AccessService {
 private final RoleRepo roles; private final PermissionRepo permissions; private final RolePermissionRepo rolePermissions; private final UserRoleRepo userRoles; private final TeacherLanguageRepo teacherLanguages;
 public AccessService(RoleRepo r,PermissionRepo p,RolePermissionRepo rp,UserRoleRepo ur,TeacherLanguageRepo tl){roles=r;permissions=p;rolePermissions=rp;userRoles=ur;teacherLanguages=tl;}
 public Role createRole(String code,String name){if(roles.findByCode(code).isPresent())throw new ConflictException("Role code already exists");return roles.save(new Role(code.toUpperCase(Locale.ROOT),name));}
 public Permission createPermission(String resource,String action,String description){if(permissions.findByResourceAndAction(resource,action).isPresent())throw new ConflictException("Permission already exists");return permissions.save(new Permission(resource.toLowerCase(Locale.ROOT),action.toLowerCase(Locale.ROOT),description));}
 public void grantPermission(UUID roleId,UUID permissionId){if(!roles.existsById(roleId)||!permissions.existsById(permissionId))throw new NotFoundException("Role or permission not found");if(!rolePermissions.existsByRoleIdAndPermissionId(roleId,permissionId))rolePermissions.save(new RolePermission(roleId,permissionId));}
 public void revokePermission(UUID roleId,UUID permissionId){rolePermissions.deleteByRoleIdAndPermissionId(roleId,permissionId);}
 public void assignRole(UUID userId,UUID roleId){if(!roles.existsById(roleId))throw new NotFoundException("Role not found");if(!userRoles.existsByUserIdAndRoleId(userId,roleId))userRoles.save(new UserRole(userId,roleId));}
 public void removeRole(UUID userId,UUID roleId){userRoles.deleteByUserIdAndRoleId(userId,roleId);}
 public void assignLanguage(UUID teacherId,String code){String lang=code.trim().toUpperCase(Locale.ROOT);if(!lang.matches("[A-Z]{2,8}"))throw new IllegalArgumentException("Invalid language code");if(!teacherLanguages.existsByTeacherIdAndLanguageCode(teacherId,lang))teacherLanguages.save(new TeacherLanguage(teacherId,lang));}
 public void removeLanguage(UUID teacherId,String code){teacherLanguages.deleteByTeacherIdAndLanguageCode(teacherId,code.toUpperCase(Locale.ROOT));}
 public Map<String,Object> effectivePermissions(UUID userId){var urs=userRoles.findByUserId(userId);var rids=urs.stream().map(UserRole::getRoleId).collect(java.util.stream.Collectors.toSet());var granted=rolePermissions.findAll().stream().filter(x->rids.contains(x.getRoleId())).map(x->permissions.findById(x.getPermissionId()).orElse(null)).filter(Objects::nonNull).map(p->p.getResource()+":"+p.getAction()).distinct().sorted().toList();return Map.of("userId",userId,"permissions",granted,"roles",urs.stream().map(UserRole::getRoleId).toList());}
}


