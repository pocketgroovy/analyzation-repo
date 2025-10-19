package jp.cloudcasting.bijin.common.repository.crawling;


import jp.cloudcasting.bijin.common.entity.CrawlingTwitterPost;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;


@Repository
public interface CrawlingTwitterPostRepository extends JpaRepository<CrawlingTwitterPost, Long>, JpaSpecificationExecutor<CrawlingTwitterPost> {
    @Query(value = "SELECT avg(like_count + comment_count) FROM crawling_twitter_posts WHERE crawl_id =:crawlId AND post_at < DATE_SUB(NOW(), INTERVAL 3 DAY)", nativeQuery = true)
    Double findCrawlingTwitterPostsByCrawlId(Long crawlId);
}
