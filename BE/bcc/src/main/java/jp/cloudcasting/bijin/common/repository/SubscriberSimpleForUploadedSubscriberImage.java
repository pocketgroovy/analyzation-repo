package jp.cloudcasting.bijin.common.repository;
  
import jp.cloudcasting.bijin.portal.dto.SubscriberSimpleForUploadedSubscriberImageDto;

/**
 * SubscriberSimpleForUploadedSubscriberImage
 */
public interface SubscriberSimpleForUploadedSubscriberImage {
	
	SubscriberSimpleForUploadedSubscriberImageDto find(Long subscriberId);
}