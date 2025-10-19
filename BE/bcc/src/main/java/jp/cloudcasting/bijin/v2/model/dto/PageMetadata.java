package jp.cloudcasting.bijin.v2.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class PageMetadata implements Pageable {

    Integer pageNumber;

    Integer pageSize;

    @Schema(example = "1000")
    Long total;
}
