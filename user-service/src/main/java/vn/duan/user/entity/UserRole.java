package vn.duan.user.entity;
import jakarta.persistence.*;
@Entity @Table(name="user_roles",uniqueConstraints=@UniqueConstraint(columnNames={"user_id","role_id"}))
public class UserRole extends AuditedEntity {
 @Column(name="user_id",nullable=false) private java.util.UUID userId;
 @Column(name="role_id",nullable=false) private java.util.UUID roleId;
 protected UserRole() {}
 public UserRole(java.util.UUID userId,java.util.UUID roleId){this.userId=userId;this.roleId=roleId;}
 public java.util.UUID getUserId(){return userId;} public java.util.UUID getRoleId(){return roleId;}
}
