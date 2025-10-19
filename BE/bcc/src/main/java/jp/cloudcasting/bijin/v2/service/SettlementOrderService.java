package jp.cloudcasting.bijin.v2.service;

import java.util.List;
import jp.cloudcasting.bijin.v2.model.dto.SettlementOrderDetailDto;

public interface SettlementOrderService {
    List<SettlementOrderDetailDto> getSettlementReceipt(Long orderId, String jobToken, String companyName, Long clientId);

    List<SettlementOrderDetailDto> getSettlementOrderCancels(long orderId);
}
