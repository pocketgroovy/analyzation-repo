package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.ClientHeaderInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

/**
 * ClientHeaderInfo
 */
public interface ClientHeaderInfoRepository extends JpaRepository<ClientHeaderInfo, Long>, JpaSpecificationExecutor<ClientHeaderInfo> {
   
    @Query(value = "SELECT u.id AS id, u.token AS token, u.name AS name, c.url AS url, u.user_status AS user_status, c.icon AS icon, u.email AS email, c.usage_corporate_abbreviation AS usage_corporate_abbreviation, c.corporate_abbreviation AS corporate_abbreviation FROM client c INNER JOIN user u ON c.user_id = u.id WHERE u.id = :id AND u.user_status = 1", nativeQuery = true)
    ClientHeaderInfo findClientHeaderInfo(@Param("id") long id);

}
