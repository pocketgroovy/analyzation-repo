package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.OfferType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigInteger;
import java.util.List;

public interface OfferTypeRepositoryEX extends JpaRepository<OfferType, Long>, JpaSpecificationExecutor<OfferType> {
    @Query(value = "SELECT ot.* FROM offer_type ot WHERE ot.status = 1 order by ot.order_num asc ", nativeQuery = true)
    List<OfferType> getListOfferTypeByStatus();

    @Query(value = "select ot.id,ot.label,ot.value,ot.description,ot.tag_name,ot.order_num,ot.status from offer_type ot INNER JOIN alliance_offer_type aot ON ot.id = aot.offer_type_id INNER JOIN alliance a ON a.id = aot.alliance_id where a.id = :allianceId and ot.status = 1 order by ot.order_num asc ", nativeQuery = true)
    List<OfferType> getListOfferTypeByStatusAndSubdomain(@Param("allianceId") long allianceId);

    @Query(value = "select ot.id,ot.label,ot.value,ot.description,ot.tag_name,ot.order_num,ot.status from offer_type ot INNER JOIN cc_offer_type ccot ON ot.id = ccot.offer_type_id where ot.status = 1 order by ot.order_num asc", nativeQuery = true)
    List<OfferType> getListOfferTypeByStatusAndCC();

    @Query(value = "SELECT 1 FROM offer_type ot WHERE ot.value = :value order by ot.order_num asc ", nativeQuery = true)
    BigInteger checkExistOfferType(@Param("value") long value);

    @Query(value = "SELECT ot.label FROM offer_type ot WHERE ot.value = :value LIMIT 1", nativeQuery = true)
    String getOfferTypeLabelByValue(@Param("value") Integer value);

}
