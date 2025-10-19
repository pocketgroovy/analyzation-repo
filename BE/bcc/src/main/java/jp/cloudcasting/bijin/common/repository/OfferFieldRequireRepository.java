package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.OfferFieldRequire;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OfferFieldRequireRepository extends JpaRepository<OfferFieldRequire, Long>, JpaSpecificationExecutor<OfferFieldRequire> {
    @Query(value = "select ofr.* from offer_field_require ofr INNER JOIN cc_offer_type ccot ON ofr.offer_type_id = ccot.offer_type_id INNER JOIN offer_type ot ON ot.id = ccot.offer_type_id where ot.value = :value", nativeQuery = true)
    OfferFieldRequire findByOfferTypeIdFromCC(@Param("value") long value);

    @Query(value = "select ofr.* from offer_field_require ofr INNER JOIN alliance_offer_type aot  ON ofr.offer_type_id = aot.offer_type_id INNER JOIN offer_type ot ON ot.id = aot.offer_type_id INNER JOIN alliance a ON a.id = aot.alliance_id  where ot.value = :value and  a.id = :allianceId", nativeQuery = true)
    OfferFieldRequire findByOfferTypeIdFromAlliance(@Param("value") long value, @Param("allianceId") long allianceId);

    OfferFieldRequire findByOfferTypeId(long id);
}
