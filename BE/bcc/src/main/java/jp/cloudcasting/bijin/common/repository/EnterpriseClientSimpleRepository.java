package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.EnterpriseClientSimple;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * テーブルリポジトリ
 */
public interface EnterpriseClientSimpleRepository extends JpaRepository<EnterpriseClientSimple, Long>, JpaSpecificationExecutor<EnterpriseClientSimple> {
   
    @Query(value = "SELECT * FROM client c INNER JOIN user u ON c.user_id = u.id LEFT JOIN client_settlement cs ON c.user_id = cs.client_id WHERE u.type_id = 3 AND cs.client_id is null", nativeQuery = true)
    List<EnterpriseClientSimple> findAllOrganizer();
    
}
