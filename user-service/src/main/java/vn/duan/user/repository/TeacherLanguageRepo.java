package vn.duan.user.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.duan.user.entity.TeacherLanguage;

public interface TeacherLanguageRepo extends JpaRepository<TeacherLanguage, UUID> {
    Optional<TeacherLanguage> findByTeacherIdAndLanguageCode(UUID teacherId, String languageCode);

    List<TeacherLanguage> findByTeacherIdAndDeletedAtIsNull(UUID teacherId);
}
