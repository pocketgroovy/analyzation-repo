package jp.cloudcasting.bijin.v2.service.impl;

import java.math.BigInteger;
import java.util.*;
import java.util.stream.Collectors;
import javax.persistence.EntityManager;
import javax.persistence.Query;

import jp.cloudcasting.bijin.common.enums.IncreaseType.IncreaseRemunerationType;

import jp.cloudcasting.bijin.common.repository.JobRepository;
import jp.cloudcasting.bijin.common.repository.OfferRepository;
import jp.cloudcasting.bijin.common.repository.SubscriberRepository;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.v2.client.cci.CciProperties;
import jp.cloudcasting.bijin.v2.model.dto.IncreaseRemunerationDto;
import jp.cloudcasting.bijin.v2.model.dto.PaymentDetailDto;
import jp.cloudcasting.bijin.v2.repository.PaymentDetailRepository;
import jp.cloudcasting.bijin.v2.service.CastPaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

@Service
@RequiredArgsConstructor
@Slf4j
public class CastPaymentServiceImpl implements CastPaymentService {

    private final EntityManager entityManager;
    @Autowired
    private final PaymentDetailRepository paymentDetailRepository;
    private final CciProperties cciProperties;
    private final SubscriberRepository subscriberRepository;
    private final OfferRepository offerRepository;
    private final JobRepository jobRepository;

    private static final String COUNT_REPORT_JOB_OF_CAST_SQL =
        "select count(r.id)\n" +
        "from subscriber s\n" +
        "         inner join job j ON s.job_id = j.id\n" +
        "         LEFT OUTER JOIN (select * from report where reporter_type <> 1) r ON s.id = r.subscriber_id\n" +
        "         LEFT JOIN (SELECT DISTINCT subscriber_id, 1 as admin_approval_flag, 0 as cast_acknowledgment_flag\n" +
        "                    FROM increase_remuneration\n" +
        "                    where admin_approval_flag = 1\n" +
        "                      AND cast_acknowledgment_flag = 0) ir ON s.id = ir.subscriber_id\n" +
        "where s.profile_code = :profileCode\n" +
        "  AND j.id = :jobId\n" +
        "  AND approval_status NOT IN (3, 4)\n" +
        "  AND s.subscriber_status = 2\n" +
        "  AND settlement_order_id is not null";

    private static final String COUNT_REPORT_OFFER_OF_CAST_SQL =
        "select count(r.id)\n" +
        "FROM offer o\n" +
        "         inner join job j\n" +
        "                    ON o.job_id = j.id\n" +
        "         LEFT OUTER JOIN (SELECT * FROM report WHERE reporter_type <> 1) r ON o.id = r.offer_id\n" +
        "         LEFT JOIN (SELECT DISTINCT offer_id, 1 as admin_approval_flag, 0 as cast_acknowledgment_flag\n" +
        "                    FROM increase_remuneration\n" +
        "                    WHERE admin_approval_flag = 1\n" +
        "                      AND cast_acknowledgment_flag = 0) ir ON o.id = ir.offer_id\n" +
        "WHERE o.receiver_id = :userId\n" +
        "  AND o.id = :jobId\n" +
        "  AND (o.status <> 6 OR recruitment_start_datetime <= now())\n" +
        "  AND o.status = 10\n" +
        "  AND settlement_order_id is not null";

    @Override
    public boolean checkCastHasReport(Long userId, String profileCode, Long jobId, Byte jobType) {
        String sql = null;
        Query query;
        BigInteger result;
        int resultInteger;
        Map<String, Object> params = new HashMap<>();
        params.put("jobId", jobId);

        if (jobType == 0) {
            sql = COUNT_REPORT_JOB_OF_CAST_SQL;
            params.put("profileCode", profileCode);
        } else if (jobType == 1) {
            sql = COUNT_REPORT_OFFER_OF_CAST_SQL;
            params.put("userId", userId);
        }
        query = entityManager.createNativeQuery(sql);
        params.forEach(query::setParameter);
        result = (BigInteger) query.getSingleResult();
        resultInteger = result.intValue();

        return resultInteger > 0;
    }

    public PaymentDetailDto getPaymentDetail(long jobId, long modelId, boolean isComplete) {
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
            calcRemuneration(dto.isInProduction(), dto.isHasTaxCode(), dto.getAppearanceFee(), dto.getCastFeeRatio())
        );
        dto.setServiceFee(
            calcFee(
                dto.isInProduction(),
                dto.isHasTaxCode(),
                dto.getAppearanceFee(),
                dto.getCastFeeRatio(),
                dto.getServiceCastFee()
            )
        );
        dto.setBalance(dto.getRemuneration() - dto.getServiceFee());
    }

    private static IncreaseRemunerationDto toIncreaseRemunerationDto(PaymentDetailDto dto) {
        Float remuneration = calcRemuneration(
            dto.isInProduction(),
            dto.isHasTaxCode(),
            dto.getAddFee(),
            dto.getCastFeeRatio()
        );
        float serviceFee;
        if (dto.getIncreaseType() == IncreaseRemunerationType.ACTUAL_COST.getTypeNumber()) {
            serviceFee = 0;
            remuneration = (float) dto.getAddFee();
        } else {
            serviceFee = calcFee(
                    dto.isInProduction()
                    ,dto.isHasTaxCode()
                    ,dto.getAddFee()
                    ,dto.getCastFeeRatio()
                    ,dto.getServiceCastFee()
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
        boolean inProduction,
        boolean hasTaxCode,
        int appearanceFee,
        float castFeeRatio
    ) {
        int balance;
        if (inProduction) {
            if (hasTaxCode) {
                balance = (int) (appearanceFee * (1 + Constants.Common.TAX / 100) * castFeeRatio);
            } else {
                balance = (int) (appearanceFee * castFeeRatio);
            }
        } else {
            if (hasTaxCode) {
                balance = (int) (appearanceFee * (1 + Constants.Common.TAX / 100));
            } else {
                balance = appearanceFee;
            }
        }

        return balance;
    }

    private static float calcFee(
        boolean inProduction,
        boolean hasTaxCode,
        int appearanceFee,
        float castFeeRatio,
        float serviceCastFee
    ) {
        int fee;
        if (inProduction) {
            fee = (int) (appearanceFee * castFeeRatio * serviceCastFee * (1 + Constants.Common.TAX / 100));
        } else {
            fee = (int) (appearanceFee * serviceCastFee * (1 + Constants.Common.TAX / 100));
        }

        return fee;
    }
}
