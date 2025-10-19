package jp.cloudcasting.bijin.portal.service;

import java.util.Objects;
import jp.cloudcasting.bijin.common.entity.PopupNotification;
import jp.cloudcasting.bijin.common.exception.BCCEntityNotFoundException;
import jp.cloudcasting.bijin.common.repository.PopupNotificationRepository;
import jp.cloudcasting.bijin.portal.form.AdminCreatePopupNotificationForm;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class PopupNotificationService  {

	private static String IMAGE_UPLOAD_DIRECTORY = "popup";

	@Autowired
	PopupNotificationRepository popupNotificationRepository;

	@Autowired
	FileService fileService;

	/**
	 * Aws bucket name.
	 */
	@Value("${aws.s3.bucket-name}")
	private String awsBucketName;

	public Page<PopupNotification> getPopupNotificationPage(int pageNumber, int pageSize) {
		PageRequest pageRequest = PageRequest.of(pageNumber, pageSize, Sort.by(Sort.Direction.DESC, "publicState", "id"));
		return popupNotificationRepository.findAll(pageRequest);
	}

	public PopupNotification getPopupNotification(long id) {
		PopupNotification popupNotification = popupNotificationRepository.findById(id).orElse(null);

		if(Objects.isNull(popupNotification)) {
			throw new BCCEntityNotFoundException("popup notification id is not existed: " + id);
		}
		return popupNotification;
	}

	/**
	 * Updates or creates a popup notification based on the information provided in the AdminCreatePopupNotificationForm.
	 *
	 * If the form's ID is 0, a new popup notification is created with the given details. If the ID exists,
	 * the existing popup notification is updated with the provided data.
	 *
	 * @param form The AdminCreatePopupNotificationForm containing information for either creating or updating a popup notification.
	 * @throws BCCEntityNotFoundException If an ID is provided in the form, but no matching popup notification exists in the repository.
	 */
	public void updatePopupNotification(AdminCreatePopupNotificationForm form, MultipartFile image) {
		PopupNotification popupNotification;

		if (Objects.isNull(form.getId())) {
			// Create a new popup notification if the ID is 0
			popupNotification = new PopupNotification(form.getTitle(), form.getLeadSentence(), form.getImage(), form.getLinkName(), form.getUrl(), form.getPublicState());

			// If the new notification is public, update all existing notifications to private
			if (form.getPublicState()) {
				popupNotificationRepository.updateAllPopupNotificationFromPublicIntoPrivate();
			}
		} else {
			// Update an existing popup notification if the ID exists
			popupNotification = popupNotificationRepository.findById(form.getId()).orElse(null);

			// Throw an exception if no matching popup notification is found for the provided ID
			if (Objects.isNull(popupNotification)) {
				throw new BCCEntityNotFoundException("Popup notification ID does not exist: " + form.getId());
			} else {
				// Update the fields of the existing popup notification
				popupNotification.setTitle(form.getTitle());
				popupNotification.setLeadSentence(form.getLeadSentence());
				popupNotification.setImage(form.getImage());
				popupNotification.setLinkName(form.getLinkName());
				popupNotification.setUrl(form.getUrl());

				// If the notification is made public, update all existing notifications to private
				if (form.getPublicState()) {
					popupNotificationRepository.updateAllPopupNotificationFromPublicIntoPrivate();
				}

				// Update the public state and set the display flag to true
				popupNotification.setPublicState(form.getPublicState());
				popupNotificationRepository.updateVersion(form.getId());
			}
		}

		// Save the updated or new popup notification to the repository
		PopupNotification popup = popupNotificationRepository.save(popupNotification);
		//Upload image to S3
		if (Objects.nonNull(image)) {
			String directory = IMAGE_UPLOAD_DIRECTORY + "/" + popup.getId() + "/" + "image.png";
			fileService.uploadFileToS3(awsBucketName, image, directory);
			popup.setImage("/uploaded/" + directory);
		}

	}

	public void deletePopupNotification(long id) {
		PopupNotification popupNotification = popupNotificationRepository.findById(id).orElse(null);

		if(Objects.isNull(popupNotification)) {
			throw new BCCEntityNotFoundException("popup notification id is not existed: " + id);
		} else {
			popupNotificationRepository.delete(popupNotification);
		}
	}

	public PopupNotification getPublicPopupNotification() {
		return popupNotificationRepository.findPopupNotificationByPublicState(true);
	}

}
