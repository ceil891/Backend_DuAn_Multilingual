package vn.duan.user.controller;
import java.util.UUID; import org.springframework.data.domain.*; import org.springframework.security.access.prepost.PreAuthorize; import org.springframework.security.core.Authentication; import org.springframework.web.bind.annotation.*; import jakarta.validation.Valid;
import vn.duan.user.dto.request.*; import vn.duan.user.dto.response.*; import vn.duan.user.entity.*; import vn.duan.user.service.UserProfileService;
@RestController @RequestMapping("/api/users")
public class UserProfileController {
 private final UserProfileService service; public UserProfileController(UserProfileService s){service=s;}
 @GetMapping("/me") public UserProfileResponse me(Authentication auth){UUID id=UUID.fromString(auth.getName());return UserProfileResponse.from(service.createIfMissing(id,null));}
 @PutMapping("/me") public UserProfileResponse updateMe(Authentication auth,@Valid @RequestBody UpdateProfileRequest req){UUID id=UUID.fromString(auth.getName());return UserProfileResponse.from(service.update(id,id,req));}
 @GetMapping @PreAuthorize("hasRole('ADMIN')") public PageResponse<UserProfileResponse> list(@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size){var p=service.list(PageRequest.of(Math.max(0,page),Math.min(100,Math.max(1,size)),Sort.by("createdAt").descending()));return PageResponse.of(p.map(UserProfileResponse::from));}
 @GetMapping("/{id}") @PreAuthorize("hasRole('ADMIN') or authentication.name == #id.toString()") public UserProfileResponse get(@PathVariable UUID id){return UserProfileResponse.from(service.get(id));}
 @PatchMapping("/{id}/status") @PreAuthorize("hasRole('ADMIN')") public UserProfileResponse status(@PathVariable UUID id,Authentication auth,@Valid @RequestBody ChangeUserStatusRequest req){return UserProfileResponse.from(service.changeStatus(id,UUID.fromString(auth.getName()),req.status()));}
}
