package jp.cloudcasting.bijin.common.repository.crawling;

import jp.cloudcasting.bijin.common.entity.CrawlingInstagramCalculate;
import jp.cloudcasting.bijin.common.entity.CrawlingYoutubeCalculate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface CrawlingYoutubeCalculateRepository extends JpaRepository<CrawlingYoutubeCalculate, Long>, JpaSpecificationExecutor<CrawlingYoutubeCalculate> {
    @Query(value = "SELECT id, AVG(like_count) as likeAvg , AVG(comment_count) as commentAvg FROM crawling_youtube_posts WHERE crawl_id =:crawlId AND post_at < DATE_SUB(NOW(), INTERVAL 3 DAY)", nativeQuery = true)
    CrawlingYoutubeCalculate findCrawlingAvgLikeComment(Long crawlId);
}
