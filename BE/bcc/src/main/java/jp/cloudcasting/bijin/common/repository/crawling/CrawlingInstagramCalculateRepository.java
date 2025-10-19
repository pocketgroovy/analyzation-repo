package jp.cloudcasting.bijin.common.repository.crawling;

import jp.cloudcasting.bijin.common.entity.CrawlingInstagramCalculate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface CrawlingInstagramCalculateRepository extends JpaRepository<CrawlingInstagramCalculate, Long>, JpaSpecificationExecutor<CrawlingInstagramCalculate> {
    @Query(value = "SELECT id, AVG(like_count) as likeAvg , AVG(comment_count) as commentAvg FROM crawling_instagram_posts WHERE crawl_id =:crawlId AND post_at < DATE_SUB(NOW(), INTERVAL 3 DAY)", nativeQuery = true)
    CrawlingInstagramCalculate findCrawlingAvgLikeComment(Long crawlId);
}
