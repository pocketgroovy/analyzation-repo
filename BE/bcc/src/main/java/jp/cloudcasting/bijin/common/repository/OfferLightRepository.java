package jp.cloudcasting.bijin.common.repository;

import java.math.BigInteger;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jp.cloudcasting.bijin.common.entity.OfferLight;

/**
 * offer テーブルリポジトリ
 */
public interface OfferLightRepository extends JpaRepository<OfferLight, Long>, JpaSpecificationExecutor<OfferLight> {
    
    @Query(value = "SELECT o.id FROM offer o "
    		       + "INNER JOIN model mo on mo.user_id = o.receiver_id "
    		       + "INNER JOIN job j on j.id = o.job_id "
    		       + "WHERE o.receiver_id=:userId and o.status IN (2,3,4,6,7,8,9,10) ORDER BY o.id DESC", nativeQuery = true)
    List<BigInteger> findOfferIdListByMessage(@Param("userId") long userId);

}
