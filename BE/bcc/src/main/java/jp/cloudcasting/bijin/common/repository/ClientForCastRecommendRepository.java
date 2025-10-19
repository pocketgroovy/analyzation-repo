package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.ClientForCastRecommend;
import jp.cloudcasting.bijin.common.entity.ClientSimple;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * client テーブルリポジトリ
 */
public interface ClientForCastRecommendRepository extends JpaRepository<ClientForCastRecommend, Long>, JpaSpecificationExecutor<ClientForCastRecommend> {
   
    @Query(value = "select u.id as id, u.name as name, c.icon as icon from client c inner join user u on c.user_id = u.id where u.id = :id and u.user_status = 1", nativeQuery = true)
    ClientForCastRecommend findClient(@Param("id") long id);

}
