package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.CastGenre;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * CastGenreRepository created by suginohara
 */
public interface CastGenreRepository extends JpaRepository<CastGenre, Long>, JpaSpecificationExecutor<CastGenre> {

	// 有効なキャストジャンルのリストを取得する
	@Query("SELECT c FROM CastGenre c WHERE c.status = 1")
	List<CastGenre> findAllCastGenre();

	// ジャンル名でキャストジャンルを取得
	@Query("SELECT c FROM CastGenre c WHERE c.name = :name")
	CastGenre findOneByName(@Param("name") String name);
}
