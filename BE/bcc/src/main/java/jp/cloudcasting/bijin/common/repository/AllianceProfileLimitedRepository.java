package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.AllianceProfileLimited;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AllianceProfileLimitedRepository extends JpaRepository<AllianceProfileLimited, Long>, JpaSpecificationExecutor<AllianceProfileLimited> {

    @Query(value = "SELECT ap.* FROM alliance_profile_limited ap INNER JOIN alliance a ON ap.alliance_id = a.id WHERE a.subdomain = :subdomain", nativeQuery = true)
    AllianceProfileLimited findAllianceProfileLimitedBySubdomain(@Param("subdomain") String subdomain);

}
