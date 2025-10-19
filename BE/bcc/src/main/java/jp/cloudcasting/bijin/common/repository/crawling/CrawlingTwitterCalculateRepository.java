package jp.cloudcasting.bijin.common.repository.crawling;

import jp.cloudcasting.bijin.common.entity.CrawlingTwitterCalculate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface CrawlingTwitterCalculateRepository extends JpaRepository<CrawlingTwitterCalculate, Long>, JpaSpecificationExecutor<CrawlingTwitterCalculate> {
    @Query(value = "SELECT id, AVG(like_count) as likeAvg , AVG(comment_count) as commentAvg FROM crawling_twitter_posts WHERE crawl_id =:crawlId AND post_at < DATE_SUB(NOW(), INTERVAL 3 DAY)", nativeQuery = true)
    CrawlingTwitterCalculate findCrawlingAvgLikeComment(Long crawlId);
}
