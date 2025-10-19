package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.Alliance;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


public interface AllianceLightRepository extends JpaRepository<Alliance, Long>, JpaSpecificationExecutor<Alliance> {

    @Query(value = "SELECT * FROM alliance al ORDER BY al.id DESC", nativeQuery = true)
    List<Alliance> findAlliances();

}
