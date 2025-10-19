package jp.cloudcasting.bijin.common.repository.crawling;

import jp.cloudcasting.bijin.common.entity.CrawlingInstagramPost;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface CrawlingInstagramPostRepository extends JpaRepository<CrawlingInstagramPost, Long>, JpaSpecificationExecutor<CrawlingInstagramPost> {
    @Query(value = "SELECT avg(like_count + comment_count) FROM crawling_instagram_posts WHERE crawl_id =:crawlId AND post_at < DATE_SUB(NOW(), INTERVAL 3 DAY)", nativeQuery = true)
    Double findCrawlingInstagramPostsByCrawlId(Long crawlId);
}
