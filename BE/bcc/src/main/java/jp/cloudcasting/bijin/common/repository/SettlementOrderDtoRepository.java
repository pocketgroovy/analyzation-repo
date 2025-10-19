package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.portal.dto.SettlementOrderAdminDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Created by s-okyu on 2017/08/23.
 */
public interface SettlementOrderDtoRepository{
	Page<SettlementOrderAdminDto> findByList(int pageNumber, int pageSize, Integer settlementType, Integer paymentType, String clientName, String kanaClientName, String jobCode, String castName, String sortColumn, String sortOrder, String jobName, String orderId, String profileCode, Integer startAmount, Integer endAmount, String startDate, String endDate, Byte cancelType);
}