package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.ModelItemsCount;
import jp.cloudcasting.bijin.portal.dto.ModelItemsCountDto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


/**
 * model テーブルリポジトリ
 */
public interface ModelItemsCountRepository extends JpaRepository<ModelItemsCount, Long>, JpaSpecificationExecutor<ModelItemsCount> {

    /**
     * 指定ユーザーIDのEntityを取得
     *
     * @param id
     * @return
     */
    //Hblab 20210113 start
    @Query(value = "SELECT m.user_id, um.unread_messages, uo.unread_offer_message, rj.received_jobs, ro.received_offers, nc.not_completed_jobs, nco.not_completed_offers, rcm.unread_messages_product "
    //Hblab 20210113 end
            + " FROM model m "
            + " INNER JOIN user u ON m.user_id = u.id "
            + " INNER JOIN (SELECT :profileCode AS profile_code, COUNT(*) as unread_messages FROM message m LEFT JOIN subscriber s ON s.id = m.subscriber_id WHERE s.subscriber_status IN (2, 3) AND m.read_flg = 0 AND s.profile_code = :profileCode AND m.receiver_type >= 2) um on m.profile_code = um.profile_code "
            + " INNER JOIN (SELECT :userId AS receiver_id, count(*) AS unread_offer_message FROM message m LEFT JOIN offer o ON o.id = m.offer_id WHERE m.receiver_id = :userId AND m.read_flg = 0  AND o.receiver_id = :userId AND o.status >= 6 AND o.status <= 10 AND m.receiver_type >= 2) uo ON uo.receiver_id = m.user_id "
            + " INNER JOIN (SELECT :profileCode AS profile_code, count(*) AS received_jobs FROM subscriber s WHERE s.profile_code = :profileCode AND s.subscriber_status = 2) rj ON m.profile_code = rj.profile_code "
            + " INNER JOIN (SELECT :userId AS receiver_id, count(*) AS received_offers FROM offer o WHERE o.receiver_id = :userId AND o.status = 10) ro ON m.user_id = ro.receiver_id "
            + " INNER JOIN (SELECT :profileCode AS profile_code, COUNT(*) AS not_completed_jobs FROM subscriber s WHERE s.profile_code = :profileCode AND ((s.subscriber_status = 2 AND s.settlement_order_id IS NOT NULL AND (SELECT COUNT(*) FROM report r WHERE r.subscriber_id = s.id) <> 2) OR s.subscriber_status = 0 OR s.subscriber_status = 3)) nc on m.profile_code = nc.profile_code "
            + " INNER JOIN (SELECT :userId as receiver_id, COUNT(*) as not_completed_offers FROM offer o WHERE o.receiver_id = :userId AND ((o.status = 10 AND (SELECT COUNT(*) FROM report r WHERE r.offer_id = o.id) <> 2) OR o.status = 6 OR o.status = 7 OR o.status = 8 OR o.status = 9)) nco ON m.user_id = nco.receiver_id "
            //Hblab 20210113 start : Query get message send by production
            + " INNER JOIN (SELECT :userId AS receiver_user_id, count(*) AS unread_messages_product FROM common_messages cm WHERE cm.receiver_user_id = :userId AND cm.has_read = 0) rcm ON m.user_id = rcm.receiver_user_id"
            //Hblab 20210113 end
            , nativeQuery = true)
    ModelItemsCount findOneBy(@Param("userId") long userId, @Param("profileCode") String profileCode);
   
}