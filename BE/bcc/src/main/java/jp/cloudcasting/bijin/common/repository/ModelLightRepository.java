package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.ModelLight;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;


/**
 * model テーブルリポジトリ
 */
public interface ModelLightRepository extends JpaRepository<ModelLight, Long>, JpaSpecificationExecutor<ModelLight> {

    // user_status = 1のモデル
    @Query(value = "select m.user_id, u.name, m.profile_code, bms_image_hash1, m.current_prefectures_id, m.instagram_account, m.birthdate, m.gender, m.my_appeal from model m inner join user u on m.user_id = u.id where u.user_status = 1 order by m.user_id asc", nativeQuery = true)
    List<ModelLight> findActiveUsers();

    // user_status = 1, is_open_profile = 1のモデル
    @Query(value = "select m.user_id, u.name, m.profile_code, bms_image_hash1, m.current_prefectures_id, m.instagram_account, m.birthdate, m.gender, m.my_appeal from model m inner join user u on m.user_id = u.id where u.user_status = 1 and m.is_open_profile = 1 order by m.user_id asc", nativeQuery = true)
    List<ModelLight> findActivePublicUsers();

    // user_status = 1, is_open_profile = 1 かつ、model.instagram_account, sns.twitter_account_nameのどちらかがNULLではないキャスト
    @Query(value = "select m.user_id, u.name, m.profile_code, bms_image_hash1, m.current_prefectures_id, m.instagram_account, m.birthdate, m.gender, m.my_appeal from model m inner join user u on m.user_id = u.id left outer join sns s on m.user_id = s.model_id where u.user_status = 1 and m.is_open_profile = 1 and (m.instagram_account is not null or s.twitter_account_name is not null) order by m.user_id asc", nativeQuery = true)
    List<ModelLight> findActiveSnsUsers();

    @Query(value = "select m.user_id, u.name, m.profile_code, bms_image_hash1, m.current_prefectures_id, m.instagram_account, m.birthdate, m.gender, m.my_appeal from model m inner join user u on m.user_id = u.id where u.user_status = 1 and m.profile_code in ('MjU0OTk308f', 'MjUwOTQ2fac', 'MTk2NDU5433') order by m.user_id desc", nativeQuery = true)
    List<ModelLight> findAttentionModels();

    @Query(value = "select m.user_id, u.name, m.profile_code, bms_image_hash1, m.current_prefectures_id, m.instagram_account, m.birthdate, m.gender, m.my_appeal from model m inner join user u on m.user_id = u.id where u.user_status = 1 and m.profile_code in ('MjQ4NTAf22b', 'MjQ1MDEc2c1', 'MjQ1MTMe05b') order by m.user_id desc", nativeQuery = true)
    List<ModelLight> findAttentionTalents();

    @Query(value = "select m.user_id, u.name, m.profile_code, bms_image_hash1, m.current_prefectures_id, m.instagram_account, m.birthdate, m.gender, m.my_appeal from model m inner join user u on m.user_id = u.id where u.user_status = 1 and m.profile_code in ('MjM0MzU8206', 'MjU0NDE20de', 'MjU0MzM3423') order by m.user_id desc", nativeQuery = true)
    List<ModelLight> findAttentionInfluencers();

    //特集ページ：ママインフルエンサー取得
    @Query(value = "SELECT m.user_id, u.name, m.profile_code, bms_image_hash1, m.current_prefectures_id, m.instagram_account, m.birthdate, m.gender, m.my_appeal FROM model m INNER JOIN user u ON m.user_id = u.id WHERE u.user_status = 1 AND m.profile_code IN ('MjI1MTQcdf5', 'MTU2Mzcb892', 'MjY5OTM97d2', 'MjI2Nzgbefa') ORDER BY CASE m.profile_code WHEN 'MjI1MTQcdf5' THEN 1 WHEN 'MTU2Mzcb892' THEN 2 WHEN 'MjY5OTM97d2' THEN 3 ELSE 4 END", nativeQuery = true)
    List<ModelLight> findMamaInfluencers();

    //特集ページ：料理・フードインフルエンサー取得
    @Query(value = "SELECT m.user_id, u.name, m.profile_code, bms_image_hash1, m.current_prefectures_id, m.instagram_account, m.birthdate, m.gender, m.my_appeal FROM model m INNER JOIN user u ON m.user_id = u.id WHERE u.user_status = 1 AND m.profile_code IN ('NDQzOQbbe9', 'MjgxMjA8a27', 'MjU5MzIe51c', 'MjkyNjA5971') ORDER BY CASE m.profile_code WHEN 'NDQzOQbbe9' THEN 1 WHEN 'MjgxMjA8a27' THEN 2 WHEN 'MjU5MzIe51c' THEN 3 ELSE 4 END", nativeQuery = true)
    List<ModelLight> findCookInfluencers();

    //特集ページ：ファッションインフルエンサー取得
    @Query(value = "SELECT m.user_id, u.name, m.profile_code, bms_image_hash1, m.current_prefectures_id, m.instagram_account, m.birthdate, m.gender, m.my_appeal FROM model m INNER JOIN user u ON m.user_id = u.id WHERE u.user_status = 1 AND m.profile_code IN ('MjcxNDYec4b', 'MjY3OTY0239', 'MTc5MDQc757', 'MjMzMzkfbf6') ORDER BY CASE m.profile_code WHEN 'MjcxNDYec4b' THEN 1 WHEN 'MjY3OTY0239' THEN 2 WHEN 'MTc5MDQc757' THEN 3 ELSE 4 END", nativeQuery = true)
    List<ModelLight> findFasionInfluencers();

    //特集ページ：美容・コスメインフルエンサー取得
    @Query(value = "SELECT m.user_id, u.name, m.profile_code, bms_image_hash1, m.current_prefectures_id, m.instagram_account, m.birthdate, m.gender, m.my_appeal FROM model m INNER JOIN user u ON m.user_id = u.id WHERE u.user_status = 1 AND m.profile_code IN ('Mjc3NTke197', 'Mjc5NTc69b1', 'Mjc4Njg8aab', 'MjI2Nzgbefa') ORDER BY CASE m.profile_code WHEN 'Mjc3NTke197' THEN 1 WHEN 'Mjc5NTc69b1' THEN 2 WHEN 'Mjc4Njg8aab' THEN 3 ELSE 4 END", nativeQuery = true)
    List<ModelLight> findBeautyInfluencers();

    //特集ページ：30代インフルエンサー取得
    @Query(value = "SELECT m.user_id, u.name, m.profile_code, bms_image_hash1, m.current_prefectures_id, m.instagram_account, m.birthdate, m.gender, m.my_appeal FROM model m INNER JOIN user u ON m.user_id = u.id WHERE u.user_status = 1 AND m.profile_code IN ('MjU5MzIe51c', 'MjM0Nzcee06', 'MTcwMDce396', 'MTIxMzcdb7f') ORDER BY CASE m.profile_code WHEN 'MjU5MzIe51c' THEN 1 WHEN 'MjM0Nzcee06' THEN 2 WHEN 'MTcwMDce396' THEN 3 ELSE 4 END", nativeQuery = true)
    List<ModelLight> findThirtysInfluencers();

    //特集ページ：40代インフルエンサー取得
    @Query(value = "SELECT m.user_id, u.name, m.profile_code, bms_image_hash1, m.current_prefectures_id, m.instagram_account, m.birthdate, m.gender, m.my_appeal FROM model m INNER JOIN user u ON m.user_id = u.id WHERE u.user_status = 1 AND m.profile_code IN ('Mjc5NDga0d5', 'MjcwOTAe11a', 'MjUwNDg30df', 'MjM4MDE13a6') ORDER BY CASE m.profile_code WHEN 'Mjc5NDga0d5' THEN 1 WHEN 'MjcwOTAe11a' THEN 2 WHEN 'MjUwNDg30df' THEN 3 ELSE 4 END", nativeQuery = true)
    List<ModelLight> findFourtysInfluencers();

    @Query(value = "SELECT m.user_id, u.name, m.profile_code, bms_image_hash1, m.current_prefectures_id, m.instagram_account, m.birthdate, m.gender, m.my_appeal FROM model m INNER JOIN  user u on m.user_id = u.id WHERE u.user_status = 1 AND m.profile_code = :profileCode", nativeQuery = true)
    ModelLight findActiveCastByProfileCode(@Param("profileCode") String profileCode);

    // EP指名案件拒否 対象キャストが対象プロダクションに属しているかの確認
    @Query(value = "SELECT m.user_id, '' as name, m.profile_code, bms_image_hash1, m.current_prefectures_id, m.instagram_account, m.birthdate, m.gender, m.my_appeal FROM model m WHERE m.user_id = :userId AND m.organizer_id = :organizerId", nativeQuery = true)
    ModelLight findCastByOrganizerId(@Param("userId") Long userId, @Param("organizerId") Long organizerId);

    // update sns follower
    @Modifying(clearAutomatically = true)
    @Transactional
    @Query(value = "UPDATE model m SET m.twitter_follower_count = :twitterFollowerCount, m.instagram_follower_count = :instagramFollowerCount WHERE m.user_id = :userId", nativeQuery = true)
    void updateModelSnsFollowers(@Param("twitterFollowerCount") Integer twitterFollowerCount, @Param("instagramFollowerCount") Integer instagramFollowerCount, @Param("userId") long userId);

    @Query(value = "SELECT count(m.user_id) FROM model m WHERE m.user_id = :userId AND m.agency_code = :agencyCode", nativeQuery = true)
    int isExistAffiliationCast(@Param("userId") long userId, @Param("agencyCode") String agencyCode);

    /* 特定項目未入力キャスト取得 */
    @Query(value = "SELECT m.user_id, u.name, m.profile_code, bms_image_hash1, m.current_prefectures_id, m.instagram_account, m.birthdate, m.gender, m.my_appeal FROM model m INNER JOIN user u ON m.user_id = u.id WHERE u.id = :userId AND(u.name IS NOT NULL AND u.name <> '') AND (m.bms_image_hash1 IS NOT NULL AND m.bms_image_hash1 <> '') AND (m.image2 IS NOT NULL AND m.image2 <> '') AND m.birthdate IS NOT NULL AND (m.gender IS NOT NULL AND m.gender <> '') AND m.current_prefectures_id IS NOT NULL AND m.prefecture_id IS NOT NULL AND (m.occupation IS NOT NULL AND m.occupation <> '') AND (m.height IS NOT NULL AND m.height > 0) AND (m.wish_work_prefecture_id IS NOT NULL AND m.wish_work_prefecture_id <> '') AND (m.last_name IS NOT NULL AND m.last_name <> '') AND (m.first_name IS NOT NULL AND m.first_name <> '') AND (m.last_name_kana IS NOT NULL AND m.last_name_kana <> '') AND (m.first_name_kana IS NOT NULL AND m.first_name_kana <> '') AND (m.zip IS NOT NULL AND m.zip <> '') AND (m.address1 IS NOT NULL AND m.address1 <> '') AND (m.tel IS NOT NULL AND m.tel <> '') ", nativeQuery = true)
    ModelLight findNotInputModelByUserId(@Param("userId") long userId);

}