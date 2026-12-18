package vn.duan.user.entity;
import jakarta.persistence.*;
@Entity @Table(name="user_profiles")
public class UserProfile extends AuditedEntity {
 @Column(nullable=false,unique=true,updatable=false) private java.util.UUID userId;
 @Column(length=120) private String displayName;
 @Column(length=500) private String avatarUrl;
 @Column(length=12) private String interfaceLanguage;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=24) private ProfileStatus status=ProfileStatus.ACTIVE;
 protected UserProfile() {}
 public UserProfile(java.util.UUID userId,String displayName){this.userId=userId;this.displayName=displayName;}
 public java.util.UUID getUserId(){return userId;} public String getDisplayName(){return displayName;} public String getAvatarUrl(){return avatarUrl;} public String getInterfaceLanguage(){return interfaceLanguage;} public ProfileStatus getStatus(){return status;}
 public void update(String name,String avatar,String language){displayName=name;avatarUrl=avatar;interfaceLanguage=language;}
 public void setStatus(ProfileStatus status){this.status=status;}
}
