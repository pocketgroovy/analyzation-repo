package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.UserLight;
import jp.cloudcasting.bijin.common.entity.AdminRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * 軽量ユーザー テーブルリポジトリ
 */
public interface UserLightRepository extends JpaRepository<UserLight, Long>, JpaSpecificationExecutor<UserLight> {
	
}
