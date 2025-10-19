package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.Genre;
import jp.cloudcasting.bijin.common.entity.GenreScores;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * genre テーブルリポジトリ
 */
public interface GenreScoresRepository extends JpaRepository<GenreScores, Long>, JpaSpecificationExecutor<GenreScores> {


    @Query("select label from GenreScores where id = :id")
    String findGenreLabelById(long id);

    @Query(value = "SELECT id FROM genre_scores where LOCATE(label, :genreText) > 0 LIMIT 1", nativeQuery = true)
    Long findIdByGenreText(@Param("genreText") String genreText);

    @Query(value = "SELECT id FROM genre_scores where LOCATE(label, :genreText) > 0 and id in(4,10) LIMIT 1",
            nativeQuery = true)
    Long findIdByGenreTextGroup(@Param("genreText") String genreText);
}
