package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.OfferForMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OfferForMessageRepository extends JpaRepository<OfferForMessage, Long>, JpaSpecificationExecutor<OfferForMessage> {
    @Query("SELECT o FROM OfferForMessage o WHERE o.id = :offerId")
    OfferForMessage findVersionByOfferId(@Param("offerId") long offerId);
}
