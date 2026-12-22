package vn.duan.user.entity;
import jakarta.persistence.*;
@Entity @Table(name="teacher_languages",uniqueConstraints=@UniqueConstraint(columnNames={"teacher_id","language_code"}))
public class TeacherLanguage extends AuditedEntity {
 @Column(name="teacher_id",nullable=false) private java.util.UUID teacherId;
 @Column(name="language_code",nullable=false,length=8) private String languageCode;
 protected TeacherLanguage() {}
 public TeacherLanguage(java.util.UUID teacherId,String languageCode){this.teacherId=teacherId;this.languageCode=languageCode;}
 public java.util.UUID getTeacherId(){return teacherId;} public String getLanguageCode(){return languageCode;}
}
