package jp.cloudcasting.bijin.v2.model.query;

import jp.cloudcasting.bijin.v2.model.dto.Pageable;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class SearchJobCancelQuery implements Pageable {

    private String keyword;
    private Boolean isSearch;
    private Boolean chooseOrderId;
    private Boolean chooseProfileCode;
    private Boolean chooseJobId;
    private Integer pageNumber;
    private Integer pageSize;
    private Integer jobCancelStatus = 3;
}
