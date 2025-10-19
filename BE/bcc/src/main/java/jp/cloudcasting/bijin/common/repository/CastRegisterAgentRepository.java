package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.CastRegisterAgent;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CastRegisterAgentRepository extends JpaRepository<CastRegisterAgent, Long>, JpaSpecificationExecutor<CastRegisterAgent> {

    @Query(value = "SELECT * FROM agency a WHERE a.code = :agencyCode", nativeQuery = true)
    CastRegisterAgent findAgencyByAgencyCode(@Param("agencyCode") String agencyCode);

}
