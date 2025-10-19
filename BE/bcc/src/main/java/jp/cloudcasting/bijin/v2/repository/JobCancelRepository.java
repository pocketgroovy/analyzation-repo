package jp.cloudcasting.bijin.v2.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import jp.cloudcasting.bijin.common.entity.ClientSettlement;
import jp.cloudcasting.bijin.v2.entity.JobCancelEntity;
import jp.cloudcasting.bijin.v2.model.dto.IJobCancelInfo;
import jp.cloudcasting.bijin.v2.model.dto.JobCancelResponseDto;
import jp.cloudcasting.bijin.v2.model.dto.ModelCancelDto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JobCancelRepository extends JpaRepository<JobCancelEntity, Long> {
    String GET_SETTLEMENT_NORMAL =
        "SELECT rs.jobId, rs.modelId, rs.orderId, rs.addSettlementFlag FROM\n" +
        "(\n" +
        "SELECT j.id jobId, s.model_id modelId, so.order_id orderId, IF(so.add_settlement_flag = 1, 'true', false) addSettlementFlag FROM job j \n" +
        "JOIN subscriber s ON j.id = s.job_id\n" +
        "JOIN settlement_order so ON so.order_id = s.settlement_order_id\n" +
        "WHERE j.id = :jobId AND s.model_id IN (:modelIds)\n" +
        "UNION \n" +
        "SELECT j.id jobId, o.receiver_id modelId, so.order_id, IF(so.add_settlement_flag = 1, 'true', false) addSettlementFlag from job j \n" +
        "JOIN offer o ON j.id = o.job_id \n" +
        "JOIN settlement_order so ON so.order_id = o.settlement_order_id\n" +
        "WHERE j.id = :jobId AND o.receiver_id IN (:modelIds)) AS rs ";

    String GET_SETTLEMENT_INCREASE =
        " SELECT rs.jobId, rs.modelId, rs.orderId, rs.addSettlementFlag FROM\n" +
        "(\n" +
        "SELECT so.job_id jobId, s.model_id modelId, so.order_id orderId, IF(so.add_settlement_flag = 1, 'true', false) addSettlementFlag \n" +
        "FROM increase_remuneration ir\n" +
        "JOIN settlement_order so ON ir.update_order_id = so.order_id\n" +
        "JOIN subscriber s ON s.id = ir.subscriber_id \n" +
        "WHERE so.job_id = :jobId AND s.model_id IN (:modelIds)\n" +
        "UNION\n" +
        "SELECT so.job_id jobId, o.receiver_id modelId, so.order_id orderId, IF(so.add_settlement_flag = 1, 'true', false) addSettlementFlag \n" +
        "FROM increase_remuneration ir\n" +
        "JOIN settlement_order so ON ir.update_order_id = so.order_id\n" +
        "JOIN offer o ON o.id = ir.offer_id \n" +
        "WHERE so.job_id = :jobId AND o.receiver_id IN (:modelIds)) AS rs ";

    @Query(
        value = "SELECT new java.lang.Boolean(count(*) > 0) FROM Job j " +
        "LEFT JOIN Subscriber s ON j.id = s.job.id " +
        "LEFT JOIN Offer o ON j.id = o.job.id " +
        "JOIN SettlementOrder so ON j.id = so.job.id AND so.addSettlementFlag = 0 " +
        "AND s.settlementOrderId = so.orderId OR o.settlementOrderId = so.orderId " +
        "WHERE j.id = :jobId AND (s.modelId IN (:modelIds) OR o.userByReceiverId.id IN (:modelIds))"
    )
    boolean jobIsPaid(Long jobId, List<Long> modelIds);

    @Query(
        value = "SELECT new java.lang.Boolean(count(*) > 0) FROM Job j\n" +
        "LEFT JOIN Subscriber s ON j.id = s.job.id\n" +
        "LEFT JOIN Offer o ON j.id = o.job.id\n" +
        "JOIN Model m ON m.userId = s.modelId OR o.userByReceiverId.id = m.userId " +
        "WHERE j.id = :jobId AND m.profileCode IN (:profilesCode) "
    )
    boolean profileCodeExitInJob(Long jobId, List<String> profilesCode);

    @Query(
        value = "SELECT jc.order_type addSettlementFlag, jc.job_id jobId, jc.order_id orderId, jc.model_id modelId, jc.status " +
        "FROM job_cancel jc " +
        "JOIN (SELECT max(jc2.id) as id FROM job_cancel jc2 " +
        "      WHERE jc2.job_id = :jobId AND jc2.model_id IN (:modelIds) " +
        "      GROUP BY jc2.job_id, jc2.model_id, jc2.order_id, jc2.order_type" +
        " ) AS rs ON jc.id = rs.id",
        nativeQuery = true
    )
    List<IJobCancelInfo> getJobCancelInfo(Long jobId, List<Long> modelIds);

    @Query(value = GET_SETTLEMENT_NORMAL + "UNION" + GET_SETTLEMENT_INCREASE, nativeQuery = true)
    List<IJobCancelInfo> getJobInfo(Long jobId, List<Long> modelIds);

    @Query(
        "SELECT new jp.cloudcasting.bijin.v2.model.dto.ModelCancelDto(jc.orderId, jc.modelId, jc.status, so.addSettlementFlag) " +
        "FROM SettlementOrder so " +
        "JOIN JobCancelEntity jc ON so.orderId = jc.orderId WHERE so.job.id = :jobId"
    )
    List<ModelCancelDto> getModelCancelInJob(long jobId);

    @Query(
        "SELECT cs FROM Job j JOIN JobCancelEntity jc ON j.id = jc.jobId JOIN Client c ON j.clientId = c.userId JOIN ClientSettlement cs ON cs.clientId = c.userId WHERE j.id = :jobId"
    )
    Optional<ClientSettlement> findByJobId(Long jobId);

    @Query(
        value = "SELECT new java.lang.Boolean(count(*) > 0) FROM JobCancelEntity jc WHERE jc.jobId = :jobId AND jc.modelId = :modelId AND jc.status IN (:status) AND jc.orderType = 0 "
    )
    boolean checkJobCancel(Long jobId, Long modelId, ArrayList<Byte> status);

    @Query(
        value = "SELECT new jp.cloudcasting.bijin.v2.model.dto.JobCancelResponseDto(jc, m.profileCode, u.name) " +
        "FROM JobCancelEntity jc JOIN SettlementOrder o ON o.orderId = jc.orderId JOIN Model m ON m.userId = jc.modelId JOIN User u ON m.userId = u.id WHERE jc.status = :status " +
        "AND o.orderId= :orderId ORDER BY jc.updatedAt"
    )
    List<JobCancelResponseDto> findJobCancelByStatusAndOrderId(Byte status, Long orderId);

    @Query(
        value = "SELECT jc.model_id, jc.type\n" +
        "FROM job_cancel jc\n" +
        "JOIN (SELECT max(jc2.id) as id FROM job_cancel jc2\n" +
        "\t  WHERE jc2.job_id = :jobId AND jc2.model_id IN (:modelIds) AND jc2.order_type = 0 AND jc2.status = 1\n" +
        "\t  GROUP BY jc2.job_id, jc2.model_id, jc2.order_id, jc2.order_type) AS rs ON jc.id = rs.id",
        nativeQuery = true
    )
    List<Object[]> getCancelType(Long jobId, List<Long> modelIds);

    List<JobCancelEntity> findJobCancelEntitiesByOrderIdAndStatus(Long jobId, Byte status);

    @Query(value = "select * from job_cancel jc where jc.order_id = :orderId and jc.status = 1 order by jc.updated_at", nativeQuery = true)
    List<JobCancelEntity> getByOrderIdAndApproved(@Param("orderId") Long orderId);

    @Query(value = "select count(1) from job_cancel jc join settlement_cancel_item sci on jc.id = sci.job_cancel_id join settlement_order so on sci.order_id = so.order_id where jc.job_id = :jobId and jc.model_id = :modelId and so.add_settlement_flag = 0 and jc.status = 1", nativeQuery = true)
    int countCancelAllByCast(@Param("modelId") Long modelId, @Param("jobId") Long jobId);
}
