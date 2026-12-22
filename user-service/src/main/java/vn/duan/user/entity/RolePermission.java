package vn.duan.user.entity;
import jakarta.persistence.*;
@Entity @Table(name="role_permissions",uniqueConstraints=@UniqueConstraint(columnNames={"role_id","permission_id"}))
public class RolePermission extends AuditedEntity {
 @Column(name="role_id",nullable=false) private java.util.UUID roleId;
 @Column(name="permission_id",nullable=false) private java.util.UUID permissionId;
 protected RolePermission() {}
 public RolePermission(java.util.UUID roleId,java.util.UUID permissionId){this.roleId=roleId;this.permissionId=permissionId;}
 public java.util.UUID getRoleId(){return roleId;} public java.util.UUID getPermissionId(){return permissionId;}
}
