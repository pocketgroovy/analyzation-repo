package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.PopupNotification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PopupNotificationRepository extends JpaRepository<PopupNotification, Long> {

//	@Modifying(clearAutomatically = true)
//	@Query(value = "UPDATE popup_notification SET public_status = 0 WHERE id =:id", nativeQuery = true)
//	void updatePopupNotificationIntoPrivate(long id);

	PopupNotification findPopupNotificationByPublicState(Boolean publicState);

	@Modifying(clearAutomatically = true)
	@Query(value = "UPDATE popup_notification SET public_state = 0 WHERE public_state = 1", nativeQuery = true)
	void updateAllPopupNotificationFromPublicIntoPrivate();

	@Modifying(clearAutomatically = true)
	@Query(value = "UPDATE popup_notification SET version = version + 1 WHERE id = :id", nativeQuery = true)
	void updateVersion(@Param(value = "id") long id);
}
