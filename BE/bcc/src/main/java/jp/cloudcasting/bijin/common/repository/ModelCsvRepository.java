package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.ModelCsv;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * service テーブルリポジトリ
 */
public interface ModelCsvRepository extends JpaRepository<ModelCsv, Long>, JpaSpecificationExecutor<ModelCsv> {

	/* activeなキャストを取得 */
	@Query(value="SELECT m.*, u.name name, u.email email, u.created created, u.last_login last_login, "
			+ "s.twitter_access_token twitter_access_token, s.line_access_token line_access_token, "
			+ "s.twitter_account_name twitter_account_name, s.instagram_account_name instagram_account_name, "
			+ "s.youtube_channel_url youtube_channel_url, s.youtube_channel_registered_count youtube_channel_registered_count,"
			+ "s.tiktok_user_id tiktok_user_id, s.tiktok_follower_count tiktok_follower_count,"
			+ "cn.application_count application_count, cn.designation_count designation_count, "
			+ "cn.application_establishment_count application_establishment_count, cn.designation_establishment_count designation_establishment_count, "
			+ "group_concat(ew.website_title) website_title, "
			+ "group_concat(ew.url) website_url, "
			+ "group_concat(ew.follower_count) website_follower_count, "
			+ "um.memo user_memo "
			+ "FROM model m "
			+ "inner join user u on m.user_id = u.id "
			+ "left join sns s on m.user_id = s.model_id "
			+ "left join cast_use_count cn on m.user_id=cn.model_id "
			+ "left join extend_website ew on m.user_id = ew.model_id "
			+ "left join user_memo um on u.id = um.user_id where u.user_status=1 group by m.user_id", nativeQuery = true)
	List<ModelCsv> activeCastCsvList();

}