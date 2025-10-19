package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.SubscriberForMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SubscriberForMessageRepository extends JpaRepository<SubscriberForMessage, Long>, JpaSpecificationExecutor<SubscriberForMessage> {
    @Query("SELECT s FROM SubscriberForMessage s WHERE s.id = :subcriberId")
    SubscriberForMessage findVersionById(@Param("subcriberId") long subcriberId);
}
