package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.CastRegisterProduction;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CastRegisterProductionRepository extends JpaRepository<CastRegisterProduction, Long>, JpaSpecificationExecutor<CastRegisterProduction> {

}
