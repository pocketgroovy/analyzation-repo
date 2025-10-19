package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.Agency;
import jp.cloudcasting.bijin.common.entity.ClientSimple;
import jp.cloudcasting.bijin.common.entity.User;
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
 * client テーブルリポジトリ
 */
public interface ClientSimpleRepository extends JpaRepository<ClientSimple, Long>, JpaSpecificationExecutor<ClientSimple> {
   
    @Query(value = "select u.id as id, u.token as token, u.name as name, c.url as url, u.user_status as user_status, c.icon as icon, u.email as email from client c inner join user u on c.user_id = u.id where u.id = :id and u.user_status = 1", nativeQuery = true)
    ClientSimple findClient(@Param("id") long id);

    @Query(value = "select c.agency_code from client c inner join user u on c.user_id = u.id where u.id = :id and u.user_status = 1", nativeQuery = true)
    String getAgencyCode(@Param("id") long id);

    @Query(value = "SELECT u.id as id, u.token as token, u.name as name, c.url as url, u.user_status as user_status, c.icon as icon, u.email as email from client c inner join user u on c.user_id = u.id where c.agency_code = :agencyCode AND u.user_status = 1", nativeQuery = true)
    ClientSimple findClientByAgencyCode(@Param("agencyCode") String agencyCode);

    @Query(value = "SELECT u.id as id, a.token as token, a.name as name, null as url, u.user_status as user_status, null as icon, a.email as email from agency a inner join user u on a.user_id = u.id where a.code = :agencyCode AND a.delete_flag = 0 AND a.authority_level = 2", nativeQuery = true)
    ClientSimple findAgentByAgencyCode(@Param("agencyCode") String agencyCode);

    @Query(value = "SELECT u.id as id, u.token as token, u.name as name, c.url as url, u.user_status as user_status, c.icon as icon, u.email as email FROM client c INNER JOIN user u on c.user_id = u.id WHERE u.user_status = 1 AND u.type_id = 3 AND (NOT EXISTS (SELECT id FROM genre_tag gt where gt.user_id = u.id) OR u.id = :id)", nativeQuery = true)
    List<ClientSimple> findProductionListForTag(@Param("id") long id);

}
