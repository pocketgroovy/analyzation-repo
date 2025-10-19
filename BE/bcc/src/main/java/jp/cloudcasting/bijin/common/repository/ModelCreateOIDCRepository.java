package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.Model;
import jp.cloudcasting.bijin.common.entity.ModelCreateOIDC;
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
public interface ModelCreateOIDCRepository extends JpaRepository<ModelCreateOIDC, Long>, JpaSpecificationExecutor<ModelCreateOIDC> {

}