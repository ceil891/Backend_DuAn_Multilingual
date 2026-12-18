package vn.duan.user.repository;
import org.springframework.data.jpa.repository.JpaRepository; import vn.duan.user.entity.UserProfile; import java.util.*;
public interface UserProfileRepo extends JpaRepository<UserProfile,UUID>{Optional<UserProfile> findByUserIdAndDeletedAtIsNull(UUID userId); org.springframework.data.domain.Page<UserProfile> findByDeletedAtIsNull(org.springframework.data.domain.Pageable pageable);}
