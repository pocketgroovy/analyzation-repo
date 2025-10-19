package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.ModelLight;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/*
 * castlistテーブルリポジトリ
 */
public interface CastListRepository extends JpaRepository<ModelLight, Long>, JpaSpecificationExecutor<ModelLight> {

	/* ワタナベエンターテインメント所属キャストの特集画面用 */
    @Query(value = "SELECT m.user_id, u.name, m.profile_code, m.bms_image_hash1, m.current_prefectures_id, m.instagram_account, m.birthdate, m.gender, m.my_appeal FROM model m INNER JOIN user u ON m.user_id = u.id WHERE u.user_status = 1 AND m.agency_code = 'yX1L'", nativeQuery = true)
    List<ModelLight> watanabeCasts();

    /* with girls所属キャストの特集画面用 */
    @Query(value = "SELECT m.user_id, u.name, m.profile_code, m.bms_image_hash1, m.current_prefectures_id, m.instagram_account, m.birthdate, m.gender, m.my_appeal FROM model m INNER JOIN user u ON m.user_id = u.id WHERE u.user_status = 1 AND m.agency_code = 'GHHm'", nativeQuery = true)
    List<ModelLight> withCasts();
}
