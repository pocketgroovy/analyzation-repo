package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.GoogleSearchCast;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface GoogleSearchCastRepository extends JpaRepository<GoogleSearchCast, Long>, JpaSpecificationExecutor<GoogleSearchCast> {
    @Query("select wikiLink from GoogleSearchCast where id = :id")
    String getWikiLink(@Param("id") long id);

    @Query("select group from GoogleSearchCast where id = :id")
    Boolean getIsGroup(@Param("id") long id);

    GoogleSearchCast getGoogleSearchCastById(Long id);

    @Query(value = "select is_group, id, search_count, create_date, search_key, wiki_link from google_search_cast gsc where search_key = :searchKey && (gsc.create_date >= subdate(now(), interval 7 day) and gsc.create_date <= now()) order by id desc limit 1", nativeQuery = true)
    GoogleSearchCast getCastSearchedForAWeek(@Param("searchKey") String searchKey);

    @Query("select searchKey from GoogleSearchCast where id = :id")
    String getSearchKey(@Param("id") long id);

    @Query(value = "select g.search_key from google_search_cast g join wiki_cast_information wci on g.id = wci.gg_id where wci.id = :wkId", nativeQuery = true)
    String getSearchKeyByWikiId(@Param("wkId") Long wkId);
}
