package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.Alliance;
import jp.cloudcasting.bijin.portal.dto.AllianceOfferTypeDto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AllianceRepository extends JpaRepository<Alliance, Long>, JpaSpecificationExecutor<Alliance> {

    @Query("SELECT a FROM Alliance a WHERE a.subdomain = :subdomain AND a.status = 1")
    Optional<Alliance> findActiveAllianceBySubdomain(@Param("subdomain") String subdomain);

    Optional<Alliance> findBySubdomain(String subdomain);

    Optional<Alliance> findById(long id);

    //HBLAB 20210311 Add function to get all domains of alliances
    @Query("SELECT a FROM Alliance a WHERE a.status = 1")
    List<Alliance> findAllAllianceDomains();

}
