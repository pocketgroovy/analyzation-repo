package jp.cloudcasting.bijin.common.repository;

import java.util.List;
import java.util.Optional;

import jp.cloudcasting.bijin.common.entity.GenreDefaultTag;
import jp.cloudcasting.bijin.common.entity.Genretag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

/**
 * genretag テーブルリポジトリ
 */
public interface GenreDefaultTagRepository extends JpaRepository<GenreDefaultTag, Long>, JpaSpecificationExecutor<GenreDefaultTag> {

	@Query(value = "UPDATE GenreDefaultTag SET tagDefault = :tagId")
	@Modifying
	@Transactional
	void updateDefaultTag(@Param("tagId") long tagId);

	@Query(value = "SELECT tagDefault FROM GenreDefaultTag ")
	long getDefaultTag();
}
