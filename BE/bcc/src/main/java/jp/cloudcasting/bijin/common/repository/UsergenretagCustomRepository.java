package jp.cloudcasting.bijin.common.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import jp.cloudcasting.bijin.common.entity.UsergenretagCustom;

/**
 * usergenretag テーブルリポジトリ
 */
public interface UsergenretagCustomRepository extends JpaRepository<UsergenretagCustom, Long>, JpaSpecificationExecutor<UsergenretagCustom> {

	@Query(value="SELECT id, m.profile_code profile_code, GROUP_CONCAT(u.tag_id order by u.user_id, u.tag_id) aggregation from user_genre_tag u inner join model m on u.user_id = m.user_id where u.status=1 group by u.user_id order by id, u.user_id", nativeQuery=true)
	List<UsergenretagCustom> findAllUsergenretagList();

}
