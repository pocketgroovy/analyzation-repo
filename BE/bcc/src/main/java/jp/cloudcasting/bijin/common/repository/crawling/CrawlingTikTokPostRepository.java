package jp.cloudcasting.bijin.common.repository.crawling;

import jp.cloudcasting.bijin.common.entity.CrawlingTikTokPost;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CrawlingTikTokPostRepository extends JpaRepository<CrawlingTikTokPost, Long>, JpaSpecificationExecutor<CrawlingTikTokPost> {
    @Query(value = "SELECT avg(like_count + comment_count) FROM crawling_tiktok_posts WHERE crawl_id =:crawlId AND post_at < DATE_SUB(NOW(), INTERVAL 3 DAY)", nativeQuery = true)
    Double findCrawlingTiktokPostsByCrawlId(Long crawlId);
}
