package jp.cloudcasting.bijin.common.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import jp.cloudcasting.bijin.common.entity.OfferItemLight;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;


public interface OfferItemLightRepository extends JpaRepository<OfferItemLight, Long>, JpaSpecificationExecutor<OfferItemLight> {
    
    OfferItemLight findOneByJobId(Long jobId);

}
