package vn.duan.user.config;
import java.util.*; import org.springframework.context.annotation.*; import org.springframework.data.domain.AuditorAware; import org.springframework.data.jpa.repository.config.EnableJpaAuditing; import org.springframework.security.core.Authentication; import org.springframework.security.core.context.SecurityContextHolder;
@Configuration @EnableJpaAuditing
public class AuditingConfig {
 private static final UUID SYSTEM=UUID.fromString("00000000-0000-0000-0000-000000000000");
 @Bean AuditorAware<UUID> auditorAware(){return ()->{Authentication a=SecurityContextHolder.getContext().getAuthentication();if(a==null||!a.isAuthenticated()||"anonymousUser".equals(a.getPrincipal()))return Optional.of(SYSTEM);try{return Optional.of(UUID.fromString(a.getName()));}catch(IllegalArgumentException ex){return Optional.of(SYSTEM);}};}
}
