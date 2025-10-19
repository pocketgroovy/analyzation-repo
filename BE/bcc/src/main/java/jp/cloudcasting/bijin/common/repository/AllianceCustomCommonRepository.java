package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.AllianceCustomCommon;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;


public interface AllianceCustomCommonRepository extends JpaRepository<AllianceCustomCommon, Long>, JpaSpecificationExecutor<AllianceCustomCommon> {

    @Query(value = "SELECT ac.* FROM alliance_custom ac INNER JOIN alliance a ON ac.alliance_id = a.id WHERE a.subdomain = :subdomain", nativeQuery = true)
    AllianceCustomCommon findAllianceCustomCommonBySubdomain(@Param("subdomain") String subdomain);

    @Query(value = "SELECT show_cast_flg FROM alliance_custom ac INNER JOIN alliance a ON ac.alliance_id = a.id WHERE a.subdomain = :subdomain", nativeQuery = true)
    Integer getShowCastFlgBySubdomain(@Param("subdomain") String subdomain);
}