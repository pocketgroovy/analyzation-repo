package jp.cloudcasting.bijin.v2.service.impl;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import javax.persistence.EntityManager;
import javax.persistence.Tuple;
import jp.cloudcasting.bijin.common.entity.IncreaseRemuneration;
import jp.cloudcasting.bijin.common.entity.SettlementOrder;
import jp.cloudcasting.bijin.common.enums.IncreaseType.IncreaseRemunerationType;
import jp.cloudcasting.bijin.common.enums.UsageCorporateAbbreviation.UsageCorporateAbbreviationType;
import jp.cloudcasting.bijin.common.exception.BCCEntityNotFoundException;
import jp.cloudcasting.bijin.common.repository.IncreaseRemunerationRepository;
import jp.cloudcasting.bijin.common.repository.JobRepository;
import jp.cloudcasting.bijin.common.repository.OfferRepository;
import jp.cloudcasting.bijin.common.repository.SettlementOrderRepository;
import jp.cloudcasting.bijin.common.repository.SubscriberRepository;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import jp.cloudcasting.bijin.v2.client.cci.CciProperties;
import jp.cloudcasting.bijin.v2.model.dto.*;
import jp.cloudcasting.bijin.v2.model.enums.JobType;
import jp.cloudcasting.bijin.v2.repository.PaymentDetailRepository;
import jp.cloudcasting.bijin.v2.service.JobCancelService;
import jp.cloudcasting.bijin.v2.service.PaymentService;
import jp.cloudcasting.bijin.v2.service.SettlementOrderService;
import jp.cloudcasting.bijin.v2.util.DateTimeUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final EntityManager entityManager;
    private final SettlementOrderRepository settlementOrderRepository;
    private final IncreaseRemunerationRepository increaseRemunerationRepository;
    private final SubscriberRepository subscriberRepository;
    private final OfferRepository offerRepository;
    private final SettlementOrderService settlementOrderService;
    private final JobCancelService jobCancelService;
    private final CciProperties cciProperties;
    private final PaymentDetailRepository paymentDetailRepository;
    private final JobRepository jobRepository;

    private static final String GET_PAYMENT_CONFIRMATION =
        "select so.orderId as orderId," +
        "j.id as jobId," +
        "so.transactionDatetime as transactionDatetime," +
        "j.jobName as jobName," +
        "j.applicantCount as applicantCount," +
        "j.jobType as jobType," +
        "so.count as count," +
        "j.workStartDatetime as workStartDatetime," +
        "j.workEndDatetime as workEndDatetime," +
        "so.paymentType as paymentType," +
        "so.creditCompanyName as creditCompanyName," +
        "so.remuneration as remuneration," +
        "coalesce(so.addFeeTotal, 0) as addFeeTotal," +
        "so.accountType as accountType," +
        "so.matchingCommissionFreeCount as matchingCommissionFreeCount," +
        "so.overMatchingCommissionCost as overMatchingCommissionCost," +
        "so.invoiceAmount as invoiceAmount," +
        "so.matchingCommissionCost as matchingCommissionCost," +
        "j.clientId as clientId," +
        "u.name as clientName," +
        "a.subdomain as subdomain," +
        "c.corporateAbbreviation as corporateAbbreviation," +
        "c.usageCorporateAbbreviation as usageCorporateAbbreviation," +
        "so.addSettlementFlag as addSettlementFlag, " +
        "so.increaseType as increaseType " +
        "from SettlementOrder so join Job j on j.id = so.job.id " +
        "JOIN User u ON j.clientId = u.id " +
        "JOIN Client c ON j.clientId = c.userId " +
        "LEFT JOIN Alliance a ON u.allianceId = a.id ";

    @Override
    public PaymentConfirmationDto getPaymentConfirmation(String encodedOrderId) {
        String sql = GET_PAYMENT_CONFIRMATION;
        sql += "where so.orderId = :orderId ";
        long orderId = decodeOrderId(encodedOrderId);
        int countCancelByCast = 0, countCanCelByClient = 0;
        Tuple typedQuery = entityManager
            .createQuery(sql, Tuple.class)
            .setParameter("orderId", orderId)
            .getSingleResult();

        List<SubscriberPaymentDetailDto> subscribers = getOrderSubscriberList(orderId);

        List<JobCancelResponseDto> jobCancelResponseDtos = jobCancelService.findJobCancelByStatusAndOrderId(
            (byte) 1,
            orderId
        );
        List<CastPaymentCancelDto> cancelByCastDetails = jobCancelService.getCancelByCast(jobCancelResponseDtos);
        List<CastPaymentCancelDto> cancelByClientDetails = jobCancelService.getCancelByClient(jobCancelResponseDtos);
        countCancelByCast = cancelByCastDetails.size();
        countCanCelByClient = cancelByClientDetails.size();
        Date lastDateCanCel = null;
        if (!jobCancelResponseDtos.isEmpty()) {
            lastDateCanCel =
                DateTimeUtils.toDate(jobCancelResponseDtos.get(jobCancelResponseDtos.size() - 1).getUpdatedAt());
        }
        List<SettlementOrderDetailDto> settlementOrders = settlementOrderService.getSettlementOrderCancels(orderId);

        return toPaymentConfirmationDto(
            typedQuery,
            subscribers,
            settlementOrders,
            jobCancelResponseDtos,
            lastDateCanCel,
            countCancelByCast,
            countCanCelByClient,
            cancelByCastDetails,
            cancelByClientDetails
        );
    }

    private PaymentConfirmationDto toPaymentConfirmationDto(
        Tuple tuple,
        List<SubscriberPaymentDetailDto> subscribers,
        List<SettlementOrderDetailDto> settlementOrderCancels,
        List<JobCancelResponseDto> jobCancels,
        Date lastDateCanCel,
        int countCancelByCast,
        int countCancelByClient,
        List<CastPaymentCancelDto> cancelByCastDetails,
        List<CastPaymentCancelDto> cancelByClientDetails
    ) {
        Boolean addSettlementFlag = tuple.get("addSettlementFlag", Boolean.class);
        Integer matchingCommissionCost = tuple.get("matchingCommissionCost", Integer.class);
        Integer count = tuple.get("count", Integer.class);
        Integer overMatchingCommissionCost = tuple.get("overMatchingCommissionCost", Integer.class);
        Long matchingCommissionFreeCount = tuple.get("matchingCommissionFreeCount", Long.class);
        Integer remuneration = tuple.get("remuneration", Integer.class);
        Long addFeeTotal = tuple.get("addFeeTotal", Long.class);
        Date transactionDatetime = tuple.get("transactionDatetime", Date.class);
        int remainCount = count - countCancelByCast - countCancelByClient;
        if (remainCount <= 0) {
            overMatchingCommissionCost = 0;
        }
        long totalSystemUsageFee = calcTotalSystemUsageFee(
            matchingCommissionCost,
            count,
            overMatchingCommissionCost,
            countCancelByCast,
            countCancelByClient,
            addSettlementFlag
        );

        long totalRemunerationForCast = calcTotalRemunerationForCast(
            remuneration,
            count,
            addFeeTotal,
            countCancelByCast,
            countCancelByClient
        );

        long systemUsageFeeDiscounted = calcSystemUsageFeeDiscounted(
            matchingCommissionCost,
            matchingCommissionFreeCount,
            count,
            countCancelByCast,
            countCancelByClient,
            addSettlementFlag
        );

        boolean isStartCCInvoice = cciProperties.isStartCCInvoice(tuple.get("workStartDatetime", Date.class));

        long totalCancel = calTotalCancel(settlementOrderCancels);

        long amountNotIncludeTax = calcPaymentAmountNotIncludeTax(
            remuneration,
            remainCount,
            matchingCommissionCost,
            addFeeTotal,
            overMatchingCommissionCost,
            totalCancel,
            matchingCommissionFreeCount
        );
        String clientName = "";
        String userName = tuple.get("clientName", String.class);
        String corporateAbbreviation = tuple.get("corporateAbbreviation", String.class);
        Byte usageCorporateAbbreviation = tuple.get("usageCorporateAbbreviation", Byte.class);

        if (Objects.isNull(usageCorporateAbbreviation) || usageCorporateAbbreviation == UsageCorporateAbbreviationType.NONE.getValue()) {
            clientName = userName;
        } else if (usageCorporateAbbreviation == UsageCorporateAbbreviationType.NAME_AFTER.getValue()) {
            clientName = corporateAbbreviation + userName;
        } else if (usageCorporateAbbreviation == UsageCorporateAbbreviationType.NAME_BEFORE.getValue()) {
            clientName = userName + corporateAbbreviation;
        }

        PaymentConfirmationDto dto = new PaymentConfirmationDto();

        dto.setOrderId(tuple.get("orderId", Long.class));
        dto.setJobToken(
            BigIntObfuscator.obfuscateForJobId(tuple.get("jobId", Long.class), tuple.get("jobType", Byte.class))
        );
        dto.setTransactionDatetime(tuple.get("transactionDatetime", Date.class));
        dto.setJobName(tuple.get("jobName", String.class));
        dto.setApplicantCount(tuple.get("applicantCount", Short.class));
        dto.setJobType(tuple.get("jobType", Byte.class));
        dto.setCount(tuple.get("count", Integer.class));
        dto.setWorkStartDatetime(tuple.get("workStartDatetime", Date.class));
        dto.setWorkEndDatetime(tuple.get("workEndDatetime", Date.class));
        dto.setPaymentType(tuple.get("paymentType", Byte.class));
        dto.setCreditCompanyName(tuple.get("creditCompanyName", String.class));
        dto.setAccountType(tuple.get("accountType", Byte.class));
        dto.setTotalRemunerationForCast(totalRemunerationForCast);
        dto.setTotalSystemUsageFee(totalSystemUsageFee);
        dto.setPaymentAmountNotIncludeTax(amountNotIncludeTax);
        dto.setPaymentAmountIncludeTax(calcPaymentAmountIncludeTax(amountNotIncludeTax, transactionDatetime));

        dto.setInvoiceAmount((int) (dto.getPaymentAmountIncludeTax() + dto.getPaymentAmountNotIncludeTax()));
        dto.setSubscribers(subscribers);
        dto.setClientId(tuple.get("clientId", Long.class));
        dto.setSystemUsageFeeDiscounted(systemUsageFeeDiscounted);
        dto.setIsStartCCInvoice(isStartCCInvoice);
        dto.setAddSettlementFlag(tuple.get("addSettlementFlag", Boolean.class));
        dto.setOverMatchingCommissionCost(overMatchingCommissionCost);
        dto.setSettlementOrderCancels(settlementOrderCancels);
        dto.setJobCancels(jobCancels);
        dto.setLastDateCanCel(lastDateCanCel);
        dto.setCountCancelByCast(countCancelByCast);
        dto.setCountCancelByClient(countCancelByClient);
        dto.setMatchingCommissionFreeCount(matchingCommissionFreeCount);
        dto.setIncreaseType(tuple.get("increaseType", Byte.class));
        dto.setCancelByCastDetails(cancelByCastDetails);
        dto.setCancelByClientDetails(cancelByClientDetails);
        dto.setClientName(clientName);
        dto.setSubdomain(tuple.get("subdomain", String.class));

        return dto;
    }

    /**
     * Get subscriber list in payment details
     * @param orderId
     * @return
     */
    private List<SubscriberPaymentDetailDto> getOrderSubscriberList(Long orderId) {
        List<SubscriberPaymentDetailDto> list = new ArrayList<>();
        SettlementOrder order = getSettlementOrderEntity(orderId);
        if (order.getAddSettlementFlag()) {
            IncreaseRemuneration entity = getIncreaseRemunerationByOrderId(orderId);
            if (entity.getSubscriber() != null) {
                list.add(new SubscriberPaymentDetailDto(entity.getSubscriber()));
            } else {
                list.add(new SubscriberPaymentDetailDto(entity.getOffer()));
            }
        } else {
            if (order.getJob().getJobType() == JobType.JOB.getValue()) {
                list =
                    subscriberRepository
                        .findBySettlementOrderId(orderId)
                        .stream()
                        .map(SubscriberPaymentDetailDto::new)
                        .collect(Collectors.toList());
            } else {
                list =
                    offerRepository
                        .findBySettlementOrderId(orderId)
                        .stream()
                        .map(SubscriberPaymentDetailDto::new)
                        .collect(Collectors.toList());
            }
        }
        return list;
    }

    private static Long calcTotalRemunerationForCast(
        int remuneration,
        int count,
        long addFeeTotal,
        int countByCast,
        int countByClient
    ) {
        return ((long) remuneration * (count - countByCast - countByClient)) + addFeeTotal;
    }

    private static long calcTotalSystemUsageFee(
        int matchingCommissionCost,
        int count,
        int overMatchingCommissionCost,
        int countByCast,
        int countByClient,
        Boolean addSettlementFlag
    ) {
        if (addSettlementFlag) {
            return overMatchingCommissionCost;
        }
        return (
            (long) matchingCommissionCost *
            Math.max(count - countByCast - countByClient, 0) +
            overMatchingCommissionCost
        );
    }

    private long calcPaymentAmountIncludeTax(long amountNotIncludeTax, Date transactionDatetime) {
        return (long) Math.floor(amountNotIncludeTax * getConsumptionTax(transactionDatetime));
    }

    private static Long decodeOrderId(String encodedOrderId) {
        String decodedKey = new String(Base64.getDecoder().decode(encodedOrderId));
        String[] keys = decodedKey.split("-");
        String decodedId = keys[0];
        return new Long(decodedId);
    }

    private SettlementOrder getSettlementOrderEntity(long orderId) {
        return settlementOrderRepository
            .findById(orderId)
            .orElseThrow(() ->
                new BCCEntityNotFoundException(String.format("Settlement Order not found. orderId %s", orderId))
            );
    }

    private IncreaseRemuneration getIncreaseRemunerationByOrderId(long orderId) {
        IncreaseRemuneration entity = increaseRemunerationRepository.findByOrderId(orderId);
        if (entity == null) {
            throw new BCCEntityNotFoundException(
                String.format("Increase Remuneration not found with orderId %s", orderId)
            );
        }
        return entity;
    }

    /**
     * 指定日時から消費税を返す。
     * （過去の案件の税率も一律に変更しないように）
     */
    public float getConsumptionTax(Date transactionDatetime) {
        // 入力日付
        LocalDateTime inputDate = DateTimeUtils.toLocalDateTime(transactionDatetime);
        // 基準日付
        LocalDateTime compareDate = LocalDateTime.of(2019, 8, 30, 0, 0, 0);
        if (inputDate != null && inputDate.isBefore(compareDate)) {
            return 0.08f;
        }
        return 0.1f;
    }

    private static long calcSystemUsageFeeDiscounted(
        int matchingCommissionCost,
        Long matchingCommissionFreeCount,
        int count,
        int countCanCelByCast,
        int countCancelByClient,
        Boolean addSettlementFlag
    ) {
        if (addSettlementFlag) {
            return 0;
        }
        return (
            matchingCommissionCost *
            calcMatchingCommissionFreeAccount(
                matchingCommissionFreeCount,
                count,
                countCanCelByCast,
                countCancelByClient
            )
        );
    }

    private static long calcMatchingCommissionFreeAccount(
        Long matchingCommissionFreeCount,
        int count,
        int countCanCelByCast,
        int countCancelByClient
    ) {
        if (count - countCanCelByCast - countCancelByClient - matchingCommissionFreeCount < 0) {
            return count - countCanCelByCast - countCancelByClient;
        }
        return matchingCommissionFreeCount;
    }

    private static long calcPaymentAmountNotIncludeTax(
        Integer remuneration,
        int remainCount,
        Integer matchingCommissionCost,
        Long addFeeTotal,
        Integer overMatchingCommissionCost,
        Long totalCancel,
        Long matchingCommissionFreeCount
    ) {
        return (
            ((long) remuneration * remainCount) +
            (matchingCommissionCost * (remainCount - calcAvailable(remainCount, matchingCommissionFreeCount))) +
            addFeeTotal +
            overMatchingCommissionCost +
            totalCancel
        );
    }

    private static long calcAvailable(int remainCount, Long matchingCommissionFreeCount) {
        return Math.min(matchingCommissionFreeCount, remainCount);
    }

    private static long calTotalCancel(List<SettlementOrderDetailDto> settlementOrders) {
        return settlementOrders.stream().mapToLong(x -> x.getRemuneration()).sum();
    }

    @Override
    public PaymentDetailDto getPaymentDetail(long jobId, long modelId) {
        List<PaymentDetailDto> results = paymentDetailRepository.getPaymentDetail(jobId, modelId);
        if (CollectionUtils.isEmpty(results)) {
            return null;
        }

        PaymentDetailDto paymentDetail = results.get(0);
        paymentDetail.setIsStartCCInvoice(cciProperties.isStartCCInvoice(paymentDetail.getRegisterDateTime()));

        calcData(paymentDetail);

        // Get list increase remuneration for payment detail
        List<IncreaseRemunerationDto> remunerations = new ArrayList<>();

        for (PaymentDetailDto dto : results) {
            if (dto.getRemunerationId() != null) {
                remunerations.add(toIncreaseRemunerationDto(dto));
            }
        }

        remunerations =
                remunerations
                        .stream()
                        .sorted(Comparator.comparingLong(IncreaseRemunerationDto::getRemunerationId))
                        .collect(Collectors.toList());

        paymentDetail.setIncreaseRemunerations(remunerations);
        paymentDetail.setTransactionDatetime(getPaymentTransactionTimeByCast(jobId, jobRepository.getJobtype(jobId), modelId));

        return paymentDetail;
    }

    private Date getPaymentTransactionTimeByCast(Long jobId, byte jobType, Long modelId) {
        if (jobType == Constants.Job.Jobtype.SUBSCRIBE) {
            return subscriberRepository.getPaymentTransactionTimeByCast(jobId, modelId);
        }
        return offerRepository.getPaymentTransactionTimeByCast(jobId, modelId);
    }

    private void calcData(PaymentDetailDto dto) {
        dto.setRemuneration(
                calcRemuneration(dto.isHasTaxCode(), dto.getAppearanceFee(), (byte) 0)
        );
        dto.setServiceFee(calcFee(dto.getAppearanceFee(), dto.getServiceCastFee()));
        dto.setBalance(dto.getRemuneration() - dto.getServiceFee());
    }

    private static IncreaseRemunerationDto toIncreaseRemunerationDto(PaymentDetailDto dto) {
        float remuneration = calcRemuneration(dto.isHasTaxCode(), dto.getAddFee(), dto.getIncreaseType());
        float serviceFee;
        if (dto.getIncreaseType() == IncreaseRemunerationType.ACTUAL_COST.getTypeNumber()) {
            serviceFee = 0;
        } else {
            serviceFee = calcFee(
                    dto.getAddFee(),
                    dto.getServiceCastFee()
            );
        }

        return IncreaseRemunerationDto
                .builder()
                .remunerationId(dto.getRemunerationId())
                .addFee(dto.getAddFee())
                .increaseFlag(dto.getIncreaseFlag())
                .increaseCondition(dto.getIncreaseCondition())
                .updateOrderId(dto.getUpdateOrderId())
                .remuneration(remuneration)
                .serviceFee(serviceFee)
                .balance(remuneration - serviceFee)
                .increaseType(dto.getIncreaseType())
                .build();
    }

    private static float calcRemuneration(
            boolean hasTaxCode,
            int appearanceFee,
            byte increaseType
    ) {
        int balance;
        if (increaseType == IncreaseRemunerationType.ACTUAL_COST.getTypeNumber()) {
            return appearanceFee;
        }
        if (hasTaxCode) {
            balance = (int) (appearanceFee * (1 + Constants.Common.TAX / 100));
        } else {
            balance = appearanceFee;
        }

        return balance;
    }

    private static float calcFee(
            int appearanceFee,
            float serviceCastFee
    ) {
        return (int) (appearanceFee * serviceCastFee * (1 + Constants.Common.TAX / 100));
    }
}
