package jp.cloudcasting.bijin.v2.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public interface Pageable {
    @Schema(description = "First page is 1", example = "1")
    Integer getPageNumber();

    @Schema(description = "Default page size is 20", example = "20")
    Integer getPageSize();
}
