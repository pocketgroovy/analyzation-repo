package jp.cloudcasting.bijin.v2.repository;

import java.util.Date;
import java.util.List;
import jp.cloudcasting.bijin.common.entity.Offer;
import jp.cloudcasting.bijin.v2.model.dto.PaymentDetailDto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface PaymentDetailRepository extends JpaRepository<Offer, Long> {
    String GET_PAYMENT_DETAIL =
        "SELECT new jp.cloudcasting.bijin.v2.model.dto.PaymentDetailDto(" +
        "j.id, j.jobName, j.jobToken, j.jobType, j.approvalDate, " +
        "CASE WHEN j.jobType = 0 THEN COALESCE(j.serviceCastFee, 1) ELSE COALESCE(o.serviceCastFee, 1) END, " +
        "j.appearanceFee, j.clientName, COALESCE(op.operationStartDatetime, j.workStartDatetime), " +
        "c.url, c2.castFeeRatio, s.id, o.id, COALESCE(op.operationEndDatetime, j.workEndDatetime), " +
        "CASE WHEN m.organizerId IS NULL THEN b.accountHolderName ELSE ob.accountHolderName END," +
        "CASE WHEN m.organizerId IS NULL THEN b.accountHolderNameKana ELSE ob.accountHolderNameKana END," +
        "CASE WHEN m.organizerId IS NULL THEN b.accountNameType ELSE ob.accountNameType END," +
        "CASE WHEN m.organizerId IS NULL THEN b.taxCode ELSE ob.taxCode END," +
        "CASE WHEN m.organizerId IS NULL THEN b.encryptionKey ELSE ob.encryptionKey END," +
        "u.name, m.profileCode, m.organizerId, COALESCE(i.increaseType, i2.increaseType) as increaseType, " +
        "COALESCE(i.id, i2.id), COALESCE(i.addFee, i2.addFee), COALESCE(i.increaseFlag, i2.increaseFlag)," +
        "COALESCE(i.increaseCondition, i2.increaseCondition), COALESCE(i.updateOrderId, i2.updateOrderId)) " +
        "FROM Job j " +
        "JOIN Client c ON j.clientId = c.userId " +
        "LEFT JOIN Subscriber s ON j.id = s.job.id " +
        "LEFT JOIN Offer o ON j.id = o.job.id " +
        "LEFT JOIN IncreaseRemuneration i ON s.id = i.subscriber.id AND j.jobType = 0 AND i.castAcknowledgmentFlag = 1 AND i.adminApprovalFlag = 1 AND i.updateOrderId IS NOT NULL " +
        "LEFT JOIN IncreaseRemuneration i2 ON o.id = i2.offer.id AND j.jobType = 1 AND i2.castAcknowledgmentFlag = 1 AND i2.adminApprovalFlag = 1 AND i2.updateOrderId IS NOT NULL " +
        "JOIN Model m ON s.modelId = m.userId OR o.talent.userId = m.userId " +
        "JOIN User u ON u.id = m.userId " +
        "LEFT JOIN Client c2 ON m.organizerId = c2.userId " +
        "LEFT JOIN BankAccountEntity b ON m.organizerId IS NULL AND m.userId = b.id " +
        "LEFT JOIN OrganizerBankAccountEntity ob ON m.organizerId IS NOT NULL AND m.organizerId = ob.userId " +
        "LEFT JOIN OperationDetailEntity op ON j.id = op.jobId AND m.userId = op.castId " +
        "WHERE j.id = :jobId AND m.userId = :modelId";

    @Query(value = GET_PAYMENT_DETAIL)
    List<PaymentDetailDto> getPaymentDetail(long jobId, long modelId);

    @Query(
        value = "SELECT r.registerDatetime FROM Report r WHERE (r.subscriber.id = :id OR r.offer.id = :id) AND r.reporterType = 2"
    )
    Date getRegisterDatetime(long id);
}
