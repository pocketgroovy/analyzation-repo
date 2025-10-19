package jp.cloudcasting.bijin.common.repository.impl;

import jp.cloudcasting.bijin.common.entity.ModelSimple;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * model テーブルリポジトリ
 */
public interface ModelSimpleRepository extends JpaRepository<ModelSimple, Long>, JpaSpecificationExecutor<ModelSimple> {

    @Query(value = "SELECT A.*, C.avg_evaluation from "
        + "(select m.user_id, m.profile_code, u.name, m.birthdate, m.height, m.weight, m.bust, m.waist, m.hip, m.shoe_size, m.performance, m.experience, m.twitter_follower_count, m.instagram_follower_count, m.average_response_time, m.performance_reward  from model m "
        + "inner join user u on m.user_id = u.id where u.user_status = 1 ) A "
        + "left join "
        + "(select AVG(R.evaluation) avg_evaluation, B.model_id from "
        + "(select evaluation, subscriber_id, offer_id from report where reporter_type = 1 AND operated_datetime is NULL) R "
        + "left join "
        + "(select model_id, id as subscriber_id , NULL as offer_id from subscriber union select receiver_id, NULL , id as offer_id from offer order by model_id) B on "
        + "(R.subscriber_id = B.subscriber_id or R.offer_id = B.offer_id) group by B.model_id"
        + ") C on A.user_id = C.model_id"
        , nativeQuery = true)
    List<ModelSimple> findModels();
}
