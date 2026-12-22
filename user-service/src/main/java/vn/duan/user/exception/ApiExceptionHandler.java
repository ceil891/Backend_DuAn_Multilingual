package vn.duan.user.exception;
import jakarta.servlet.http.HttpServletRequest; import org.springframework.http.*; import org.springframework.web.bind.MethodArgumentNotValidException; import org.springframework.web.bind.annotation.*; import java.time.Instant; import java.util.*;
import vn.duan.user.dto.response.ApiErrorResponse;
@RestControllerAdvice
public class ApiExceptionHandler {
 @ExceptionHandler({NoSuchElementException.class,NotFoundException.class}) ResponseEntity<ApiErrorResponse> missing(RuntimeException e,HttpServletRequest r){return error(HttpStatus.NOT_FOUND,"RESOURCE_NOT_FOUND",e.getMessage(),r,List.of());}
 @ExceptionHandler(ConflictException.class) ResponseEntity<ApiErrorResponse> conflict(ConflictException e,HttpServletRequest r){return error(HttpStatus.CONFLICT,"RESOURCE_CONFLICT",e.getMessage(),r,List.of());}
 @ExceptionHandler(IllegalArgumentException.class) ResponseEntity<ApiErrorResponse> invalid(IllegalArgumentException e,HttpServletRequest r){return error(HttpStatus.BAD_REQUEST,"INVALID_REQUEST",e.getMessage(),r,List.of());}
 @ExceptionHandler(MethodArgumentNotValidException.class) ResponseEntity<ApiErrorResponse> validation(MethodArgumentNotValidException e,HttpServletRequest r){var fields=e.getBindingResult().getFieldErrors().stream().map(x->new ApiErrorResponse.FieldErrorResponse(x.getField(),x.getDefaultMessage())).toList();return error(HttpStatus.BAD_REQUEST,"VALIDATION_FAILED","Request validation failed",r,fields);}
 @ExceptionHandler(Exception.class) ResponseEntity<ApiErrorResponse> internal(Exception e,HttpServletRequest r){return error(HttpStatus.INTERNAL_SERVER_ERROR,"INTERNAL_ERROR","An unexpected error occurred",r,List.of());}
 public static ApiErrorResponse body(HttpStatus s,String code,String message,String path){return new ApiErrorResponse(Instant.now(),s.value(),s.getReasonPhrase(),code,message,path,null,List.of());}
 private ResponseEntity<ApiErrorResponse> error(HttpStatus s,String code,String message,HttpServletRequest r,List<ApiErrorResponse.FieldErrorResponse> fields){return ResponseEntity.status(s).body(new ApiErrorResponse(Instant.now(),s.value(),s.getReasonPhrase(),code,message,r.getRequestURI(),r.getHeader("X-Request-Id"),fields));}
}

