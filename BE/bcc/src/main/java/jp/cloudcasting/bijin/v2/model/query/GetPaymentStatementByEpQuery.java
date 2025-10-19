package jp.cloudcasting.bijin.v2.model.query;

import jp.cloudcasting.bijin.v2.model.dto.Pageable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GetPaymentStatementByEpQuery implements Pageable {
    private Integer pageNumber;
    private Integer pageSize;
}
