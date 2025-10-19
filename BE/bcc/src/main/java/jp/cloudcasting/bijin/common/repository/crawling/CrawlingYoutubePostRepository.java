package jp.cloudcasting.bijin.common.repository.crawling;

import jp.cloudcasting.bijin.common.entity.CrawlingYoutubePost;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;


@Repository
public interface CrawlingYoutubePostRepository extends JpaRepository<CrawlingYoutubePost, Long>, JpaSpecificationExecutor<CrawlingYoutubePost> {
    @Query(value = "SELECT AVG(play_count) FROM crawling_youtube_posts WHERE crawl_id =:crawlId AND post_at < DATE_SUB(NOW(), INTERVAL 3 DAY)", nativeQuery = true)
    Double findCrawlingYoutubePostsByCrawlId(Long crawlId);
}
