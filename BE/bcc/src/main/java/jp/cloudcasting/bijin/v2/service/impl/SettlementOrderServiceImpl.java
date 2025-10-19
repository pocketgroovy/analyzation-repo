package jp.cloudcasting.bijin.v2.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import jp.cloudcasting.bijin.common.entity.SettlementOrder;
import jp.cloudcasting.bijin.common.exception.BCCEntityNotFoundException;
import jp.cloudcasting.bijin.common.repository.SettlementOrderRepository;
import jp.cloudcasting.bijin.portal.service.ClientService;
import jp.cloudcasting.bijin.v2.model.dto.JobCancelResponseDto;
import jp.cloudcasting.bijin.v2.model.dto.SettlementOrderDetailDto;
import jp.cloudcasting.bijin.v2.model.enums.CancelType;
import jp.cloudcasting.bijin.v2.repository.JobCancelRepository;
import jp.cloudcasting.bijin.v2.repository.SettlementCancelItemRepository;
import jp.cloudcasting.bijin.v2.service.SettlementOrderService;
import jp.cloudcasting.bijin.v2.util.DateTimeUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.SerializationUtils;
import org.springframework.stereotype.Service;

@Service("SettlementOrderService")
@RequiredArgsConstructor
public class SettlementOrderServiceImpl implements SettlementOrderService {

    private final SettlementOrderRepository settlementOrderRepository;
    private final ClientService clientService;
    private final JobCancelRepository jobCancelRepository;

    @Override
    public List<SettlementOrderDetailDto> getSettlementReceipt(Long orderId, String jobToken, String companyName, Long clientId) {
        if (orderId != null) {
            SettlementOrder settlementOrder = getSettlementOrderEntity(orderId);
            List<SettlementOrderDetailDto> results = getSettlementOrders(orderId, jobToken, companyName, clientId);
            results.removeIf(e -> e.getCancelType() == 1 && Objects.nonNull(e.getCancelRate()) && e.getCancelRate() == 0);
            int count = results.size() + 1;
            for (SettlementOrderDetailDto dto : results) {
                dto.setIssueNumber(
                    clientService.getIssueNumber(jobToken, settlementOrder.getOrderId().toString(), count)
                );
                count--;
            }

            results.add(toSettlementOrderDetailDto(settlementOrder, count, jobToken, companyName, clientId));

            return results;
        }
        return null;
    }

    private List<SettlementOrderDetailDto> getSettlementOrders(long orderId, String jobToken, String companyName, Long clientId) {
        List<SettlementOrderDetailDto> results = new ArrayList<>();
        SettlementOrder settlementOrder = getSettlementOrderEntity(orderId);
        List<JobCancelResponseDto> jobCancelResponseDtos = jobCancelRepository.findJobCancelByStatusAndOrderId(
            (byte) 1,
            orderId
        );

        int currentFreeCount = settlementOrder.getCount() - jobCancelResponseDtos.size();
        int existFreeCount = (int) (settlementOrder.getMatchingCommissionFreeCount() - currentFreeCount);
        SettlementOrderDetailDto dto;
        SettlementOrderDetailDto invoiceCancel = null;

        for (int i = jobCancelResponseDtos.size() - 1; i >= 0; i--) {
            JobCancelResponseDto jobCancel = jobCancelResponseDtos.get(i);
            dto = new SettlementOrderDetailDto(settlementOrder);

            dto.setCount(1);
            dto.setCancelDate(DateTimeUtils.toDate(jobCancel.getUpdatedAt()));
            dto.setCancelReason(jobCancel.getReason());
            dto.setOverMatchingCommissionCost(0);
            dto.setJobName(settlementOrder.getJob().getJobName());
            dto.setCompanyName(companyName);
            dto.setJobToken(jobToken);
            dto.setCancelType(jobCancel.getType());
            dto.setClientId(clientId);

            if (jobCancel.getType() == CancelType.CLIENT.getValue()) {
                // Receipt Cancel
                handleRemunerationCancelByClient(jobCancel.getRate(), existFreeCount, settlementOrder, dto);

                invoiceCancel = SerializationUtils.clone(dto);
            }
            // Receipt refund
            handleRefundRemunerationCancelByClient(existFreeCount, settlementOrder, dto);

            results.add(SerializationUtils.clone(dto));

            // Push Receipt Cancel After Receipt refund
            if (ObjectUtils.isNotEmpty(invoiceCancel)) {
                results.add(invoiceCancel);
                invoiceCancel = null;
            }

            existFreeCount--;
        }

        return results;
    }

    private SettlementOrder getSettlementOrderEntity(long orderId) {
        return settlementOrderRepository
            .findById(orderId)
            .orElseThrow(() ->
                new BCCEntityNotFoundException(String.format("Settlement Order not found. orderId %s", orderId))
            );
    }

    @Override
    public List<SettlementOrderDetailDto> getSettlementOrderCancels(long orderId) {
        List<SettlementOrderDetailDto> settlementOrderDetails = new ArrayList<>();
        SettlementOrder settlementOrder = getSettlementOrderEntity(orderId);
        List<JobCancelResponseDto> jobCancelResponseDtos = jobCancelRepository.findJobCancelByStatusAndOrderId(
            (byte) 1,
            orderId
        );

        SettlementOrderDetailDto dto;
        int currentFreeCount = settlementOrder.getCount() - jobCancelResponseDtos.size();
        int existFreeCount = (int) (settlementOrder.getMatchingCommissionFreeCount() - currentFreeCount);

        for (int i = jobCancelResponseDtos.size() - 1; i >= 0; i--) {
            JobCancelResponseDto jobCancel = jobCancelResponseDtos.get(i);
            dto = new SettlementOrderDetailDto(settlementOrder);

            dto.setCount(1);
            dto.setCancelDate(DateTimeUtils.toDate(jobCancel.getUpdatedAt()));
            dto.setCancelReason(jobCancel.getReason());
            dto.setOverMatchingCommissionCost(0);
            dto.setJobName(settlementOrder.getJob().getJobName());
            dto.setCancelRate(jobCancel.getRate());
            dto.setCancelType(jobCancel.getType());

            if (jobCancelResponseDtos.get(i).getType() == CancelType.CLIENT.getValue()) { // Cancel by client
                handleRemunerationCancelByClient(jobCancel.getRate(), existFreeCount, settlementOrder, dto);
                dto.setCancelRate(jobCancel.getRate());

                settlementOrderDetails.add(dto);
            }

            existFreeCount--;
        }
        return settlementOrderDetails;
    }

    private SettlementOrderDetailDto toSettlementOrderDetailDto(
        SettlementOrder settlementOrder,
        int numberReceipt,
        String jobToken,
        String companyName,
        Long clientId
    ) {
        String jobName = settlementOrder.getJob().getJobName();
        String issueNumber = clientService.getIssueNumber(
            jobToken,
            settlementOrder.getOrderId().toString(),
            numberReceipt
        );
        SettlementOrderDetailDto settlementOrderDetailDto = new SettlementOrderDetailDto(settlementOrder);
        settlementOrderDetailDto.setIssueNumber(issueNumber);
        settlementOrderDetailDto.setCompanyName(companyName);
        settlementOrderDetailDto.setJobName(jobName);
        settlementOrderDetailDto.setJobToken(jobToken);
        settlementOrderDetailDto.setClientId(clientId);
        return settlementOrderDetailDto;
    }

    private void handleRemunerationCancelByClient(
        Integer ratePercent,
        int existFreeCount,
        SettlementOrder settlementOrder,
        SettlementOrderDetailDto dto
    ) {
        if (ratePercent == null) {
            ratePercent = 0;
        }
        int remuneration = settlementOrder.getRemuneration();
        if (!settlementOrder.getAddSettlementFlag()) { // Order Remuneration
            if (existFreeCount > 0) {
                dto.setMatchingCommissionFreeCount(1);
                remuneration = remuneration * ratePercent / 100;
            } else {
                dto.setMatchingCommissionFreeCount(0);
                remuneration = (remuneration + settlementOrder.getMatchingCommissionCost()) * ratePercent / 100;
            }
        } else { // Order Increase Remuneration
            if (settlementOrder.getOverMatchingCommissionCost() == 0) {
                dto.setMatchingCommissionFreeCount(1);
                remuneration = remuneration * ratePercent / 100;
            } else {
                dto.setOverMatchingCommissionCost(settlementOrder.getOverMatchingCommissionCost());
                dto.setMatchingCommissionFreeCount(0);
                remuneration = (remuneration + settlementOrder.getOverMatchingCommissionCost()) * ratePercent / 100;
            }
        }

        dto.setCancelRate(ratePercent);
        dto.setRemuneration(remuneration);
        dto.setInvoiceType(1);

        calcSettlementInvoice(dto);
    }

    private void handleRefundRemunerationCancelByClient(
        int existFreeCount,
        SettlementOrder settlementOrder,
        SettlementOrderDetailDto dto
    ) {
        dto.setRemuneration(settlementOrder.getRemuneration());
        dto.setCancelRate(null);

        if (!settlementOrder.getAddSettlementFlag()) { // Order Remuneration
            dto.setOverMatchingCommissionCost(0);
            if (existFreeCount > 0) {
                dto.setMatchingCommissionFreeCount(1);
                dto.setMatchingCommissionCost(settlementOrder.getMatchingCommissionCost());
            } else {
                dto.setMatchingCommissionFreeCount(0);
            }
        } else { // Order Increase Remuneration
            dto.setMatchingCommissionCost(settlementOrder.getMatchingCommissionCost());
            dto.setMatchingCommissionFreeCount(1);
            if (settlementOrder.getOverMatchingCommissionCost() != 0) {
                dto.setOverMatchingCommissionCost(settlementOrder.getOverMatchingCommissionCost());
            }
        }
        dto.setCancelRate(null);
        dto.setInvoiceType(2);

        calcSettlementInvoice(dto);
    }

    private void calcSettlementInvoice(SettlementOrderDetailDto dto) {
        int subTotal = (int) (
            (dto.getRemuneration() * dto.getCount()) + //remuneration
            ((dto.getCount() - dto.getMatchingCommissionFreeCount()) * dto.getMatchingCommissionCost()) + //System usage fee
            dto.getOverMatchingCommissionCost() //Additional system usage fee
        );

        int consumptionTaxCode = (int) (subTotal / 0.1);

        dto.setConsumptionTaxCost(consumptionTaxCode);
        dto.setInvoiceAmount(subTotal + consumptionTaxCode);
    }
}
