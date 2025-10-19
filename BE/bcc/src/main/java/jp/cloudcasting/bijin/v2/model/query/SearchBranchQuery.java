package jp.cloudcasting.bijin.v2.model.query;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.v2.model.dto.Pageable;
import lombok.Data;
import org.hibernate.validator.constraints.Length;
import org.springdoc.api.annotations.ParameterObject;

@Data
@ParameterObject
public class SearchBranchQuery implements Pageable {

    @NotBlank
    @Length(max = 4)
    @Pattern(regexp = Constants.Input.REGEXP_NUMERIC)
    private String bankCode;

    private String fullWidthKana;

    private Integer pageNumber;

    private Integer pageSize;
}
