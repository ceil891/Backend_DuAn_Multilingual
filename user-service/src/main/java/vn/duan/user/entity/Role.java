package vn.duan.user.entity;
import jakarta.persistence.*;
@Entity @Table(name="roles",uniqueConstraints=@UniqueConstraint(columnNames="code"))
public class Role extends AuditedEntity {
 @Column(nullable=false,length=60) private String code; @Column(nullable=false,length=120) private String name; @Column(nullable=false) private boolean active=true;
 protected Role() {} public Role(String code,String name){this.code=code;this.name=name;}
 public String getCode(){return code;} public String getName(){return name;} public boolean isActive(){return active;} public void update(String name,boolean active){this.name=name;this.active=active;}
}
