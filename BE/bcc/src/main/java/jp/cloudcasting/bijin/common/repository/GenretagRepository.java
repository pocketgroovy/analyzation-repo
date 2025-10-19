package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.Genretag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * genretag テーブルリポジトリ
 */
public interface GenretagRepository extends JpaRepository<Genretag, Long>, JpaSpecificationExecutor<Genretag> {

	/* 有効なタグ全て */
	@Query("SELECT g FROM Genretag g ORDER BY g.name ASC")
	List<Genretag> acctiveTags();

	/* 登録タグの総数 */
	@Query("SELECT COUNT(g) FROM Genretag g")
	int numAllTagCount();

	/* 都道府県タグ */
	@Query("SELECT g FROM Genretag g WHERE g.status = 1 AND g.typeId = 1")
	List<Genretag> getPrefectureTags();

	/* 都道府県タグ以外の有効なタグ全て */
	@Query("SELECT g FROM Genretag g WHERE g.status = 1 AND g.typeId != 1")
	List<Genretag> ExceptingPrefectureTags();

	@Query("SELECT g FROM Genretag g WHERE g.status = 1 AND g.name LIKE :name")
	Optional<Genretag> findByName(@Param("name") String name);

	//モデル検索用のタグ一覧
	@Query("SELECT g FROM Genretag g WHERE g.status = 1 AND (g.typeId = 2 OR g.typeId = 3 OR g.typeId = 7)")
	List<Genretag> tagsForModel();

	//インフルエンサー検索用のタグ一覧
	@Query("SELECT g FROM Genretag g WHERE g.status = 1 AND (g.typeId = 5 OR g.typeId = 6 OR g.typeId = 3 OR g.typeId = 7)")
	List<Genretag> tagsForInflfuencer();

	//タレント・専門家検索用のタグ一覧
	@Query("SELECT g FROM Genretag g WHERE g.status = 1 AND (g.typeId = 4 OR g.typeId = 6 OR g.typeId = 7)")
	List<Genretag> tagsForTalent();

	/* すべてのGenretagリスト取得(CSV出力用) */
	@Query("SELECT g FROM Genretag g")
	List<Genretag> findAllGenretagList();

	@Query(value="SELECT * FROM genre_tag LIMIT :min , 100", nativeQuery = true)
	List<Genretag> findGenretagListByLimit(@Param("min") int min);

	@Query(value="SELECT * FROM genre_tag where id = :id", nativeQuery = true)
    Genretag findTagById(@Param("id") long id);
	
	@Modifying(clearAutomatically = true)
	@Transactional
	@Query(value="DELETE FROM genre_tag  WHERE id = :id", nativeQuery = true)
	void deleteTag(@Param("id") long id);

	boolean existsById(Long id);

	@Query(value = "select * from genre_tag gt where gt.id in (select recommend_tag from alliance_custom ac inner join alliance a on ac.alliance_id = a.id where subdomain = :subDomain)", nativeQuery = true)
	List<Genretag> findByRecommendTag(@Param("subDomain") String subDomain);

	@Query(value = "select gt.* from alliance_genre_tag agt inner join genre_tag gt on agt.tag_id = gt.id inner join alliance_custom ac on agt.alliance_id = ac.alliance_id inner join alliance a on ac.alliance_id = a.id where a.subdomain = :subDomain and a.status = 1", nativeQuery = true)
	List<Genretag> findBySubdomain(String subDomain);

	@Query("SELECT g.name FROM Genretag g WHERE g.id = :id")
	String findNameById(Long id);

}
