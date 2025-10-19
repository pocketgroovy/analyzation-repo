package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.ModelForCast;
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
public interface ModelForCastRepository extends JpaRepository<ModelForCast, Long>, JpaSpecificationExecutor<ModelForCast> {

    /**
     * 指定ユーザーIDのEntityを取得
     * @param id
     * @return
     */
    @Query(value = "SELECT m.user_id, u.name, m.profile_code, bms_image_hash1, m.current_prefectures_id, m.instagram_account, m.birthdate, m.gender, m.my_appeal, m.agency_code, m.is_open_profile, m.wish_work_prefecture_id, m.organizer_id FROM model m INNER JOIN user u ON m.user_id = u.id WHERE u.user_status = 1 AND u.id = :id", nativeQuery = true)
    ModelForCast findOneById(@Param("id") long id);

}