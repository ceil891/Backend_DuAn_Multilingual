package vn.duan.user.dto.response;
import java.util.*;
public record PageResponse<T>(List<T> items,int page,int size,long totalElements,int totalPages){public static <T> PageResponse<T> of(org.springframework.data.domain.Page<T> p){return new PageResponse<>(p.getContent(),p.getNumber(),p.getSize(),p.getTotalElements(),p.getTotalPages());}}
