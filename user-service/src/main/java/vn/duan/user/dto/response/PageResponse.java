package vn.duan.user.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(name = "PageResponse", description = "A page of results with zero-based page metadata.")
public record PageResponse<T>(
        @Schema(description = "Items in this page") List<T> items,
        @Schema(description = "Zero-based page index", example = "0") int page,
        @Schema(description = "Requested page size", example = "20") int size,
        @Schema(description = "Total matching items", example = "135") long totalElements,
        @Schema(description = "Total pages", example = "7") int totalPages
) {
    public static <T> PageResponse<T> of(org.springframework.data.domain.Page<T> page) {
        return new PageResponse<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }
}
