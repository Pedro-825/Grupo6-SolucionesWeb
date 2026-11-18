package com.upn.mantenia.DTO;

import org.springframework.data.domain.Page;

import java.util.List;

/**
 * Respuesta paginada generica. Se prepara en la version simple y se usa a
 * partir de la version compleja con paginacion real.
 */
public record PageResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last
) {
    public static <T> PageResponse<T> desde(Page<T> p) {
        return new PageResponse<>(
                p.getContent(),
                p.getNumber(),
                p.getSize(),
                p.getTotalElements(),
                p.getTotalPages(),
                p.isFirst(),
                p.isLast()
        );
    }
}
