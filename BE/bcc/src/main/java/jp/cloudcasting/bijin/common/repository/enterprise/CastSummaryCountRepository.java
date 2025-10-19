package jp.cloudcasting.bijin.common.repository.enterprise;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import jp.cloudcasting.bijin.common.entity.enterprise.CastSummaryCount;

public interface CastSummaryCountRepository extends JpaRepository<CastSummaryCount, Long> {

	/**
	 * アクティブキャスト数を取得
	 *
	 * @param agencyCode
	 * @return
	 */
	@Query(value = "SELECT COUNT(*) FROM model m INNER JOIN user u ON m.user_id = u.id WHERE m.agency_code = :agencyCode AND u.user_status = 1", nativeQuery = true)
	int countActiveCast(@Param("agencyCode") String agencyCode);

	/**
	 * 指定月に登録されたキャスト数を取得
	 * user.createdで範囲指定
	 *
	 * @param agencyCode
	 * @return
	 */
	@Query(value = "SELECT COUNT(*) FROM user u INNER JOIN model m ON u.id = m.user_id WHERE u.user_status = 1 AND m.agency_code = :agencyCode AND (u.created >= :beginMonth AND u.created < :endMonth)", nativeQuery = true)
	int countNewRegisteredCast(@Param("agencyCode") String agencyCode, @Param("beginMonth") String beginMonth, @Param("endMonth") String endMonth);

	/**
	 * 指定月にエントリーしたキャスト数を獲得
	 * subscriber.register_datetimeで範囲指定
	 *
	 * @param agencyCode
	 * @return
	 */
	@Query(value = "SELECT COUNT(*) FROM (SELECT m.profile_code FROM model m INNER JOIN user u ON m.user_id = u.id INNER JOIN subscriber s ON m.profile_code = s.profile_code WHERE m.agency_code = :agencyCode AND u.user_status = 1 AND (s.register_datetime >= :beginMonth AND s.register_datetime < :endMonth) ) cnt", nativeQuery = true)
	int countEnteredCast(@Param("agencyCode") String agencyCode, @Param("beginMonth") String beginMonth, @Param("endMonth") String endMonth);

	/**
	 * 指定月に決済された件数（募集）
	 * settlement_order.register_datetimeで範囲指定
	 *
	 * @param agencyCode
	 * @return
	 */
	@Query(value = "SELECT COUNT(*) FROM ( SELECT sso.jobid FROM model m INNER JOIN user u ON m.user_id = u.id INNER JOIN ( SELECT profile_code, s.job_id as jobid FROM subscriber s INNER JOIN settlement_order so ON s.job_id = so.job_id WHERE so.status = 1 AND s.subscriber_status = 2 AND s.settlement_status = 1 AND ( so.register_datetime >= :beginMonth AND so.register_datetime < :endMonth ) ) sso ON m.profile_code = sso.profile_code WHERE m.agency_code = :agencyCode and u.user_status = 1 GROUP BY sso.jobid ) cnt", nativeQuery = true)
	int countSettledJob(@Param("agencyCode") String agencyCode, @Param("beginMonth") String beginMonth, @Param("endMonth") String endMonth);

	/**
	 * 指定月に決済された件数（指名）
	 * settlement_order.register_datetimeで範囲指定
	 *
	 * @param agencyCode
	 * @return
	 */
	@Query(value = "SELECT COUNT(*) FROM model m INNER JOIN user u ON m.user_id = u.id INNER JOIN ( SELECT o.receiver_id FROM job j INNER JOIN offer o ON j.id = o.job_id INNER JOIN settlement_order so ON j.id = so.job_id WHERE so.status = 1 AND o.status = 10 AND ( so.register_datetime >= :beginMonth AND so.register_datetime < :endMonth ) ) oso ON m.user_id = oso.receiver_id WHERE m.agency_code = :agencyCode AND u.user_status = 1", nativeQuery = true)
	int countSettledOffer(@Param("agencyCode") String agencyCode, @Param("beginMonth") String beginMonth, @Param("endMonth") String endMonth);


	/**
	 * 指定月に決済されたキャスト人数（募集）
	 * settlement_order.register_datetimeで範囲指定
     *
	 * @param agencyCode
	 * @return
	 */
	@Query(value = "SELECT COUNT(*) FROM model m INNER JOIN user u ON m.user_id = u.id INNER JOIN (SELECT profile_code FROM subscriber s INNER JOIN settlement_order so ON s.job_id = so.job_id WHERE so.status = 1 AND s.subscriber_status = 2 AND s.settlement_status = 1 AND (so.register_datetime >= :beginMonth AND so.register_datetime < :endMonth) GROUP BY profile_code) sso ON m.profile_code = sso.profile_code WHERE m.agency_code = :agencyCode AND u.user_status = 1", nativeQuery = true)
	int countSettledJobCast(@Param("agencyCode") String agencyCode, @Param("beginMonth") String beginMonth, @Param("endMonth") String endMonth);

	/**
	 * 指定月に決済されたキャスト人数（指名）
	 * settlement_order.register_datetimeで範囲指定
	 *
	 * @param agencyCode
	 * @return
	 */
	@Query(value = "SELECT COUNT(*) FROM model m INNER JOIN user u ON m.user_id = u.id INNER JOIN (SELECT receiver_id FROM offer o INNER JOIN settlement_order so ON o.id = so.offer_id WHERE so.status = 1 AND o.status = 10 AND (so.register_datetime >= :beginMonth AND so.register_datetime < :endMonth) GROUP BY receiver_id) oso ON m.user_id = oso.receiver_id WHERE m.agency_code = :agencyCode AND u.user_status = 1", nativeQuery = true)
	int countSettledOfferCast(@Param("agencyCode") String agencyCode, @Param("beginMonth") String beginMonth, @Param("endMonth") String endMonth);


	/**
	 * 指定月に稼働予定があるキャスト人数（募集）
	 * job.work_start_datetimeで範囲指定
	 *
	 * @param agencyCode
	 * @return
	 */
	@Query(value = "SELECT COUNT(*) FROM (select s.profile_code FROM subscriber s INNER JOIN model m ON s.profile_code = m.profile_code INNER JOIN job j ON s.job_id = j.id WHERE m.agency_code = :agencyCode AND j.approval_status = 2 AND s.subscriber_status = 2 AND s.settlement_status = 1 AND (j.work_start_datetime >= :beginMonth AND j.work_start_datetime < :endMonth) ) cnt", nativeQuery = true)
	int countWillWorkJobCast(@Param("agencyCode") String agencyCode, @Param("beginMonth") String beginMonth, @Param("endMonth") String endMonth);

	/**
	 * 指定月に稼働予定があるキャスト人数（指名）
	 * job.work_start_datetimeで範囲指定
	 *
	 * @param agencyCode
	 * @return
	 */
	@Query(value = "SELECT COUNT(*) FROM (SELECT receiver_id FROM offer o INNER JOIN model m ON o.receiver_id = m.user_id INNER JOIN user u ON o.receiver_id = u.id INNER JOIN job j ON o.job_id = j.id WHERE m.agency_code = :agencyCode AND j.approval_status = 2 AND o.status = 10 AND u.user_status = 1 AND (j.work_start_datetime >= :beginMonth AND j.work_start_datetime < :endMonth) ) cnt", nativeQuery = true)
	int countWillWorkOfferCast(@Param("agencyCode") String agencyCode, @Param("beginMonth") String beginMonth, @Param("endMonth") String endMonth);
}
