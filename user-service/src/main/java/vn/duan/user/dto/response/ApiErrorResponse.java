package vn.duan.user.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.util.List;

@Schema(name = "ApiErrorResponse", description = "Stable API error envelope. Clients should branch on code and fieldErrors.")
public record ApiErrorResponse(
        Instant timestamp,
        int status,
        String error,
        String code,
        String message,
        String path,
        String traceId,
        List<FieldErrorResponse> fieldErrors
) {
    @Schema(name = "FieldErrorResponse")
    public record FieldErrorResponse(
            @Schema(example = "displayName") String field,
            @Schema(example = "must not be blank") String message
    ) {
    }
}
