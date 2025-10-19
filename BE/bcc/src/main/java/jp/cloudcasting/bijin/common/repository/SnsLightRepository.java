package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.SnsLight;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.ArrayList;
import java.util.List;

public interface SnsLightRepository extends JpaRepository<SnsLight, Long>, JpaSpecificationExecutor<SnsLight> {
    
    // 対象キャストのSNS項目が１つでも入力されている場合にカウント
    @Query(value="SELECT COUNT(*) FROM sns s INNER JOIN model m ON s.model_id = m.user_id WHERE s.model_id = :modelId AND(( ( s.twitter_account_name IS NOT NULL AND s.twitter_account_name <> '') AND ( s.twitter_access_token IS NOT NULL AND s.twitter_access_token <> '' ) AND ( s.twitter_access_token_secret IS NOT NULL AND s.twitter_access_token_secret <> '' ) ) OR ( ( s.instagram_account_name IS NOT NULL AND s.instagram_account_name <> '' ) AND ( s.instagram_user_id IS NOT NULL AND s.instagram_user_id <> '' ) ) OR ( ( s.youtube_channel_url IS NOT NULL AND s.youtube_channel_url <> '' ) AND ( s.youtube_channel_registered_count IS NOT NULL AND s.youtube_channel_registered_count <> '' ) ) OR ( ( s.tiktok_user_id IS NOT NULL AND s.tiktok_user_id <> '' ) AND ( s.tiktok_follower_count IS NOT NULL AND s.tiktok_follower_count <> '' ) ) OR ( ( m.blog_url IS NOT NULL AND m.blog_url <> '' ) ) )", nativeQuery=true)
    Long hasEnteredOneSns(@Param("modelId") long modelId);

    // get list line access token
    @Query(value = "SELECT s.model_id,s.line_access_token FROM sns s INNER JOIN model m ON s.model_id = m.user_id \n" +
            "INNER JOIN offer o ON  o.receiver_id = m.user_id INNER JOIN job j ON j.id = o.job_id \n" +
            "WHERE j.job_type = 1 AND j.approval_status = 2 AND o.status > 5 AND DATE_FORMAT(j.recruitment_start_datetime, '%Y-%m-%d %H:%i') >= :startPoint AND DATE_FORMAT(j.recruitment_start_datetime, '%Y-%m-%d %H:%i') < :endPoint", nativeQuery = true)
    List<SnsLight> getListLineAccessTocken(@Param("startPoint") String startPointDate, @Param("endPoint") String endPointDate);

    @Query(value = "SELECT s.model_id,s.line_access_token FROM sns s WHERE s.model_id = :modelId" , nativeQuery=true)
    SnsLight getSnsByUserId(@Param("modelId") Long modelId);

}