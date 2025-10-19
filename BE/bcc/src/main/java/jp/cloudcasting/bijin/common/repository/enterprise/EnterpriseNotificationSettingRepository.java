package jp.cloudcasting.bijin.common.repository.enterprise;

import jp.cloudcasting.bijin.common.entity.enterprise.EnterpriseNotificationSetting;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/**
 * Created 2020.07.29
 */
public interface EnterpriseNotificationSettingRepository  extends JpaRepository<EnterpriseNotificationSetting, Long>, JpaSpecificationExecutor<EnterpriseNotificationSetting> {
}
