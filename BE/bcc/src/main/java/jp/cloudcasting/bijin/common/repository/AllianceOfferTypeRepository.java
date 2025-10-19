package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.AllianceOfferType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface AllianceOfferTypeRepository extends JpaRepository<AllianceOfferType, Long>, JpaSpecificationExecutor<AllianceOfferType> {

    @Modifying(clearAutomatically = true)
    @Transactional
    @Query(value = "delete from alliance_offer_type where offer_type_id = :offerTypeId and alliance_id = :allianceId", nativeQuery = true)
    void deleteAllianceOfferTypeByOfferTypeId(@Param("offerTypeId") long offerTypeId, @Param("allianceId") long allianceId);
}
