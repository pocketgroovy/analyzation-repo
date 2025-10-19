package jp.cloudcasting.bijin.common.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jp.cloudcasting.bijin.common.entity.AllianceHasOfferType;

import java.util.List;
import java.util.Optional;

public interface AllianceHasOfferTypeRepository extends JpaRepository<AllianceHasOfferType, Long>, JpaSpecificationExecutor<AllianceHasOfferType> {

    @Query(value = "SELECT a.id,a.name,a.subdomain,CASE WHEN a.id IN (SELECT aot.alliance_id FROM alliance_offer_type aot WHERE aot.offer_type_id = :offerTypeId) THEN 1 ELSE 0 END AS has_offer_type FROM alliance a WHERE a.status = 1", nativeQuery = true)
    List<AllianceHasOfferType> getAllianceByOfferTypeId(@Param("offerTypeId") long offerTypeId);
}
