package vn.duan.user.config;
import com.fasterxml.jackson.databind.ObjectMapper;
import javax.crypto.spec.SecretKeySpec; import java.util.Base64;
import org.springframework.beans.factory.annotation.Value; import org.springframework.context.annotation.*; import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity; import org.springframework.security.config.annotation.web.builders.HttpSecurity; import org.springframework.security.oauth2.jose.jws.MacAlgorithm; import org.springframework.security.oauth2.jwt.*; import org.springframework.security.web.*; import org.springframework.security.web.access.AccessDeniedHandler;
import vn.duan.user.exception.ApiExceptionHandler;
@Configuration @EnableMethodSecurity
public class SecurityConfig {
 @Bean SecurityFilterChain security(HttpSecurity http,ObjectMapper mapper)throws Exception {
  AuthenticationEntryPoint entry=(req,res,ex)->write(mapper,req,res,401,"UNAUTHORIZED","Authentication is required or the token is invalid");
  AccessDeniedHandler denied=(req,res,ex)->write(mapper,req,res,403,"FORBIDDEN","You do not have permission to perform this action");
  return http.csrf(c->c.disable()).authorizeHttpRequests(a->a.requestMatchers("/api/health","/actuator/health","/actuator/info","/v3/api-docs","/v3/api-docs/**","/v3/api-docs.yaml","/swagger-ui.html","/swagger-ui/**").permitAll().anyRequest().authenticated()).oauth2ResourceServer(o->o.jwt(j->j.jwtAuthenticationConverter(jwtAuthConverter())).authenticationEntryPoint(entry).accessDeniedHandler(denied)).exceptionHandling(e->e.authenticationEntryPoint(entry).accessDeniedHandler(denied)).build();
 }
 private static void write(ObjectMapper m,jakarta.servlet.http.HttpServletRequest req,jakarta.servlet.http.HttpServletResponse res,int status,String code,String message)throws java.io.IOException{var hs=org.springframework.http.HttpStatus.valueOf(status);res.setStatus(status);res.setContentType("application/json");m.writeValue(res.getOutputStream(),ApiExceptionHandler.body(hs,code,message,req.getRequestURI()));}
 @Bean JwtDecoder jwtDecoder(@Value("${security.jwt.secret-base64}") String secret,@Value("${security.jwt.issuer}") String issuer){byte[] key=Base64.getDecoder().decode(secret);if(key.length<32)throw new IllegalStateException("JWT key must be at least 256 bits");var decoder=NimbusJwtDecoder.withSecretKey(new SecretKeySpec(key,"HmacSHA256")).macAlgorithm(MacAlgorithm.HS256).build();decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(issuer));return decoder;}
 @Bean org.springframework.core.convert.converter.Converter<Jwt,org.springframework.security.authentication.AbstractAuthenticationToken> jwtAuthConverter(){var c=new org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter();c.setJwtGrantedAuthoritiesConverter(jwt->{var roles=jwt.getClaimAsStringList("roles");if(roles==null)return java.util.List.<org.springframework.security.core.GrantedAuthority>of();return roles.stream().map(r->(org.springframework.security.core.GrantedAuthority)new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_"+r)).toList();});return c;}
}
