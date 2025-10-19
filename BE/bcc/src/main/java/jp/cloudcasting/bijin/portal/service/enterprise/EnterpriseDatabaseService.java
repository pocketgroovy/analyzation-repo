package jp.cloudcasting.bijin.portal.service.enterprise;


import java.util.ArrayList;
import java.util.Date;
import java.util.Objects;
import java.util.Optional;
import java.util.List;
import java.util.Iterator;

import jp.cloudcasting.bijin.common.entity.enterprise.*;
import jp.cloudcasting.bijin.common.repository.enterprise.*;
import jp.cloudcasting.bijin.portal.dto.*;
import jp.cloudcasting.bijin.portal.dto.enterprise.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jp.cloudcasting.bijin.common.exception.BCCEntityNotFoundException;
import jp.cloudcasting.bijin.common.entity.*;
import jp.cloudcasting.bijin.common.repository.*;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.form.*;
import jp.cloudcasting.bijin.portal.form.enterprise.*;
import jp.cloudcasting.bijin.portal.util.*;
import jp.cloudcasting.bijin.portal.Constants.Common.AccountType;

@Service
public class EnterpriseDatabaseService {

	private static final Logger LOGGER = LoggerFactory.getLogger(EnterpriseDatabaseService.class);

	@Autowired
	EnterpriseCastPagingRepository enterpriseCastPagingRepository;

	@Autowired
	EnterpriseTagsRepository enterpriseTagsRepository;

	@Autowired
	EnterpriseTagsPagingRepository enterpriseTagsPagingRepository;

	@Autowired
	EnterpriseModelsTagsRepository enterpriseModelsTagsRepository;

	@Autowired
	EnterpriseJobsTagsRepository enterpriseJobsTagsRepository;

	@Autowired
	ModelLightRepository modelLightRepository;

	@Autowired
	EnterpriseTemplatesRepository enterpriseTemplatesRepository;

	@Autowired
	ModelRepository modelRepository;

	@Autowired
	CommonMessagesPagingRepository commonMessagesPagingRepository;

	@Autowired
    CommonMessagesRepository commonMessagesRepository;

	@Autowired
	EnterpriseJobHistoryForCastPagingRepository enterpriseJobHistoryForCastPagingRepository;

	@Autowired
	EnterpriseCopyrightAgreementPagingRepository enterpriseCopyrightAgreementPagingRepository;

	@Autowired
	EnterpriseOfferPagingRepository enterpriseOfferPagingRepository;

	@Autowired
	JobRepository jobRepository;

	@Autowired
	OfferRepository offerRepository;

	@Autowired
	JobSimpleRepository jobSimpleRepository;

	@Autowired
	SubscriberRepository subscriberRepository;

	@Autowired
	EnterpriseCastMessagePagingRepository enterpriseCastMessagePagingRepository;

	@Autowired
	EnterpriseUpdateInformationPagingRepository enterpriseUpdateInformationPagingRepository;

	@Autowired
	NoticeRepository noticeRepository;

	@Autowired
	EnterpriseAccessTokensRepository enterpriseAccessTokensRepository;

	@Autowired
	EnterpriseProductionRepository enterpriseProductionRepository;

	@Autowired
	EnterpriseModelsTagsUtilRepository enterpriseModelsTagsUtilRepository;

	@Autowired
	EnterprisePossibleOfferPagingRepository enterprisePossibleOfferPagingRepository;

	@Autowired
	EnterpriseEntryCastSelectPagingRepository enterpriseEntryCastSelectPagingRepository;

	@Autowired
	EnterpriseEntryCastRecommendSelectPagingRepository enterpriseEntryCastRecommendSelectPagingRepository;

	@Autowired
	EnterpriseDoneOfferPagingRepository enterpriseDoneOfferPagingRepository;

	@Autowired
	EnterpriseEntryModelRepository enterpriseEntryModelRepository;

	@Autowired
	ClientRepository clientRepository;

	@Autowired
	EnterpriseSummaryCountRepository enterpriseSummaryCountRepository;

	@Autowired
	EnterpriseAgencyRepository enterpriseAgencyRepository;

	@Autowired
	EnterpriseNotificationSettingRepository enterpriseNotificationSettingRepository;

	@Autowired
	UserLightRepository userLightRepository;

	@Autowired
	AgencySuperLiteRepository agencySuperLiteRepository;

	@Autowired
	EPJobHistoryRepository epJobHistoryRepository;

	@Autowired
	UserRepository userRepository;

	@Autowired
	EnterpriseSuggestionOfferPagingRepository enterpriseSuggestionOfferPagingRepository;

	/***********************************************************************
	 * message
	 ***********************************************************************/

	/**
	 * メッセージ取得
	 *
	 * @param senderId
	 * @param receiverId
	 * @return
	 */
	public List<CommonMessage> getCommonMessages(long senderId, long receiverId) {
	    return commonMessagesRepository.findThread(senderId, receiverId);
	}

	/**
	 * メッセージ登録
	 *
	 * @param form
	 * @return
	 */
	public CommonMessage save(CreateEnterpriseMessageForm form) {
		Date now = new Date();
		CommonMessage entity = new CommonMessage(
		        form.getSenderUserId(),
				form.getReceiverUserId(),
				Objects.nonNull(form.getMessage()) ? form.getMessage() : "",
				form.getAttached(),
				form.isHasRead(),
				form.getCreatedAt()
		);
		entity = commonMessagesRepository.save(entity);
		return entity;
	}

	/**
	 * 既読化
	 *
	 * @param messageId
	 * @return
	 */
	public boolean readMessage(int messageId) {
		System.out.println("==== before repository");
		CommonMessage message = commonMessagesRepository.findOneById(messageId);
		if (Objects.nonNull(message)) {
			message.setHasRead(true);
			commonMessagesRepository.save(message);
			return message.isHasRead();
		} else {
			return false;
		}
	}

	/**
	 * メッセージ付随のキャスト取得
	 *
	 * @param senderUserId
	 * @param agencyCode
	 * @param offset
	 * @param size
	 * @param query
	 * @param order
	 * @return
	 */
	public Page<CastWithMessageDto> findCastsWithMessage(
			final long senderUserId,
			final String agencyCode,
			final int offset,
			final int size,
			String query,
			String order
	) {
		return commonMessagesPagingRepository.findCastsWithMessage(senderUserId, agencyCode, offset, size, query, order);
	}

	/**
	 * タグのID群からprofile_codeを取得
	 * @param tagIds
	 * @return
	 */
	public List<String> getProfileCodesByTagIds(List<Integer> tagIds) {
	    return enterpriseModelsTagsUtilRepository.getProfileCodesByTagIds(tagIds);
	}

	public List<EnterpriseModelTagDto> getUserIdsByProfileCodes(String agencyCode, List<String> profileCodes) {
		return enterpriseModelsTagsUtilRepository.getUserIdsByProfileCodes(agencyCode, profileCodes);
	}

	public List<EnterpriseModelTagDto> getUserIdsByAgencyCode(String agencyCode) {
		return enterpriseModelsTagsUtilRepository.getUserIdsByAgencyCode(agencyCode);
	}

	/**
	 * クライアントとのメッセージ一覧取得
	 * 
	 * @param agencyCode
	 * @param pageNumber
	 * @param pageSize
	 * @param word
	 * @param refine
	 * @param sort
	 * @return
	 */
	public Page<EnterpriseMessageListDto> getClientMessage(final String agencyCode, final int pageNumber, final int pageSize, final String word, final int sort, final int refine) {
		PageRequest pageRequest = new PageRequest(pageNumber, pageSize);
		return enterpriseCastMessagePagingRepository.findCastMessages(agencyCode, word, refine, sort, pageRequest);
	}

	/**
	 * オファーのメッセージ一覧取得
	 * 
	 * @param agencyCode
	 * @param pageNumber
	 * @param pageSize
	 * @param word
	 * @param refine
	 * @param sort
	 * @return
	 */
	public Page<EnterpriseMessageListDto> getOfferMessage(final long enterpriseId, final String agencyCode, final int pageNumber, final int pageSize, final String word, final byte status) {
		PageRequest pageRequest = new PageRequest(pageNumber, pageSize);
		return enterpriseCastMessagePagingRepository.findOfferMessageFilterWithSearchType(enterpriseId, status, word
		, null, null, pageRequest, agencyCode, AccountType.ORGANIZER_ACCOUNT_ID, null);
	}

	/**
	 * オーガナイザー: タレントページ取得
	 * @param pageNumber ページ番号 (0開始)
	 * @param pageSize ページあたりのアイテム数
	 * @return タレントリスト
	 */
	public Page<EnterpriseCastManagementDto> getCastManagementPage(
			final String name,
			final String profileCode,
			final Integer tagId,
			final Integer minHeight,
			final Integer maxHeight,
			final Long organizerId,
			final String agencyCode,
			int pageNumber,
			int pageSize,
			final String sortColumn,
			final String order,
			final String query,
			final byte entry
	) {
		PageRequest pageRequest = new PageRequest(pageNumber, pageSize);
		return enterpriseCastPagingRepository.castManagementFilter(name, profileCode, tagId, minHeight, maxHeight, order, sortColumn, query, organizerId, agencyCode, pageRequest, entry);
	}

	/**
	 * エージェント: キャストページ取得
	 * @param pageNumber ページ番号 (0開始)
	 * @param pageSize ページあたりのアイテム数
	 * @return タレントリスト
	 */
	public Page<EnterpriseCastAgentManagementDto> getCastAgentManagementPage(
			final String name,
			final String profileCode,
			final Integer tagId,
			final Integer minHeight,
			final Integer maxHeight,
			final Long organizerId,
			final String agencyCode,
			int pageNumber,
			int pageSize,
			final String sortColumn,
			final String order,
			final String query
	) {
		PageRequest pageRequest = new PageRequest(pageNumber, pageSize);
		return enterpriseCastPagingRepository.castAgentManagementFilter(name, profileCode, tagId, minHeight, maxHeight, order, sortColumn, query, organizerId, agencyCode, pageRequest);
	}

	public EnterpriseTags save(EnterpriseTags entity) {
		EnterpriseTags created = enterpriseTagsRepository.save(entity);
		return created;
	}

	public EnterpriseTags createEnterpriseTag(EnterpriseTags entity) {
		EnterpriseTags created = enterpriseTagsRepository.save(entity);
		return created;
	}

	public void createEnterpriseModelsTags(int tagId, String profileCodes)
	{
		// profileCodes
		if (Objects.nonNull(profileCodes) && !profileCodes.trim().equals("")) {
			String[] codes = profileCodes.split(",", 0);
			for (int i = 0; i < codes.length; i++) {
				String profileCode = codes[i];
				ModelLight cast = modelLightRepository.findActiveCastByProfileCode(profileCode);
				if (Objects.nonNull(cast)) {
					EnterpriseModelsTags enterpriseModelsTags = new EnterpriseModelsTags(profileCode, tagId);
					enterpriseModelsTagsRepository.save(enterpriseModelsTags);
				}
			}
		}
	}

	public EnterpriseTags updateEnterpriseTag(TagForm tagForm,int tagId ) {

		// enterprise_tagsを更新
		EnterpriseTags enterpriseTags = enterpriseTagsRepository.findTagById(tagForm.getId());
		enterpriseTags.setLabel(tagForm.getLabel());
		enterpriseTags.setMemo(tagForm.getMemo());
		EnterpriseTags updated = enterpriseTagsRepository.save(enterpriseTags);

		// profileCodes
		EnterpriseTags enterpriseTagsProfile = enterpriseTagsRepository.findTagById(tagForm.getId());
		if(Objects.nonNull(tagForm.getProfileCodes()) && Objects.nonNull(enterpriseTagsProfile.getModelTags())){
			String profileCodeFromDB="";
			for(Iterator<EnterpriseModelsTags> iterator = enterpriseTagsProfile.getModelTags().iterator(); iterator.hasNext();){
				EnterpriseModelsTags element = iterator.next();
				profileCodeFromDB += element.getProfileCode() + ",";
				if (!iterator.hasNext()) {
					profileCodeFromDB += element.getProfileCode();
				  }
			}
			if(!profileCodeFromDB.equals(tagForm.getProfileCodes())){
				String profileCodes = tagForm.getProfileCodes();
				//ユーザー削除
				enterpriseModelsTagsRepository.deleteTagById(tagId);
				//ユーザー追加
				if (Objects.nonNull(profileCodes)) {
					String[] codes = profileCodes.split(",", 0);
					for (int i = 0; i < codes.length; i++) {
						String profileCode = codes[i];
						ModelLight cast = modelLightRepository.findActiveCastByProfileCode(profileCode);
						if (Objects.nonNull(cast)) {
							EnterpriseModelsTags enterpriseModelsTags = new EnterpriseModelsTags(profileCode, updated.getId());
							enterpriseModelsTagsRepository.save(enterpriseModelsTags);
						}
					}
				}
			}
		}		

		return updated;
	}

	public void deleteEnterpriseTag(int tagId) {
		enterpriseModelsTagsRepository.deleteTagById(tagId);
		enterpriseTagsRepository.deleteTagById(tagId);
	}

	/**
	 * タグ検索
	 *
	 * @param userId
	 * @param offset
	 * @param size
	 * @param query
	 * @param order
	 * @return
	 */
	public Page<EnterpriseTagsDto> getTags(long userId, int offset, int size, String query, String order) {
		return enterpriseTagsPagingRepository.findTagsByUserId(userId, offset, size, query, order);
	}

	public EnterpriseTags getTagById(int tagId) {
		return enterpriseTagsRepository.findTagById(tagId);
	}

	public List<EnterpriseTags> getTagsByUserId(long userId) {
		return enterpriseTagsRepository.findTagsListByUserId(userId);
	}

	public void jobsTagsSave(long jobId, EnterpriseJobsTagsForm[] formList) {

		EnterpriseJobsTags entity;

		for (EnterpriseJobsTagsForm form : formList) {

			entity = new EnterpriseJobsTags();
			entity.setJobId(jobId);
			entity.setTagId(form.getId());

			if (form.getStatus() == (byte) 1) {
				enterpriseJobsTagsRepository.save(entity);
			} else {
				EnterpriseJobsTags enterpriseJobsTags = enterpriseJobsTagsRepository.getEnterpriseJobsTags(entity.getJobId(), entity.getTagId());
				if (enterpriseJobsTags != null) {
					enterpriseJobsTagsRepository.delete(enterpriseJobsTags);
				}
			}
		}
	}

	// jobに紐づくタグ取得
	public List<EnterpriseTags> findTagsListByJobId(long jobId) {
		return enterpriseTagsRepository.findTagsListByJobId(jobId);
	}

	// テンプレート一覧取得
	public List<EnterpriseTemplates> getTemplates(long userId) {
		return enterpriseTemplatesRepository.findTemplatesByUserIdOrderByCreateAt(userId);
	}

	// テンプレート取得
	public EnterpriseTemplates getTemplate(long userId, int templateId) {
		return enterpriseTemplatesRepository.findTemplateBycreatedByAndId(userId, templateId);
	}

	// テンプレート作成
	public EnterpriseTemplates saveTemplate(EnterpriseTemplates entity) {
		return enterpriseTemplatesRepository.save(entity);
	}

	// テンプレート編集
	public EnterpriseTemplates editTemplate(long userId, TemplateForm form) {
		EnterpriseTemplates entity = enterpriseTemplatesRepository.findTemplateBycreatedByAndId(userId, form.getId());
		entity.setTitle(form.getTitle());
		entity.setTemplate(form.getTemplate());
		return enterpriseTemplatesRepository.save(entity);
	}

	// テンプレート削除
	public void deleteTemplate(long userId, int templateId) {
		EnterpriseTemplates entity = enterpriseTemplatesRepository.findTemplateBycreatedByAndId(userId, templateId);
		enterpriseTemplatesRepository.delete(entity);
	}

	// プロダクション取得
	public EnterpriseProduction getProduction(long userId) {
		return enterpriseProductionRepository.findEnterpriseProductionProfileByUserId(userId);
	}

	// 通知設定取得
	public EnterpriseNotificationSettingDto getNotification(long userId, String agencyCode) {

		EnterpriseNotificationSettingDto notificationDto;
		EnterpriseNotificationSetting notification = enterpriseNotificationSettingRepository.findById(userId).orElse(null);
		Optional<AgencySuperLite> agency = agencySuperLiteRepository.findByAgencyCode(agencyCode);

		if(agency.isPresent() == false){
			notificationDto = new EnterpriseNotificationSettingDto(notification, false, userId, (byte)1);
		}else{
			notificationDto = new EnterpriseNotificationSettingDto(notification, true, userId, agency.get().getAuthorityLevel());
		}

		return notificationDto;
	}

	/*
	 * 通知設定編集
	 */
	public boolean editEnterpriseNotificationSetting(EditEnterpriseNotificationSettingForm form){
		UserLight entity = userLightRepository.findById(form.getUserId()).orElse(null);
		if (entity == null) throw new BCCEntityNotFoundException("Enterprise not found. userId : " + form.getUserId());

		EnterpriseNotificationSetting enterprise = enterpriseNotificationSettingRepository.findById(form.getUserId()).orElse(null);

		if(enterprise != null){
			enterprise.setVersion(enterprise.getVersion() + 1);
			EntityUtil.checkVersion(enterprise, enterprise.getVersion());
			enterprise.setCastAppointmentNotificationFlg(form.getCastAppointmentNotificationFlg() == null ? (byte)1 : form.getCastAppointmentNotificationFlg());
			enterprise.setMessageToCastNotificationFlg(form.getMessageToCastNotificationFlg() == null ? (byte)1 : form.getMessageToCastNotificationFlg());
			enterprise.setOfferToCastNotificationFlg(form.getOfferToCastNotificationFlg() == null ? (byte)1 : form.getOfferToCastNotificationFlg());
			enterprise.setMessageToEnterpriseNotificationFlg(form.getMessageToEnterpriseNotificationFlg() == null ? (byte)1 : form.getMessageToEnterpriseNotificationFlg());
			enterprise.setLineOnlyNotificationFlg(form.getLineOnlyNotificationFlg());
		}else{
			enterprise = new EnterpriseNotificationSetting(
				form.getUserId(),
				form.getCastAppointmentNotificationFlg() == null ? (byte)1 : form.getCastAppointmentNotificationFlg(),
				form.getMessageToCastNotificationFlg() == null ? (byte)1 : form.getMessageToCastNotificationFlg(),
				form.getOfferToCastNotificationFlg() == null ? (byte)1 : form.getOfferToCastNotificationFlg(),
				(byte)1,
				form.getMessageToEnterpriseNotificationFlg() == null ? (byte)1 : form.getMessageToEnterpriseNotificationFlg(),
				form.getLineOnlyNotificationFlg()
			);
		}
		enterpriseNotificationSettingRepository.saveAndFlush(enterprise);

		return true;
	}

	// プロダクション編集
	public EnterpriseProduction editProduction(long userId, EditEnterpriseProductionForm form) {
		EnterpriseProduction entity = enterpriseProductionRepository.findEnterpriseProductionProfileByUserId(userId);
		entity.setDisplayCastFeeFlg(form.isDisplayCastFeeFlg());
		entity.setCastFeeRatio(form.getCastFeeRatio());

		return enterpriseProductionRepository.save(entity);
	}
	
	public PublicModelProfileDto getModelByProfileCode(String agencyCode, String profileCode) {
		Optional<Model> entity = modelRepository.findActiveModel(profileCode);
		if (!entity.isPresent()) {
			return null;
		}
		if (entity.get().getIsOpenProfile() == 2) {
			return null;
		}
		if (entity.get().getAgencyCode() == null) {
			return null;
		}
		if (!entity.get().getAgencyCode().equals(agencyCode)) {
			return null;
		}
		return new PublicModelProfileDto(entity.get());
	}

	/**
	 * エントリーキャスト選択
	 * @param agencyCode
	 * @param pageNumber
	 * @param pageSize
	 * @param sortColumn
	 * @param offerStatus
	 * @return
	 */
	public Page<EnterpriseEntryCastSelectDto> getEntryCastSelectListPage(final Long organizerId, final String agencyCode, final long jobId, final int pageNumber, final int pageSize, final String sortColumn, final String word) {
		
		PageRequest pageRequest = new PageRequest(pageNumber, pageSize);
		return enterpriseEntryCastSelectPagingRepository.getEntryCastSelectListPage(organizerId, agencyCode, jobId, pageRequest, sortColumn, word);
	}

	/**
	 * Get cast recommend by job Id
	 */
	public Page<EnterpriseEntryCastRecommendSelectDto> getEntryCastRecommendSelectListPage(final Long organizerId, final String agencyCode, final long jobId, final int pageNumber, final int pageSize, final String sortColumn, final String word) {

		PageRequest pageRequest = new PageRequest(pageNumber, pageSize);
		return enterpriseEntryCastRecommendSelectPagingRepository.getEntryCastRecommendSelectListPage(organizerId, agencyCode, jobId, pageRequest, sortColumn, word);
	}


	/**
	 * キャスト報酬割合取得
	 */
	public int findCastFeeRatioByUserId(final long userId) {
		
		return clientRepository.findCastFeeRatioByUserId(userId);
	}

	/**
	 * エントリー可能オファー jobpage取得
	 * @param agencyCode
	 * @param pageNumber
	 * @param pageSize
	 * @param sortColumn
	 * @param offerStatus
	 * @return
	 */
	public Page<EnterprisePossibleOfferDto> getEntryPossibleOfferListPage(final String agencyCode, final int pageNumber, final int pageSize, final String sortColumn, final String erea, final List<Integer> offerTypeList, final String filter) {

		List<Integer> prefectureIdList = new ArrayList<Integer>();
		if (erea != null) {
			Integer regionValue;

			try {
				regionValue = new Integer(erea);
			} catch (NumberFormatException e) {
				// うまく取得できない場合は「全国」を対象
				regionValue = new Integer(0);
			}
			int[] array = Constants.Job.getPrefectureIdList(regionValue);
			for (int i = 0; i < array.length; i++) {
				prefectureIdList.add(array[i]);
			}
		}
		
		PageRequest pageRequest = new PageRequest(pageNumber, pageSize);
		return enterprisePossibleOfferPagingRepository.getEntryPossibleOfferListPage(agencyCode, pageRequest, sortColumn, prefectureIdList, offerTypeList, filter);
	}

	public Page<EnterprisePossibleOfferDto> getEntrySuggestionOfferListPage(final String agencyCode, final int pageNumber, final int pageSize, final String sortColumn, final List<Integer> offerTypeList, final String filter) {


		PageRequest pageRequest = new PageRequest(pageNumber, pageSize);
		return enterpriseSuggestionOfferPagingRepository.getEntrySuggestionOfferListPage(agencyCode, pageRequest, sortColumn, offerTypeList, filter);
	}

	/**
	 * エントリー済みオファー jobpage取得
	 * @param agencyCode
	 * @param pageNumber
	 * @param pageSize
	 * @param sortColumn
	 * @param offerStatus
	 * @return
	 */
	public Page<EnterpriseDoneOfferDto> getEntryDoneOfferListPage(final String agencyCode, final int pageNumber, final int pageSize, final String sortColumn, final String filterColumn) {		
		PageRequest pageRequest = new PageRequest(pageNumber, pageSize);
		return enterpriseDoneOfferPagingRepository.getEntryDoneOfferListPage(agencyCode, pageRequest, sortColumn, filterColumn);
	}

	/**
	 * 指名されたオファー jobpage取得
	 * @param organizer
	 * @param agency
	 * @param pageNumber
	 * @param pageSize
	 * @param requestNum
	 * @param sortColumn
	 * @param order
	 * @param searchValue
	 * @param searchColumn
	 * @param jobType
	 * @param offerStatus
	 * @return 
	 */
    public Page<EnterpriseOfferDto> getOfferNominationJobPage(final String agencyCode, final int pageNumber, final int pageSize, final String sortColumn, final String offerStatus) {
		PageRequest pageRequest = new PageRequest(pageNumber, pageSize);
		return enterpriseOfferPagingRepository.getEnterpriseJobPageByAgency(agencyCode, pageRequest, sortColumn, offerStatus);
	}
    
    /**
     * オファーステータス更新
     * @param id
     * @param status
     * @param orderId
     * @return
     */
	public OfferDto changeOfferStatus(final long id, byte status,Long orderId) {
		Offer entity = getOffer(id);
		if(status == 8 && entity.getStatus() == 9){
			status = 10;
			entity.setSettlementOrderId(orderId);
			if(entity.getJob().getClient().getSettlement().getAccountType() == Constants.ClientSettlement.AccountType.PAYPER.get() && entity.getJob().getClient().getSettlement().getPaymentType() == Constants.ClientSettlement.PaymentType.CARD.get()){
				entity.setSettlementStatus(Constants.Subscriber.SettlementStatus.SETTLEMENT_AFTER.get());
			}else{
				entity.setSettlementStatus(Constants.Subscriber.SettlementStatus.PASS_AFTER.get());
			}
    	}
    	if(status == 9 && entity.getStatus() == 8){
    		status = 10;
			entity.setSettlementStatus((byte)1);
			entity.setSettlementOrderId(orderId);
			if(entity.getJob().getClient().getSettlement().getAccountType() == Constants.ClientSettlement.AccountType.PAYPER.get() && entity.getJob().getClient().getSettlement().getPaymentType() == Constants.ClientSettlement.PaymentType.CARD.get()){
				entity.setSettlementStatus(Constants.Subscriber.SettlementStatus.SETTLEMENT_AFTER.get());
			}else{
				entity.setSettlementStatus(Constants.Subscriber.SettlementStatus.PASS_AFTER.get());
			}
    	}
    	if(status == 10){
    	    entity.setSettlementOrderId(orderId);
    	}
		entity.setStatus(status);

		entity = offerRepository.save(entity);
		return new OfferDto(entity);
	}
	
	/**
     * クライアント: 案件に参加しているキャスト一覧の取得
     */
    public OfferDto getSubscribersListByJob(final long jobId, final long userId) {
		// 指名案件
		Offer offer = offerRepository.findOfferByJobIdAndModelId(jobId, userId);

		Optional<Job> job = jobRepository.findById(jobId);
		return new OfferDto(offer, job.get());
	}

	// 応募済み所属キャスト
	public List<EnterpriseEntryModel> getAppliedAffiliationCastList(final long jobId, final String agencyCode) {
		return enterpriseEntryModelRepository.getAppliedAffiliationCastList(jobId, agencyCode);
	}

	// 確定済み所属キャスト
	public List<EnterpriseEntryModel> getConfirmedAffiliationCastList(final long jobId, final String agencyCode) {
		return enterpriseEntryModelRepository.getConfirmedAffiliationCastList(jobId, agencyCode);
	}
	
	/**
     * 募集オファー詳細取得（エントリー）
     */
    public JobDto getRecruitmentOffer(final long jobId) {
		JobSimple job = jobSimpleRepository.findById(jobId).orElse(null);
		return new JobDto(job);
	}

	public Page<EnterpriseJobHistoryForCastDto> getJobHistoryPage(long userId, int pageNumber, int pageSize, int sort) {
		PageRequest pageRequest = new PageRequest(pageNumber, pageSize);
		return enterpriseJobHistoryForCastPagingRepository.getJobHistoryPage(pageRequest, userId, sort);
	}

	public Page<EnterpriseCopyrightAgreementDto> getCopyrightAgreementPage(long userId, int pageNumber, int pageSize, int filter) {
		PageRequest pageRequest = new PageRequest(pageNumber, pageSize);
		return enterpriseCopyrightAgreementPagingRepository.getCopyrightAgreementPage(pageRequest, userId, filter);
	}
	
	public boolean isExistAffiliationCast(long userId, String agencyCode) {
		return modelLightRepository.isExistAffiliationCast(userId, agencyCode) == 1 ? true : false;
	}

	/**
	 * 更新情報の取得
	 * @param agencyCode
	 * @param clientId
	 * @param offset
	 * @param size
	 * @return
	 */
	public Page<EnterpriseUpdateInformationDto> findUpdateInformation(String agencyCode, int offset, int size) {
    	return enterpriseUpdateInformationPagingRepository.findUpdateInformation(agencyCode, offset, size);
	}

	/**
	 * お知らせ
	 * @param offset
	 * @param size
	 * @return
	 */
	public Page<NoticeForEndUserDto> findNoticesForEnterpriseWithPage(int offset, int size) {
		PageRequest pageRequest = new PageRequest(offset, size);
		Page<Notice> noticePage = noticeRepository.findNoticesForEnterpriseWithPage(pageRequest);
		return noticePage.map(NoticeForEndUserDto::new);
	}

	/**
	 * LINEアクセストークンを保存
	 *
	 * @param accessToken
	 * @param userId
	 */
	public void saveLineAccessToken(final String accessToken, final long clientId) {
		EnterpriseAccessToken enterpriseAccessToken;
	    if (enterpriseAccessTokensRepository.countAccessToken(clientId) > 0) {
			enterpriseAccessToken = enterpriseAccessTokensRepository.findById(clientId).orElse(null);
		} else {
	        enterpriseAccessToken = new EnterpriseAccessToken();
	        enterpriseAccessToken.setClientId(clientId);
		}
		enterpriseAccessToken.setLine(accessToken);
	    enterpriseAccessTokensRepository.save(enterpriseAccessToken);
	}

	/**
	 * チャート表示用に年単位でのサマリーデータを取得
	 *
	 * @param userId
	 * @param typeId
	 * @param targetId
	 * @param begin
	 * @param end
	 * @return
	 */
	public List<EnterpriseSummaryCount> getEnterpriseSummaryCount(long userId, int typeId, int targetId, java.sql.Date begin, java.sql.Date end) {
		List<EnterpriseSummaryCount> summaries = enterpriseSummaryCountRepository.findByTarget(userId, typeId, targetId, begin, end);
		return summaries;
	}
	
	/**
     * オファー取得
     */
    private Offer getOffer(Long id) {
    	Offer entity = offerRepository.findById(id).orElse(null);
		if (entity == null) throw new BCCEntityNotFoundException("Offer not found. id : " + id);
		return entity;
	}


	public EnterpriseProduction getEnterpriseProduction(long id) {
		return enterpriseProductionRepository.findEnterpriseProductionProfileByUserId(id);
	}

	public EnterpriseAgency getEnterpriseAgency(long id) {
		return enterpriseAgencyRepository.findAgencyByUserId(id);
	}

	public void registPageCastEditProduction(long id, RegistPageCastForm form) {
		EnterpriseProduction entity = enterpriseProductionRepository.findEnterpriseProductionProfileByUserId(id);
		entity.setCastRegistPrivateFlg(form.isCastRegistPrivateFlg());
		entity.setDisplayCastPanelFlg(form.isDisplayCastPanelFlg());
		if ("delete".equals(form.getCastPanelImg())) {
			entity.setCastPanelImg(null);
		}
		if (form.getCastPanelImg() != null) {
			entity.setCastPanelImg(form.getCastPanelImg());
		}
		enterpriseProductionRepository.save(entity);
	}

	public void registPageCastEditAgent(long id, RegistPageCastForm form) {
		EnterpriseAgency entity = enterpriseAgencyRepository.findAgencyByUserId(id);
		entity.setCastRegistPrivateFlg(form.isCastRegistPrivateFlg());
		entity.setDisplayCastPanelFlg(form.isDisplayCastPanelFlg());
		if (form.getCastPanelImg() != null) {
			entity.setCastPanelImg(form.getCastPanelImg());
		}
		if ("delete".equals(form.getCastPanelImg())) {
			entity.setCastPanelImg(null);
		}
		enterpriseAgencyRepository.save(entity);
	}

	public void registPageClientEditAgent(long id, RegistPageClientForm form) {
		EnterpriseAgency entity = enterpriseAgencyRepository.findAgencyByUserId(id);
		if (form.getClientLogoImg() != null) {
			entity.setClientLogoImg(form.getClientLogoImg());
		}
		if ("delete".equals(form.getClientLogoImg())) {
			entity.setClientLogoImg(null);
		}
		entity.setCatchPhrase(form.getCatchPhrase());
		entity.setAboutLede(form.getAboutLede());
		if (form.getClientAboutImg1() != null) {
			entity.setClientAboutImg1(form.getClientAboutImg1());
		}
		if ("delete".equals(form.getClientAboutImg1())) {
			entity.setClientAboutImg1(null);
		}
		if (form.getClientAboutImg2() != null) {
			entity.setClientAboutImg2(form.getClientAboutImg2());
		}
		if ("delete".equals(form.getClientAboutImg2())) {
			entity.setClientAboutImg2(null);
		}
		if (form.getClientBackgroundImg() != null) {
			entity.setClientBackgroundImg(form.getClientBackgroundImg());
		}
		if ("delete".equals(form.getClientBackgroundImg())) {
			entity.setClientBackgroundImg(null);
		}
		enterpriseAgencyRepository.save(entity);
	}

	/**
	 * Get jobs applied page in EP
	 * @param pageNumber page number
	 * @param pageSize page size
	 * @param offerStatus status of offer
	 * @return page of EP job history
	 */
	public Page<EPJobHistoryDto> getJobsAppliedPagesEP(final Long epUserId, final int pageNumber, final int pageSize, final String jobType, final String offerStatus) {
		PageRequest pageRequest = new PageRequest(pageNumber, pageSize);
		return epJobHistoryRepository.getEPJobHistory(epUserId, jobType, offerStatus, pageRequest);
	}

}
