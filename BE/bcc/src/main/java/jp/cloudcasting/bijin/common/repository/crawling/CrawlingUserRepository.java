package jp.cloudcasting.bijin.common.repository.crawling;

import jp.cloudcasting.bijin.common.entity.CrawlingUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CrawlingUserRepository extends JpaRepository<CrawlingUser, Long>, JpaSpecificationExecutor<CrawlingUser> {

    @Query(value = "SELECT * FROM crawling_users " +
            "WHERE profile_code = :profileCode " +
            "AND MONTH(create_date) = MONTH(NOW()) - 1", nativeQuery = true)
    List<CrawlingUser> findCrawlingUsersByProfileCodeBeforeOneMonth(String profileCode);

    @Query(value =
            "SELECT * " +
            "FROM " +
            "(SELECT * FROM crawling_users " +
            "WHERE profile_code = :profileCode " +
            "ORDER BY create_date DESC) AS subquery " +
            "ORDER BY id DESC " +
            "LIMIT 1", nativeQuery = true)
    Optional<CrawlingUser> findTheLastCrawlingUser(String profileCode);

    @Query(value =
            "    SELECT * " +
            "    FROM " +
            "    (SELECT * " +
            "    FROM crawling_users " +
            "    WHERE profile_code = :profileCode" +
            "    ORDER BY create_date DESC LIMIT 6) AS subquery " +
            "    ORDER BY id DESC"
           , nativeQuery = true)
    List<CrawlingUser> findTheSixClosetCrawlingUsersByProfileCode(String profileCode);
}
