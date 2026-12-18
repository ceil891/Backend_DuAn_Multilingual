package vn.duan.user.controller;
import jakarta.validation.Valid;
import vn.duan.user.entity.*;
import vn.duan.user.repository.*;
import vn.duan.user.service.AccessService;
import vn.duan.user.dto.request.RoleRequest;
import vn.duan.user.dto.request.PermissionRequest;
import vn.duan.user.dto.response.RoleResponse;
import vn.duan.user.dto.response.PermissionResponse;
import vn.duan.user.dto.response.EffectivePermissionsResponse; import jakarta.validation.constraints.*; import org.springframework.http.*; import org.springframework.security.access.prepost.PreAuthorize; import org.springframework.web.bind.annotation.*; import java.util.*;
@RestController @RequestMapping("/api") @PreAuthorize("hasRole('ADMIN')")
public class AccessController {
 private final AccessService service; private final RoleRepo roles; private final PermissionRepo permissions;
 public AccessController(AccessService s,RoleRepo r,PermissionRepo p){service=s;roles=r;permissions=p;}

 @GetMapping("/roles") List<RoleResponse> roles(){return roles.findAll().stream().map(RoleResponse::from).toList();}
 @PostMapping("/roles") ResponseEntity<RoleResponse> createRole(@Valid @RequestBody RoleRequest r){return ResponseEntity.status(201).body(RoleResponse.from(service.createRole(r.code(),r.name())));}
 @GetMapping("/roles/{id}") RoleResponse role(@PathVariable UUID id){return RoleResponse.from(roles.findById(id).orElseThrow());}
 @PatchMapping("/roles/{id}") RoleResponse updateRole(@PathVariable UUID id,@Valid @RequestBody RoleRequest req){Role r=roles.findById(id).orElseThrow();r.update(req.name(),true);return RoleResponse.from(roles.save(r));}
 @DeleteMapping("/roles/{id}") ResponseEntity<Void> deactivateRole(@PathVariable UUID id){Role r=roles.findById(id).orElseThrow();r.update(r.getName(),false);roles.save(r);return ResponseEntity.noContent().build();}
 @GetMapping("/permissions") List<PermissionResponse> permissions(){return permissions.findAll().stream().map(PermissionResponse::from).toList();}
 @PostMapping("/permissions") ResponseEntity<PermissionResponse> createPermission(@Valid @RequestBody PermissionRequest r){return ResponseEntity.status(201).body(PermissionResponse.from(service.createPermission(r.resource(),r.action(),r.description())));}
 @PutMapping("/roles/{roleId}/permissions/{permissionId}") ResponseEntity<Void> grant(@PathVariable UUID roleId,@PathVariable UUID permissionId){service.grantPermission(roleId,permissionId);return ResponseEntity.noContent().build();}
 @DeleteMapping("/roles/{roleId}/permissions/{permissionId}") ResponseEntity<Void> revoke(@PathVariable UUID roleId,@PathVariable UUID permissionId){service.revokePermission(roleId,permissionId);return ResponseEntity.noContent().build();}
 @PutMapping("/users/{userId}/roles/{roleId}") ResponseEntity<Void> assignRole(@PathVariable UUID userId,@PathVariable UUID roleId){service.assignRole(userId,roleId);return ResponseEntity.noContent().build();}
 @DeleteMapping("/users/{userId}/roles/{roleId}") ResponseEntity<Void> removeRole(@PathVariable UUID userId,@PathVariable UUID roleId){service.removeRole(userId,roleId);return ResponseEntity.noContent().build();}
 @PutMapping("/teachers/{teacherId}/languages/{languageCode}") ResponseEntity<Void> assignLanguage(@PathVariable UUID teacherId,@PathVariable String languageCode){service.assignLanguage(teacherId,languageCode);return ResponseEntity.noContent().build();}
 @DeleteMapping("/teachers/{teacherId}/languages/{languageCode}") ResponseEntity<Void> removeLanguage(@PathVariable UUID teacherId,@PathVariable String languageCode){service.removeLanguage(teacherId,languageCode);return ResponseEntity.noContent().build();}
 @GetMapping("/users/{userId}/permissions") EffectivePermissionsResponse effective(@PathVariable UUID userId){return EffectivePermissionsResponse.from(service.effectivePermissions(userId));}

}

