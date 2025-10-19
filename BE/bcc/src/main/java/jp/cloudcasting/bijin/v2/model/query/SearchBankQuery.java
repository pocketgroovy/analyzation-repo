package jp.cloudcasting.bijin.v2.model.query;

import jp.cloudcasting.bijin.v2.model.dto.Pageable;
import lombok.Data;
import org.springdoc.api.annotations.ParameterObject;

@Data
@ParameterObject
public class SearchBankQuery implements Pageable {

    private String fullWidthKana;

    private Integer pageNumber;

    private Integer pageSize;
}
