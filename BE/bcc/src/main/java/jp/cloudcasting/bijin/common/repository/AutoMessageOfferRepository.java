package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.AutoMessageOffer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface AutoMessageOfferRepository extends JpaRepository<AutoMessageOffer, Long>, JpaSpecificationExecutor<AutoMessageOffer> {
    AutoMessageOffer findByOfferIdAndOfferStatus(Long offerId, Byte offerStatus);

    @Query(value = "select auto_message from auto_message_offer where offer_id = :offerId and offer_status = :offerStatus", nativeQuery = true)
    String findAutoMessageOfferByOfferIdAndOfferStatus(@Param("offerId") Long offerId, @Param("offerStatus") Byte offerStatus);

    @Query("select a.receiverType from AutoMessageOffer a where a.offerId = :offerId and a.offerStatus = :offerStatus")
    Byte findReceiverTypeByOfferIdAndOfferStatus(@Param("offerId") Long offerId, @Param("offerStatus") Byte offerStatus);
}
