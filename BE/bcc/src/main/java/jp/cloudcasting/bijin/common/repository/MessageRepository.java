package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.Message;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigInteger;
import java.util.List;
import java.util.Optional;

/**
 * Message テーブルリポジトリ
 */
public interface MessageRepository extends JpaRepository<Message, Long>, JpaSpecificationExecutor<Message>{	
	//応募案件の未読メッセージ数を取得
	@Query("SELECT COUNT(m) FROM Message m WHERE m.receiverId = :userId AND m.receiverType = 1 AND m.subscriber IS NOT EMPTY AND m.readFlg = 0")
	int numUnreadMessagesModelByClientId(@Param("userId") long userId);

	//最初のクライアントが送ったメッセージを取得(募集)
	@Query(value = "SELECT * FROM message WHERE receiver_id = :subscriberId AND subscriber_id = :subscriberId ORDER BY id ASC LIMIT 1", nativeQuery = true)
	Optional<Message> findFirstClientMessage(@Param("subscriberId") long subscriberId);

	//最初のクライアントが送ったメッセージへのキャストの返答メッセージを取得(募集)
	@Query(value = "SELECT * FROM message WHERE id >= :clientMessageId AND receiver_id = :clientId AND subscriber_id = :subscriberId ORDER BY id ASC LIMIT 1", nativeQuery = true)
	Optional<Message> findModelFirstResponseMessage(@Param("clientMessageId") long clientMessageId, @Param("clientId")long clientId, @Param("subscriberId") long subscriberId);

	//最初のクライアントが送ったメッセージを取得(指名)
	@Query(value = "SELECT * FROM message WHERE receiver_id = :userId AND offer_id = :offerId ORDER BY id ASC LIMIT 1", nativeQuery = true)
	Optional<Message> findFirstClientMessageForOffer(@Param("userId") long userId, @Param("offerId") long offerId);

	//最初のクライアントが送ったメッセージへのキャストの返答メッセージを取得(指名)
	@Query(value = "SELECT * FROM message WHERE id >= :clientMessageId AND receiver_id = :clientId AND offer_id = :offerId ORDER BY id ASC LIMIT 1", nativeQuery = true)
	Optional<Message> findModelFirstResponseMessageForOffer(@Param("clientMessageId") long clientMessageId, @Param("clientId")long clientId, @Param("offerId") long offerId);

	//キャストがメッセージをやりとりした募集オファーごとの件数を取得。募集オファーの場合は、senderIdにsubscriberIdが登録されているため、m.subscriber.modelIdを参照
	@Query("SELECT COUNT(m) FROM Message m WHERE m.subscriber IS NOT NULL AND m.subscriber.model.userId = :userId GROUP BY m.subscriber.id")
	List<Long> countSendMessagePerSubscriber(@Param("userId") long userId);

	//キャストがメッセージをやりとりした指名オファーごとの件数を取得。
	@Query("SELECT COUNT(m) FROM Message m WHERE m.offer IS NOT NULL AND m.senderId = :userId GROUP BY m.offer.id")
	List<Long> countSendMessagePerOffer(@Param("userId") long userId);
	
    // get unread offer messages for specific model
    @Query(value = "SELECT COUNT(*) FROM message m LEFT JOIN offer o ON o.id = m.offer_id WHERE m.read_flg = 0 AND m.receiver_id = :userId AND ( o.status = 2 OR o.status >= 6 AND o.status <= 10 ) AND m.receiver_type >= 2",nativeQuery = true)
    int numUnreadOfferMessages(@Param("userId") long userId);
    
    // オファーIDに紐づく最新のメッセージを取得
    @Query(value = "SELECT * FROM message WHERE offer_id = :offerId ORDER BY sender_datetime DESC LIMIT 1", nativeQuery = true)
    Message findLatestMessageInOffer(@Param("offerId") long offerId);
    
    // subscriber IDに紐づく最新のメッセージを取得
    @Query(value = "SELECT * FROM message WHERE subscriber_id = :subscriberId ORDER BY sender_datetime DESC LIMIT 1", nativeQuery = true)
    Message findLatestMessageInSubscriber(@Param("subscriberId") long subscriberId);

	/* 削除対象Messageを削除（募集） */
	@Modifying(clearAutomatically = true)
	@Transactional
	@Query(value = "DELETE m FROM message m inner join ("
			+ "SELECT s.id from subscriber s inner join "
			+ "(SELECT id FROM job WHERE approval_status=0 AND register_datetime < DATE_FORMAT(now() - interval 90 day,'%Y%m%d') AND job_type=0) j "
			+ "on j.id = s.job_id) su "
			+ "on su.id = m.subscriber_id"
			, nativeQuery = true)
	void deletePastMessageIntoSubscriber();

	/* 削除対象Messageを削除（指定） */
	@Modifying(clearAutomatically = true)
	@Transactional
	@Query(value = "DELETE m FROM message m inner join ("
			+ "SELECT o.id from offer o inner join "
			+ "(SELECT id FROM job WHERE approval_status=0 AND register_datetime < DATE_FORMAT(now() - interval 90 day,'%Y%m%d') AND job_type=1) j "
			+ "on j.id = o.job_id) oo "
			+ "on oo.id = m.offer_id"
			, nativeQuery = true)
	void deletePastMessageIntoOffer();
	
    @Query(value = "SELECT MAX(id) id FROM message m WHERE (m.offer_id IN (:offerIds) OR m.subscriber_id IN (:subscriberIds)) AND m.display_flag != 1 GROUP BY m.subscriber_id,m.offer_id" , nativeQuery = true)
    List<BigInteger> findMessageIdListByOfferAndSubscriber(@Param("offerIds") List<BigInteger> offerIds, @Param("subscriberIds") List<BigInteger> subscriberIds);
    
    @Query(value = "SELECT MAX(id) id FROM message m WHERE m.offer_id IN (:offerIds) and m.display_flag != 1 GROUP BY m.offer_id" , nativeQuery = true)
    List<BigInteger> findMessageIdListByOffer(@Param("offerIds") List<BigInteger>  offerIds);
    
    @Query(value = "SELECT MAX(id) id FROM message m WHERE m.subscriber_id IN (:subscriberIds) and m.display_flag != 1 GROUP BY m.subscriber_id" , nativeQuery = true)
    List<BigInteger> findMessageIdListBySubscriber(@Param("subscriberIds") List<BigInteger>  subscriberIds);
}
