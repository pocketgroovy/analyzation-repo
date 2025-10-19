package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.CCOfferType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface CCOfferTypeRepository extends JpaRepository<CCOfferType, Long>, JpaSpecificationExecutor<CCOfferType> {

    @Query(value = "SELECT cot.id,cot.offer_type_id FROM cc_offer_type cot WHERE cot.offer_type_id = :offerTypeId", nativeQuery = true)
    List<CCOfferType> getListCCOfferType(@Param("offerTypeId") long offerTypeId);

    @Modifying(clearAutomatically = true)
    @Transactional
    @Query(value = "delete from cc_offer_type where offer_type_id = :offerTypeId", nativeQuery = true)
    void deleteCCOfferTypeByOfferTypeId(@Param("offerTypeId") long offerTypeId);
}
