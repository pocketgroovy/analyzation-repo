package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.SnsModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


/**
 * model テーブルリポジトリ
 */
public interface SnsModelRepository extends JpaRepository<SnsModel, Long>, JpaSpecificationExecutor<SnsModel> {

    // user_status = 1, is_open_profile = 1 かつ、model.instagram_account, sns.twitter_account_nameのどちらかがNULLではないキャスト
    @Query(value = "select m.user_id, u.name, m.profile_code, bms_image_hash1, m.current_prefectures_id, m.instagram_account, s.twitter_account_name, m.birthdate, m.gender, m.my_appeal from model m inner join user u on m.user_id = u.id left outer join sns s on m.user_id = s.model_id where u.user_status = 1 and m.is_open_profile = 1 and (m.instagram_account is not null or s.twitter_account_name is not null) order by m.user_id asc", nativeQuery = true)
    List<SnsModel> findActiveSnsUsers();
}