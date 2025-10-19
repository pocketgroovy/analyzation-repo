package jp.cloudcasting.bijin.common.repository.enterprise;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jp.cloudcasting.bijin.common.entity.enterprise.ClientSummaryCount;

public interface ClientSummaryCountRepository extends JpaRepository<ClientSummaryCount, Long> {

	/**
	 * 配下のアクティブクライアントを取得
	 * 任意のclient.agency_idを指定
	 *
	 * @param agencyId
	 * @return
	 */
	@Query(value = "SELECT COUNT(*) FROM user u INNER JOIN client c ON u.id = c.user_id WHERE agency_id = :agencyId AND u.user_status = 1", nativeQuery = true)
	int countActiveClient(@Param("agencyId") long agencyId);

	/**
	 * 指定月に登録されたクライアント数を取得
	 * user.createdで範囲指定
	 *
	 * @param agencyId
	 * @return
	 */
	@Query(value = "SELECT COUNT(*) FROM user u INNER JOIN client c ON u.id = c.user_id WHERE agency_id = :agencyId AND u.user_status = 1 AND (u.created >= :beginMonth AND u.created < :endMonth)", nativeQuery = true)
	int countNewRegisteredClient(@Param("agencyId") long agencyId, @Param("beginMonth") String beginMonth, @Param("endMonth") String endMonth);

	/**
	 * 募集オファー登録数
     * 指定agency_idを持つclientが作成したオファー数
	 * job.register_datetimeで範囲指定
	 *
	 * @param agencyCode
	 * @return
	 */
	@Query(value = "SELECT COUNT(*) FROM job j INNER JOIN (SELECT user_id FROM client c INNER JOIN user u ON c.user_id = u.id WHERE c.agency_id = :agencyId AND u.user_status = 1) c ON j.client_id = c.user_id WHERE job_type = 0 AND (j.register_datetime >= :beginMonth AND j.register_datetime < :endMonth)", nativeQuery = true)
	int countCreatedJob(@Param("agencyId") long agencyId, @Param("beginMonth") String beginMonth, @Param("endMonth") String endMonth);

	/**
	 * 指名オファー登録数
	 * 指定agency_idを持つclientが作成したオファー数
	 * job.register_datetimeで範囲指定
	 *
	 * @param agencyCode
	 * @return
	 */
	@Query(value = "SELECT COUNT(*) FROM job j INNER JOIN (SELECT user_id FROM client c INNER JOIN user u ON c.user_id = u.id WHERE c.agency_id = :agencyId AND u.user_status = 1) c ON j.client_id = c.user_id WHERE job_type = 1 AND (j.register_datetime >= :beginMonth AND j.register_datetime < :endMonth)", nativeQuery = true)
	int countCreatedOffer(@Param("agencyId") long agencyId, @Param("beginMonth") String beginMonth, @Param("endMonth") String endMonth);

	/**
	 * 指定月に決済された案件数（募集）
	 * settlement_order.register_datetimeで範囲指定
	 *
	 * @param agencyCode
	 * @return
	 */
	/*
	@Query(value = "select count(*) from model m inner join user u on m.user_id = u.id inner join (select profile_code from subscriber s inner join settlement_order so on s.job_id = so.job_id where so.status = 1 and s.subscriber_status = 2 and s.settlement_status = 1) sso on m.profile_code = sso.profile_code where m.agency_code = :agencyCode and u.user_status = 1", nativeQuery = true)
	int countSettledJob(@Param("agencyCode") String agencyCode);

	 */

	/**
	 * 指定月に決済された案件数（指名）
	 * settlement_order.register_datetimeで範囲指定
	 *
	 * @param agencyCode
	 * @return
	 */
	/*
	@Query(value = "select count(*) from (select receiver_id from offer o inner join (select user_id from client c inner join user u on c.user_id = u.id where c.agency_id = :agencyId and u.user_status = 1) c on o.submitter_id = c.user_id inner join settlement_order so on o.id = so.offer_id where so.status = 1 and o.status = 10 group by receiver_id) cnt", nativeQuery = true)
	int countSettledOffer(@Param("agencyId") long agencyId);

	 */

	/**
	 * 指定月に決済されたキャスト人数（募集）
	 * 指定agency_idを持つクライアントが作成したjob配下の中
	 * settlement_order.register_datetimeで範囲指定
     *
	 * @param agencyCode
	 * @return
	 */
	@Query(value = "SELECT COUNT(*) FROM model m INNER JOIN user u ON m.user_id = u.id INNER JOIN (SELECT profile_code FROM subscriber s INNER JOIN settlement_order so ON s.job_id = so.job_id INNER JOIN (SELECT id FROM job j INNER JOIN (SELECT user_id FROM client c INNER JOIN user u ON c.user_id = u.id WHERE c.agency_id = :agencyId AND u.user_status = 1) c ON j.client_id = c.user_id WHERE j.job_type = 0 GROUP BY id) j ON s.job_id = j.id WHERE so.status = 1 AND s.subscriber_status = 2 AND (so.register_datetime >= :beginMonth AND so.register_datetime < :endMonth) ) sso ON m.profile_code = sso.profile_code", nativeQuery = true)
	int countSettledJobCast(@Param("agencyId") long agencyId, @Param("beginMonth") String beginMonth, @Param("endMonth") String endMonth);

	/**
	 * 指定月に決済されたキャスト人数（指名）
	 * 指定agency_idを持つクライアントが作成したjob配下の中
	 * settlement_order.register_datetimeで範囲指定
	 *
	 * @param agencyCode
	 * @return
	 */
	@Query(value = "SELECT COUNT(*) FROM ( SELECT receiver_id FROM job j INNER JOIN offer o ON j.id = o.job_id INNER JOIN ( SELECT user_id FROM client c INNER JOIN user u ON c.user_id = u.id WHERE c.agency_id = :agencyId AND u.user_status = 1 ) c ON o.submitter_id = c.user_id INNER JOIN settlement_order so ON j.id = so.job_id WHERE so.status = 1 AND o.status = 10 AND ( so.register_datetime >= :beginMonth AND so.register_datetime < :endMonth ) ) cnt", nativeQuery = true)
	int countSettledOfferCast(@Param("agencyId") long agencyId, @Param("beginMonth") String beginMonth, @Param("endMonth") String endMonth);

	/**
	 * 指定月に稼働予定があるキャスト人数（募集）
	 * 指定agency_idを持つクライアントが作成したjob配下の中
	 * job.work_start_datetimeで範囲指定
	 *
	 * @param agencyCode
	 * @return
	 */
	@Query(value = "SELECT COUNT(*) FROM (SELECT s.profile_code FROM subscriber s INNER JOIN model m ON s.profile_code = m.profile_code INNER JOIN (SELECT id FROM job j INNER JOIN (SELECT user_id FROM client c INNER JOIN user u ON c.user_id = u.id WHERE c.agency_id = :agencyId AND u.user_status = 1) c ON j.client_id = c.user_id WHERE j.approval_status = 2 AND (j.work_start_datetime >= :beginMonth AND j.work_start_datetime < :endMonth) GROUP BY id) cj ON s.job_id = cj.id WHERE s.subscriber_status = 2 AND s.settlement_status = 1 ) cnt", nativeQuery = true)
	int countWillWorkJobCast(@Param("agencyId") long agencyId, @Param("beginMonth") String beginMonth, @Param("endMonth") String endMonth);

	/**
	 * 指定月に稼働予定があるキャスト人数（指名）
	 * 指定agency_idを持つクライアントが作成したjob配下の中
	 * job.work_start_datetimeで範囲指定
	 *
	 * @param agencyCode
	 * @return
	 */
	@Query(value = "SELECT COUNT(*) FROM ( SELECT o.id FROM offer o INNER JOIN client c ON o.submitter_id = c.user_id INNER JOIN user u ON u.id = o.submitter_id INNER JOIN job j ON o.submitter_id = j.client_id WHERE c.agency_id = :agencyId AND j.approval_status = 2 AND o.status = 10 AND u.user_status = 1 AND ( j.work_start_datetime >= :beginMonth AND j.work_start_datetime < :endMonth ) GROUP BY o.id ) cnt", nativeQuery = true)
	int countWillWorkOfferCast(@Param("agencyId") long agencyId, @Param("beginMonth") String beginMonth, @Param("endMonth") String endMonth);
}
