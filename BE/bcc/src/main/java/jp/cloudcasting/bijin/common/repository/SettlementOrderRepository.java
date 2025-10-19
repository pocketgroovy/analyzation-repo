package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.SettlementOrder;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * service テーブルリポジトリ
 */
public interface SettlementOrderRepository extends JpaRepository<SettlementOrder, Long>, JpaSpecificationExecutor<SettlementOrder> {
    int countByJobId(long jobId);
    int countByOfferId(long offerId);
	/* 決済機能のCSV出力 */
	@Query("SELECT s FROM SettlementOrder s WHERE s.job IS NOT NULL AND (s.creditCompanyName IS NULL OR s.creditCompanyName != 'dummy')")
	List<SettlementOrder> completedOrderAll();

	/* 未完了決済数の取得　　　*/
	@Query(value = "SELECT COUNT(s.order_id) FROM settlement_order s "
			+ " LEFT JOIN job j ON s.job_id=j.id "
			+ " LEFT JOIN offer o ON s.offer_id=o.id "
			+ " LEFT JOIN job jo ON o.job_id=jo.id "
			+ "WHERE ((j.client_id=:userId "
			+ " AND j.report_flag=0 AND now() > j.work_end_datetime AND j.approval_status = 2) "
			+ "OR (o.submitter_id=:userId "
			+ " AND jo.report_flag=0 AND now() > jo.work_end_datetime AND jo.approval_status = 2)) "
			,nativeQuery = true)
	long numUncompleteSettlement(@Param("userId") long userId);

	/*　事務局決済の総数 */
	@Query("SELECT count(s) FROM SettlementOrder s WHERE (creditCompanyName is null OR creditCompanyName<>:dummy) ")
	long numSettlementOrderCount(@Param("dummy") String dummy);
	
	/* jobIdでSettlementOrderのシステム手数料無料の人数を集計 */
	@Query(value = "SELECT COALESCE(sum(s.matching_commission_free_count),0) FROM settlement_order s WHERE s.job_Id =:jobId AND s.add_settlement_flag = 0 ",nativeQuery = true)
	long matchingCommissionFreeCount(@Param("jobId") long jobId);

    /* 追加決済でシステム利用料無料対象から外れたキャスト数を取得 */
    @Query(value = "SELECT COUNT(*) FROM settlement_order s WHERE s.job_Id =:jobId AND s.add_settlement_flag = 1 AND s.matching_commission_free_count = 0 ",nativeQuery = true)
    long chengeMatchingCommissionFreeCount(@Param("jobId") long jobId);

    /* キャスト明細一覧を取得 */
    @Query(value="SELECT *,(CASE s.add_settlement_flag WHEN 1 THEN s.transaction_datetime ELSE j.work_end_datetime END) AS order_time FROM settlement_order s LEFT JOIN job j ON j.id = s.job_id WHERE s.order_id IN(:orderIds) AND j.approval_status = 2 ORDER BY order_time DESC", nativeQuery = true)
    List<SettlementOrder> findSettlementOrderPageByOrderIdsOrderDesc(@Param("orderIds") List<Long> orderIds);

    /* キャスト明細一覧を取得 */
    @Query(value="SELECT *,(CASE s.add_settlement_flag WHEN 1 THEN s.transaction_datetime ELSE j.work_end_datetime END) AS order_time FROM settlement_order s LEFT JOIN job j ON j.id = s.job_id WHERE s.order_id IN(:orderIds) AND j.approval_status = 2 ORDER BY order_time ASC", nativeQuery = true)
    List<SettlementOrder> findSettlementOrderPageByOrderIdsOrderAsc(@Param("orderIds") List<Long> orderIds);

    /* 決済履歴 「すべて」の件数取得 */
    @Query(value = "SELECT COUNT(1) FROM settlement_order so INNER JOIN job j ON so.job_id = j.id WHERE j.client_id = :clientId", nativeQuery = true)
    Integer countAll(@Param("clientId") long clientId);

    /* 決済履歴 「稼働前」の件数取得 */
    @Query(value = "SELECT COUNT(1) FROM settlement_order so INNER JOIN job j ON so.job_id = j.id WHERE j.client_id = :clientId AND j.work_start_datetime > now()", nativeQuery = true)
    Integer countPreOperation(@Param("clientId") long clientId);

    /* 決済履歴 「未評価」の件数取得 */
    @Query(value = "SELECT COUNT(1) FROM settlement_order so INNER JOIN job j ON so.job_id = j.id WHERE j.client_id = :clientId AND j.work_start_datetime <= now() AND so.add_settlement_flag = 0 AND j.report_flag = 0", nativeQuery = true)
    Integer countEvaluationBefore(@Param("clientId") long clientId);

    /* 決済履歴 「完了」の件数取得 */
    @Query(value = "SELECT COUNT(1) FROM settlement_order so INNER JOIN job j ON so.job_id = j.id WHERE j.client_id = :clientId AND j.report_flag = 1", nativeQuery = true)
    Integer countEnd(@Param("clientId") long clientId);

    @Query("select so.paymentType from SettlementOrder so where so.job.id = :jobId and so.addSettlementFlag = false")
    Byte getPaymentTypeByJobId(@Param("jobId") Long jobId);

    @Query(value = "SELECT CASE WHEN cps.id IS NOT NULL THEN 1 WHEN pps.id IS NOT NULL THEN 1 ELSE 0 END AS is_paid_job " +
            "FROM settlement_order so " +
            "LEFT JOIN cast_payment_statement cps ON cps.settlement_id = so.order_id " +
            "LEFT JOIN prod_payment_statement pps ON pps.payment_id = so.order_id " +
            "WHERE so.job_id =:jobId AND (cps.id IS NOT NULL OR pps.id IS NOT NULL) LIMIT 1", nativeQuery = true)
    Byte getPaidStatusByJobId(@Param("jobId") Long jobId);
}
