package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.SubscriberLight;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.LockModeType;

import java.math.BigInteger;
import java.util.Collection;
import java.util.List;

/**
 * subscriber テーブルリポジトリ
 */
public interface SubscriberLightRepository extends JpaRepository<SubscriberLight, Long>, JpaSpecificationExecutor<SubscriberLight>{
    
    @Query(value ="SELECT s.id FROM subscriber s "
    		+ "inner join job j on j.id = s.job_id "
    		+ "WHERE s.profile_code = :profileCode "
    		+ "AND (s.subscriber_status = 2 OR s.subscriber_status = 3 OR s.subscriber_status = 4) ORDER BY s.id DESC", nativeQuery = true)
    List<BigInteger> findSubscriberIdList(@Param("profileCode") String profileCode);
	
    /**
     * 対象キャストの応募回数取得
     */
    long countByProfileCode(String profileCode);

}