package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.WikiCastInformation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface WikiCastInformationRepository extends JpaRepository<WikiCastInformation, Long>, JpaSpecificationExecutor<WikiCastInformation> {
    @Query(value = "select wkcount.genre_id from (select\n" +
            "    genre_id\n" +
            "    , count(genre_text) as max_size\n" +
            "FROM\n" +
            "    bijincloudcasting.wiki_cast_information \n" +
            "where\n" +
            "    genre_text = :genreText \n" +
            "    and genre_id <> 12 \n" +
            "group by\n" +
            "    genre_id\n" +
            ") wkcount join wiki_cast_information wk on wkcount.genre_id = wk.genre_id order by wk.create_date desc limit 1", nativeQuery = true)
    Long getGenreIdByMostUsed(@Param("genreText") String genreText);

    @Modifying
    @Query(value = "update wiki_cast_information set insta_follow = :instaFollow where id = :id", nativeQuery = true)
    void updateInstagramFollow(@Param("id") long id, @Param("instaFollow") int instaFollow);

    @Query(value = "select w from WikiCastInformation w where w.ggId = :id and w.sessionId = :sessionId ")
    WikiCastInformation getWikiCastByGgId(@Param("id") Long id, @Param("sessionId") String sessionId);

    @Query(value = "select profile_code from wiki_cast_information where id = :wikiId", nativeQuery = true)
    String getProfileCodeByWikiId(@Param("wikiId") Long wikiId);
}
