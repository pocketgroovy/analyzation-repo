package jp.cloudcasting.bijin.common.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import jp.cloudcasting.bijin.common.entity.CommonMessage;

/**
 * CommonMessage テーブルリポジトリ
 */
public interface CommonMessagesRepository extends JpaRepository<CommonMessage, Integer>, JpaSpecificationExecutor<CommonMessage> {

    @Query("SELECT cm FROM CommonMessage cm WHERE cm.id = :messageId")
    CommonMessage findOneById(@Param("messageId") int messageId);

    /**
     * 任意の送信者・受信者間のメッセージを全て取得
     *
     * @param senderId
     * @param receiverId
     * @return
     */
    @Query("SELECT cm FROM CommonMessage cm WHERE cm.senderUserId IN (:senderId, :receiverId) AND cm.receiverUserId IN (:receiverId, :senderId) ORDER BY cm.createdAt ASC")
    List<CommonMessage> findThread(@Param("senderId") long senderId, @Param("receiverId") long receiverId);

}
