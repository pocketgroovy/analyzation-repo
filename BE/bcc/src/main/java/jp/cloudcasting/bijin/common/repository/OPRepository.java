package jp.cloudcasting.bijin.common.repository;

import java.util.List;

import jp.cloudcasting.bijin.common.entity.SystemConnect;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OPRepository extends JpaRepository<SystemConnect, Long>, JpaSpecificationExecutor<SystemConnect> {
    @Query("SELECT sc.userId FROM SystemConnect sc WHERE sc.uidHashed = :uidHashed AND sc.systemId = :systemID AND sc.activeFlag = 1")
    Long getUserIdLinked(@Param("uidHashed") String uidHashed, @Param("systemID") Integer systemID);

    @Query("SELECT COUNT(sc.userId) FROM SystemConnect sc WHERE sc.userId = :userId AND sc.systemId = :systemID  AND sc.activeFlag = 1")
    Long countSystemConnect(@Param("userId") Long userId, @Param("systemID") Integer systemID);

    @Query("SELECT sc FROM SystemConnect sc WHERE sc.userId = :userId AND sc.systemId = :systemID AND sc.activeFlag = 1")
    SystemConnect findSystemConnectByUserIdAndSystemId(@Param("userId") Long userId, @Param("systemID") Integer systemID);

    @Query(value = "select 1 from SystemConnect sc where sc.userId = :userId AND sc.systemId = :systemID AND sc.activeFlag = 1")
    Integer findSystemIdConnect( @Param("userId") Long userId, @Param("systemID") Integer systemID);

    @Query(value = "select 1 from SystemConnect sc where sc.userId = :userId AND sc.systemId = :systemID")
    Integer existsSystemIdConnect( @Param("userId") Long userId, @Param("systemID") Integer systemID);
}
