package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.ModelLike;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

/**
 * Created by t-iihara on 2017/03/07.
 */
public interface ModelLikeRepository extends JpaRepository<ModelLike, Long>, JpaSpecificationExecutor<ModelLike> {

    //有効なお気に入りを取得
    @Query("SELECT m FROM ModelLike m WHERE m.status = 1 ORDER BY m.id DESC")
    Page<ModelLike> findActiveModelLikes(Pageable pageRequest);
    
    //クライアントIDから有効なお気に入りを取得
    @Query("SELECT m FROM ModelLike m WHERE m.status = 1 AND m.clientId = :clientId ORDER BY m.id DESC")
    Page<ModelLike> findActiveModelLikesByClientId(Pageable pageRequest,@Param("clientId") long clientId);

    //クライアントIDから有効でかつ在籍しているお気に入りモデルの一覧を取得
    @Query("SELECT m FROM ModelLike m WHERE m.status = 1 AND m.clientId = :clientId AND m.model.user.userStatus = 1")
    Page<ModelLike> findActiveAllModelLikesByClientId(Pageable pageRequest,@Param("clientId") long clientId);
    
    //クライアントIDとモデルIDからお気に入りを取得
    @Query("SELECT m FROM ModelLike m WHERE m.clientId = :clientId AND m.modelId = :modelId")
    List<ModelLike> findModelLikeByClientIdAndModelId(@Param("clientId") long clientId,@Param("modelId") long modelId);

    // Check if model like is exist
    @Query(value = "SELECT 1 FROM model_like ml INNER JOIN model m on ml.model_id = m.user_id WHERE ml.client_id = :clientId and m.profile_code = :profileCode", nativeQuery = true)
    Byte checkModelLikeExists(@Param("profileCode") String profileCode, Long clientId);

}