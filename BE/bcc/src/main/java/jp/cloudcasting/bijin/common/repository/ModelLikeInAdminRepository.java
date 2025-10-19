package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.ModelLikeInAdmin;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Model like in admin/client
 */
public interface ModelLikeInAdminRepository extends JpaRepository<ModelLikeInAdmin, Long>, JpaSpecificationExecutor<ModelLikeInAdmin> {

    // Find active model like by client Id
    @Query(value = "SELECT ml.id, ml.model_id, ml.client_id, m.profile_code, u.name, m.bms_image_hash1, ml.status FROM model_like ml INNER JOIN model m ON ml.model_id = m.user_id INNER JOIN user u ON ml.model_id = u.id WHERE ml.status = 1 AND ml.client_id = :clientId ORDER BY ml.id DESC",
            countQuery = "SELECT count(1) FROM model_like ml WHERE ml.client_id =:clientId AND ml.status = 1",
            nativeQuery = true)
    Page<ModelLikeInAdmin> findActiveModelLikesByClientId(Pageable pageRequest, @Param("clientId") long clientId);

}