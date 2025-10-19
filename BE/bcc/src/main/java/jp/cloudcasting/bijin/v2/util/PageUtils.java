package jp.cloudcasting.bijin.v2.util;

import jp.cloudcasting.bijin.v2.model.dto.PageDto;
import jp.cloudcasting.bijin.v2.model.dto.PageMetadata;
import jp.cloudcasting.bijin.v2.model.dto.Pageable;
import lombok.experimental.UtilityClass;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

@UtilityClass
public class PageUtils {

    public static <T> PageDto<T> toPageDto(Page<T> p) {
        return new PageDto<>(p.getContent(), toMetadata(p));
    }

    public static PageMetadata toMetadata(Page<?> p) {
        return PageMetadata
            .builder()
            .pageNumber(p.getNumber() + 1)
            .pageSize(p.getSize())
            .total(p.getTotalElements())
            .build();
    }

    public static org.springframework.data.domain.Pageable toDataPageable(Pageable p) {
        Integer n = p.getPageNumber();
        if (n == null || n < 1) {
            n = 1;
        }
        Integer s = p.getPageSize();
        if (s == null || s < 1) {
            s = 20;
        }
        return PageRequest.of(n - 1, s);
    }
}
