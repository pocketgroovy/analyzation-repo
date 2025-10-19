package jp.cloudcasting.bijin.portal.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import jp.cloudcasting.bijin.common.crypto.Crypto;
import jp.cloudcasting.bijin.common.entity.*;
import jp.cloudcasting.bijin.common.enums.IncreaseType.IncreaseRemunerationType;
import jp.cloudcasting.bijin.common.enums.castRank.CastRank;
import jp.cloudcasting.bijin.common.enums.message.OfferStatus;
import jp.cloudcasting.bijin.common.exception.*;
import jp.cloudcasting.bijin.common.repository.*;
import jp.cloudcasting.bijin.common.repository.impl.*;
import jp.cloudcasting.bijin.common.service.Line.LineNotify;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.Constants.Common.AccountType;
import jp.cloudcasting.bijin.portal.config.MessagePasswordEncoderConfig;
import jp.cloudcasting.bijin.portal.dto.*;
import jp.cloudcasting.bijin.portal.dto.admin.CastPaymentStatementMonthDto;
import jp.cloudcasting.bijin.portal.dto.admin.OrganizerPaymentStatementMonthDto;
import jp.cloudcasting.bijin.portal.dto.agent.ClientJobDto;
import jp.cloudcasting.bijin.portal.dto.enterprise.EnterpriseJobSubscriberLimitDto;
import jp.cloudcasting.bijin.portal.dto.enterprise.EnterpriseClientJobListDto;
import jp.cloudcasting.bijin.portal.dto.csv.SettlementOrderCsvDto;
import jp.cloudcasting.bijin.portal.dto.model.PaymentDetailDto;
import jp.cloudcasting.bijin.portal.dto.model.ModelMessageSearchDto;
import jp.cloudcasting.bijin.portal.dto.model.UpdateFeeDto;
import jp.cloudcasting.bijin.portal.dto.model.UpdateWorkEndDatetimeDto;
import jp.cloudcasting.bijin.portal.dto.model.*;
import jp.cloudcasting.bijin.portal.dto.admin.AdminPaymentRecordDto;
import jp.cloudcasting.bijin.portal.dto.profile.sns.CastSnsLabelDto;
import jp.cloudcasting.bijin.portal.form.*;
import jp.cloudcasting.bijin.portal.form.admin.AdminCastDetailSearchForm;
import jp.cloudcasting.bijin.portal.form.admin.AdminCastModelListSearchForm;
import jp.cloudcasting.bijin.portal.form.admin.AdminEditProfileLimitedForm;
import jp.cloudcasting.bijin.portal.service.calculator.WikiCastInformationService;
import jp.cloudcasting.bijin.portal.util.*;
import jp.cloudcasting.bijin.v2.client.cci.CciProperties;
import jp.cloudcasting.bijin.v2.model.dto.CastMessageCancelDto;
import jp.cloudcasting.bijin.v2.model.enums.CancelType;
import jp.cloudcasting.bijin.v2.repository.JobCancelRepository;
import jp.cloudcasting.bijin.v2.service.JobCancelService;
import jp.cloudcasting.bijin.v2.util.NumericUtils;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.jpa.domain.JpaSort;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.thymeleaf.util.ListUtils;
import org.hashids.Hashids;

import javax.mail.MessagingException;
import javax.persistence.criteria.Expression;
import javax.persistence.criteria.Predicate;
import javax.transaction.Transactional;

import java.io.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.security.SecureRandom;
import java.sql.Timestamp;
import java.text.*;
import java.time.temporal.ChronoUnit;
import java.time.LocalDate;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.Date;

@Service
public class DatabaseService {

	private final Logger LOGGER = LoggerFactory.getLogger(WikiCastInformationService.class);

	@Autowired
	UserRepository userRepository;

	@Autowired
	UserLightRepository userLightRepository;

	@Autowired
	ClientRepository clientRepository;

	@Autowired
	ClientSimpleRepository clientSimpleRepository;

	@Autowired
	ClientHeaderInfoRepository clientHeaderInfoRepository;

	@Autowired
	ClientSettlementRepository clientSettlementRepository;

	@Autowired
	ClientSettlementLightForClientEditRepository clientSettlementLightForClientEditRepository;

	@Autowired
	AgencyRepository agencyRepository;

	@Autowired
	JobRepository jobRepository;

	@Autowired
	JobForCastRepository jobForCastRepository;

	@Autowired
	SubscriberRepository subscriberRepository;

	@Autowired
	MessageRepository messageRepository;

	@Autowired
	ClientPagingRepository clientPagingRepository;

	@Autowired
	JobPagingRepository jobPagingRepository;

	@Autowired
	SubscriberPagingRepository subscriberPagingRepository;

	@Autowired
	SubscriberForListRepository subscriberForListRepository;

	@Autowired
	OfferPagingRepository offerReportPagingRepository;

	@Autowired
	GenretagRepository genretagRepository;

	@Autowired
	GenreDefaultTagRepository genreDefaultTagRepository;

	@Autowired
	GenreTagListCsvRepository genreTagListCsvRepository;

	@Autowired
	UsergenretagRepository usergenretagRepository;

	@Autowired
	PasswordEncoder passwordEncoder;

	@Autowired
	ModelRepository modelRepository;

	@Autowired
	ModelLightRepository modelLightRepository;

	@Autowired
    ModelSimpleRepository modelSimpleRepository;

	@Autowired
	BankAccountOldRepository bankAccountRepository;

	@Autowired
	BankAccountLiteRepository bankAccountLiteRepository;

	@Autowired
	OrganizerBankAccountOldRepository organizerBankAccountRepository;

	@Autowired
	OfferRepository offerRepository;

	@Autowired
	OfferTalentRepository offerTalentRepository;

	@Autowired
	OfferModelRepository offerModelRepository;

	@Autowired
	OfferShallowRepository offerShallowRepository;

	@Autowired
	CastPagingRepository castPagingRepository;

	@Autowired
	ModelSearchPagingRepository modelSearchPagingRepository;

	@Autowired
	UserSearchPagingRepository userSearchPagingRepository;

	@Autowired
	JobSearchPagingRepository jobSearchPagingRepository;

	@Autowired
	SettlementOrderRepository settlementOrderRepository;

	@Autowired
	SettlementConfigRepository settlementConfigRepository;

	@Autowired
	PagingRepository<SettlementOrder> settlementOrderPagingRepository;

	@Autowired
	SettlementClientOrderPagingRepository settlementClientOrderPagingRepository;

	@Autowired
    OfferPagingRepository offerPagingRepository;

    @Autowired
    AgencyPagingRepository agencyPagingRepository;

	@Autowired
    AgencyLightPagingRepository agencyLightPagingRepository;

	@Autowired
	ReportRepository reportRepository;

	@Autowired
	NoticeRepository noticeRepository;

	@Autowired
	ModelLikeRepository modelLikeRepository;

	@Autowired
	SnsRepository snsRepository;

	@Autowired
	OfferItemRepository offerItemRepository;

	@Autowired
	CastMessagePagingRepository castMessagePagingRepository;

	@Autowired
	AppointCastPagingRepository appointCastPagingRepository;

	@Autowired
	GenretagPagingRepository genretagPagingRepository;

	@Autowired
	ViolationPagingRepository violationPagingRepository;

	@Autowired
	PagingRepository<Notice> noticePagingRepository;

    @Autowired
    ModelSubProfileRepository modelSubProfileRepository;

    @Autowired
    CastUseCountRepository castUseCountRepository;

    @Autowired
    ClientUseCountRepository clientUseCountRepository;

	@Autowired
	ClientReportSearchPagingRepotory clientReportSearchPagingRepotory;

	@Autowired
	OrganizerManageCountRepository organizerManageCountRepository;

	@Autowired
	AgentManageCountRepository agentManageCountRepository;

	@Autowired
	ModelLimitDtoRepository modelLimitDtoRepository;

	@Autowired
	SettlementOrderDtoRepository settlementOrderDtoRepository;

    @Autowired
    SettlementOrderService settlementOrderService;

    @Autowired
    SettlementOrderCsvDtoRepository settlementOderCsvDtoRepository;

    @Autowired
    AdminPaymentRecordPagingRepository adminPaymentRecordPagingRepository;

    @Autowired
    AdminPaymentRecordRepository adminPaymentRecordRepository;

    @Autowired
    IncreaseRemunerationRepository increaseRemunerationRepository;

    @Autowired
    IncreaseRemunerationPagingRepository increaseRemunerationPagingRepository;

    @Autowired
    GenreRepository genreRepository;

    @Autowired
    FeatureRepository featureRepository;

    @Autowired
    CastGenreRepository castGenreRepository;

    @Autowired
    CastGenreRelationRepository castGenreRelationRepository;

    @Autowired
    SearchCastRecommendJobsRepository searchCastRecommendJobsRepository;

	@Autowired
	SubscriberSimpleRepository subscriberSimpleRepository;

	@Autowired
	OfferSimpleRepository offerSimpleRepository;

	@Autowired
	OfferProfileRepository offerProfileRepository;

	@Autowired
	JobSimpleRepository jobSimpleRepository;

    @Autowired
    JobMailRepository jobMailRepository;

    @Autowired
	OfferCreateRepository offerCreateRepository;

	@Autowired
	OfferLightRepository offerLightRepository;

	@Autowired
	SubscriberLightRepository subscriberLightRepository;

  	@Autowired
	CastListRepository castListRepository;

	@Autowired
	TagCastlistRepository tagCastlistRepository;

	@Autowired
	TagCastlistPagingRepository tagCastlistPagingRepository;

	@Autowired
  	UsergenretagCustomRepository usergenretagCustomRepository;

	@Autowired
	SkillGenreRepository skillGenreRepository;

	@Autowired
	SkillRepository skillRepository;

	@Autowired
	ModelCsvRepository modelCsvRepository;

	@Autowired
	ClientCsvRepository clientCsvRepository;

	@Autowired
  	ReportCsvRepository reportCsvRepository;

	@Autowired
	JobCsvRepository jobCsvRepository;

	@Autowired
	OfferCsvRepository offerCsvRepository;

	@Autowired
	SubscriberCsvRepository subscriberCsvRepository;

	@Autowired
	PaymentCsvDtoRepository paymentCsvDtoRepository;

	@Autowired
	ProductionRecommendCastsRepository productionRecommendCastsRepository;

	@Autowired
	OfferManagementCsvRepository offerManagementCsvRepository;

	@Autowired
	MyNumberRepository myNumberRepository;

	@Autowired
	ModelItemsCountRepository modelItemsCountRepository;

	@Autowired
	JobAlertRepository jobAlertRepository;

	@Autowired
	RegularCsvForCastRepository regularCsvForCastRepository;

	@Autowired
	RegularCsvForClientRepository regularCsvForClientRepository;

	@Autowired
	RegularCsvForJobRepository regularCsvForJobRepository;

	@Autowired
	RegularCsvForOfferRepository regularCsvForOfferRepository;

	@Autowired
	RegularCsvForSubscriberRepository regularCsvForSubscriberRepository;

	@Autowired
	ProductionForCastListRepository productionForCastListRepository;

	@Autowired
	JobTemplatePagingRepository jobTemplatePagingRepository;

	@Autowired
	JobTemplateRepository jobTemplateRepository;

	@Autowired
	JobTemplateLightRepository jobTemplateLightRepository;

	@Autowired
	CastRegisterProductionRepository castRegisterProductionRepository;

	@Autowired
	CastRegisterAgentRepository castRegisterAgentRepository;

	@Autowired
	AffiliationDtoRepository affiliationDtoRepository;

	@Autowired
	ModelMessagesPagingRepository modelMessagesPagingRepository;

	@Autowired
	OfferRejectRepository offerRejectRepository;

	@Autowired
	OfferForCastRepository offerForCastRepository;

	@Autowired
	AllianceRepository allianceRepository;

	@Autowired
	AllianceLightRepository allianceLightRepository;

	@Autowired
	AlliancePagingRepository alliancePagingRepository;

	@Autowired
	AllianceCustomRepository allianceCustomRepository;

	@Autowired
	AllianceProfileLimitedRepository allianceProfileLimitedRepository;

	@Autowired
	AllianceGenreTagRepository allianceGenreTagRepository;

	@Autowired
	AllianceGenreTagListRepository allianceGenreTagListRepository;

	@Autowired
	RegularCsvForCastAddRejectUserRepository regularCsvForCastAddRejectUserRepository;

	@Autowired
	RegularCsvForClientAddRejectUserRepository regularCsvForClientAddRejectUserRepository;

	@Autowired
	SnsLightRepository snsLightRepository;

	@Autowired
	JobForBatchRepository jobForBatchRepository;

	@Autowired
	SubscriberForMultipleMessageRepository subscriberForMultipleMessageRepository;

	@Autowired
	OfferForMultipleMessageRepository offerForMultipleMessageRepository;

	@Autowired
	OfferItemLightRepository offerItemLightRepository;

	@Autowired
	MessageLightRepository messageLightRepository;

    @Autowired
    FileService fileService;

	@Autowired
	ModelJobHistoryRepository modelJobHistoryRepository;

	@Autowired
	ProductionLogoRepository productionLogoRepository;

	@Autowired
	ModelForMultipleMessageRepository modelForMultipleMessageRepository;

	@Autowired
	CastGenreRelationLightRepository castGenreRelationLightRepository;

	@Autowired
	JobForTodoRepository jobForTodoRepository;

	@Autowired
	MailInfoRepository mailInfoRepository;

	//HBLAB 20210311 Add repositories of new tables
    @Autowired
    AllianceJobTemplateRepository allianceJobTemplateRepository;

	@Autowired
	CCJobTemplateRepository ccJobTemplateRepository;

	//HBLAB 20210330 Add ModelSuperLiteRepository
	@Autowired
	ModelSuperLiteRepository modelSuperLiteRepository;

	@Autowired
	OfferTypeRepository offerTypeRepository;

	@Autowired
	OfferTypeRepositoryEX offerTypeRepositoryEX;

	@Autowired
	MessageClientDetailDtoRepository messageClientDetailDtoRepository;

	@Autowired
	CCOfferTypeRepository ccOfferTypeRepository;

	@Autowired
	AllianceOfferTypeRepository allianceOfferTypeRepository;

	@Autowired
	ModelRecommendReponsitory modelRecommendReponsitory;

	@Autowired
	JobForCastRecommendRepository jobForCastRecommendRepository;

	@Autowired
	ClientForCastRecommendRepository clientForCastRecommendRepository;

	@Autowired
	CastRecommendRepository castRecommendRepository;

	@Autowired
	CastRecommendsDtoRepository castRecommendsDtoRepository;


	@Autowired
	MessageFileDownloadRepository messageFileDownloadRepository;

	@Autowired
	MailRepository mailRepository;
	@Autowired
	AdminPaymentStatementMonthPagingRepository adminPaymentStatementMonthPagingRepository;

	@Autowired
	AdminOrganizerPaymentStatementMonthPagingRepository adminOrganizerPaymentStatementMonthPagingRepository;

	@Autowired
	CastPaymentStatementMonthRepository castPaymentStatementMonthRepository;

	@Autowired
	CastPaymentStatementRepository castPaymentStatementRepository;

	@Autowired
	CastPaymentStatementMonthDetailPageRepository castPaymentStatementMonthDetailPageRepository;

	@Autowired
	CastPaymentStatementDetailRepository castPaymentStatementDetailRepository;

	@Autowired
	JobTypeRepository jobTypeRepository;

	@Autowired
	MemoRepository memoRepository;

	@Autowired
	CandidateDetailRepository candidateDetailRepository;

	@Autowired
	SubscriberSimpleForUploadedSubscriberImage subscriberSimpleForUploadedSubscriberImage;

    @Autowired
    MailMessageService mailMessageService;

    @Autowired
    LineNotify lineNotify;

    @Autowired
    MailerService mailerService;

	@Autowired
	MessagePasswordEncoderConfig messagePasswordEncoderConfig;

	@Autowired
	OPRepository opRepository;

	@Autowired
	SubscriberForMessageRepository subscriberForMessageRepository;

	@Autowired
	OfferForMessageRepository offerForMessageRepository;

	@Autowired
	ExtendWebsiteRepository extendWebsiteRepository;

	@Autowired
	ClientForEditEmailRepository clientForEditEmailRepository;

	@Autowired
	ClientForEditCorporationRequestRepository clientForEditCorporationRequestRepository;

	@Autowired
	SubscriberForAdminMessageRepository subscriberForAdminMessageRepository;

	@Autowired
	SubscriberListForAdminMessageRepository subscriberListForAdminMessageRepository;

	@Autowired
	OfferListForAdminMessageRepository offerListForAdminMessageRepository;

	@Autowired
	OfferForAdminMessageRepository offerForAdminMessageRepository;

	@Autowired
	ModelLikeInAdminRepository modelLikeInAdminRepository;

	@Autowired
	SearchDataRepository searchDataRepository;

	@Autowired
	ClientRegisterAlertRepository clientRegisterAlertRepository;

	@Autowired
	OfferFieldRequireRepository offerFieldRequireRepository;

	@Autowired
	AutoMessageOfferRepository autoMessageOfferRepository;

	@Autowired
	CastByTagRepository castByTagRepository;

	@Autowired
	AllianceCustomCommonRepository allianceCustomCommonRepository;

	@Autowired
	IndustryTypeAndMaterialRepository industryTypeAndMaterialRepository;

	@Autowired
	ApplicantListCsvRepository applicantListCsvRepository;

	@Autowired
	JobCancelRepository jobCancelRepository;

	@Autowired
	CastDetailAdminDtoRepository castDetailAdminDtoRepository;

	@Autowired
	JobCancelService jobCancelService;

	@Autowired
	WikiCastInformationService wikiCastInformationService;

	@Autowired
	CciProperties cciProperties;

	/**
	 * Aws bucket name.
	 */
	@Value("${aws.s3.bucket-name}")
	private String awsBucketName;

	@Value("#{${oidc.oauth.agency-code}}")
	private HashMap<Integer, String> agencyCodeMap;

	private SecureRandom random = new SecureRandom();

	private static final Boolean AGENCY_DELETE_FLAG = false;

	private static final Byte PRODUCTION_TYPE_ID = 3;

	private static final Byte PRODUCTION_USER_STATUS = 1;

	public User getUser(Long id) {
		User entity = userRepository.findById(id).orElse(null);
		if (entity == null) throw new BCCEntityNotFoundException("Admin not found. id : " + id);
		return entity;
	}

	public JobForBatch getJobForBatch(long jobId) {
		JobForBatch entity = jobForBatchRepository.findById(jobId).orElse(null);
		if (entity == null) throw new BCCEntityNotFoundException("Job not found. job_id : " + jobId);
		return entity;
	}

	public Client getClient(Long id) {
		Client entity = clientRepository.findById(id).orElse(null);
		if (entity == null) throw new BCCEntityNotFoundException("Client not found. id : " + id);
		return entity;
	}

	public ClientLight getClientLightByUserId(Long id) {
		ClientLight entity = clientRepository.findClientLightByUserId(id);
		if (entity == null) throw new BCCEntityNotFoundException("Client not found. id : " + id);
		return entity;
	}

	public ClientForEmailEdit getClientForEmailEditByUserId(Long id) {
		ClientForEmailEdit entity = clientForEditEmailRepository.findClient(id);
		if (entity == null) throw new BCCEntityNotFoundException("Client not found. id : " + id);
		return entity;
	}

	public ClientForCorporationRequest getClientForCorporationRequestByUserId(Long id) {
		ClientForCorporationRequest entity = clientForEditCorporationRequestRepository.findClient(id);
		if (entity == null) throw new BCCEntityNotFoundException("Client not found. id : " + id);
		return entity;
	}

	public ClientSettlementLightForClientEdit findSettlementAccountTypeByUserId(long id) {
		return clientSettlementLightForClientEditRepository.findSettlementAccountTypeByUserId(id);
	}

	public ClientSimple getClientSimple(Long id) {
		ClientSimple entity = clientSimpleRepository.findClient(id);
		if (entity == null) throw new BCCEntityNotFoundException("Client not found. id : " + id);
		return entity;
	}

	public ClientHeaderInfo getClientHeaderInfo(Long id) {
		ClientHeaderInfo entity = clientHeaderInfoRepository.findClientHeaderInfo(id);
		if (entity == null) throw new BCCEntityNotFoundException("Client not found. id : " + id);
		return entity;
	}

	public ClientSimple getClientSimpleByAgencyCode(String agencyCode) {
		ClientSimple entity = clientSimpleRepository.findClientByAgencyCode(agencyCode);
		if (entity == null) throw new BCCEntityNotFoundException("Client not found. agency_code : " + agencyCode);
		return entity;
	}

	public ClientSimple getClientSimpleAgentByAgencyCode(String agencyCode) {
		ClientSimple entity = clientSimpleRepository.findAgentByAgencyCode(agencyCode);
		return entity;
	}

	public String getAgencyCodeById(long id) {
		return clientSimpleRepository.getAgencyCode(id);
	}

	public Model getModel(Long id) {
		Model entity = modelRepository.findById(id).orElse(null);
		if (entity == null) throw new BCCEntityNotFoundException("Model not found. id : " + id);
		return entity;
	}

	public BankAccount getBankAccount(Long id) {
		BankAccount entity = bankAccountRepository.findById(id).orElse(null);
		if (entity == null) throw new BCCEntityNotFoundException("BankAcocunt not found. id : " + id);
		return entity;
	}

	public PublicModelProfileDto getModelByProfileCode(String profileCode) {
		Optional<Model> entity = modelRepository.findActiveModel(profileCode);
		if(!entity.isPresent()) {
			return null;
		}
		if(entity.get().getIsOpenProfile()==2) {
			return null;
		}

		PublicModelProfileDto dto = new PublicModelProfileDto(entity.get());
		ProductionLogoDto logo = null;

		if (dto.getOrganizerId() != null && dto.getOrganizerId() > 0) {
			logo = productionLogoRepository.findProductionLogoByOrganizerId(dto.getOrganizerId());
			if (logo != null) {
				dto.setLogo(logo);
			}

			String affiliatedProductionName = userRepository.findNameById(dto.getOrganizerId());
			dto.setAffiliatedProduction(affiliatedProductionName);
		}

		return dto;
	}

	public PublicModelProfileDto getModelByProfileCodeAlliance(String profileCode, Long allianceId) {
		Optional<Model> entity = modelRepository.findActiveModel(profileCode);

		List<Long> allianceGenreTags = allianceGenreTagRepository.getGenreTagListByAllianceId(allianceId);

		if(!entity.isPresent()) {
			return null;
		}
		if(entity.get().getIsOpenProfile()==2) {
			return null;
		}

		List<Usergenretag> userTags = entity.get().getUser().getUsergenretags();
		if(userTags == null || userTags.size() == 0 || allianceGenreTags == null || allianceGenreTags.size() == 0){
			return null;
		} else {
			if(!userTags.stream().anyMatch(usertag -> allianceGenreTags.contains((int)(usertag.getTagId())))){
				return null;
			}
		}

		PublicModelProfileDto dto = new PublicModelProfileDto(entity.get());
		ProductionLogoDto logo = null;

		if (dto.getOrganizerId() != null && dto.getOrganizerId() > 0) {
			logo = productionLogoRepository.findProductionLogoByOrganizerId(dto.getOrganizerId());
			if (logo != null) {
				dto.setLogo(logo);
			}
		}

		return dto;
	}

	public PublicModelLimitProfileDto getLimitModelByProfileCode(String profileCode) {
		Optional<Model> entity = modelRepository.findActiveModel(profileCode);
		if(!entity.isPresent()) {
			return null;
		}
		if(entity.get().getIsOpenProfile()==2) {
			return null;
		}

		PublicModelLimitProfileDto dto = new PublicModelLimitProfileDto(entity.get());
		ProductionLogoDto logo = null;

		if (dto.getOrganizerId() != null && dto.getOrganizerId() > 0) {
			logo = productionLogoRepository.findProductionLogoByOrganizerId(dto.getOrganizerId());
			if (logo != null) {
				dto.setLogo(logo);
			}

			String affiliatedProductionName = userRepository.findNameById(dto.getOrganizerId());
			dto.setAffiliatedProduction(affiliatedProductionName);
		}

		return dto;
	}

	public Agency getAgency(Long id) {
		Agency entity = agencyRepository.findById(id).orElse(null);
		if (entity == null) throw new BCCEntityNotFoundException("Agency not found. id : " + id);
		return entity;
	}

	public Agency getAgencyById(Long id) {
		Agency entity = agencyRepository.findById(id).orElse(null);
		return entity;
	}

	public Optional<Agency> getActiveAgency(Long id) {
		Optional<Agency> entity = agencyRepository.findById(id);
		return entity;
	}

	public Optional<Agency> getAgencyByCode(final String code) {
		return agencyRepository.findByAgencyCode(code);
	}

	public Optional<Client> getOrganizerByCode(final String code) {
	    return clientRepository.findByAgencyCode(code);
	}

	public Optional<User> getClientByEmail(final String email) {
		return userRepository.mailCheck(email, (byte)1);
	}

	public Optional<User> getModelByEmail(final String email) {
		return userRepository.activeCastEmailCheck(email);
	}

	public Job getJob(final long id) {
		Job job = jobRepository.findById(id).orElse(null);
		if (job == null) throw new BCCEntityNotFoundException("job not found. id : " + id);
		return job;
	}

	public OfferItemLight getOfferItemLightByJobId(final long jobId){
		OfferItemLight offerItemLight = offerItemLightRepository.findOneByJobId(jobId);
		return offerItemLight;
	}

	public Subscriber getSubscriber(Long id) {
		Subscriber entity = subscriberRepository.findById(id).orElse(null);
		if (entity == null) throw new BCCEntityNotFoundException("Subscriber not found. id : " + id);
		return entity;
	}

	/**
	 * Get subscriber by id
	 * @param id subscriber id
	 * @return subscriber for admin message
	 */
	public SubscriberForAdminMessage getSubscriberForAdminMessage(Long id) {
		return subscriberForAdminMessageRepository.getSubscriberForAdminMessage(id);
	}


    public SubscriberSimpleForUploadedSubscriberImageDto selsectSubscriberForUploadedSubscriberImage(Long subscriberId) {
    	SubscriberSimpleForUploadedSubscriberImageDto dto = subscriberSimpleForUploadedSubscriberImage.find(subscriberId);
    	if (dto == null) throw new BCCEntityNotFoundException("Subscriber not found. id : " + subscriberId);
    	return dto;
    }

	public Report getReport(Long id) {
		Report entity = reportRepository.findById(id).orElse(null);
		if (entity == null) throw new BCCEntityNotFoundException("Report not found. id : " + id);
		return entity;
	}

	public Subscriber getSubscriber(final long jobId,final String profileCode) {
		Subscriber entity = subscriberRepository.findBySameSubscribersCheck(jobId,profileCode);
		if(entity != null){
			return entity;
		}else {
			return null;
		}
	}

   public SubscriberDto getSubscriberDto(final long jobId,final String profileCode) {
        Subscriber entity = subscriberRepository.findBySameSubscribersCheck(jobId,profileCode);
        if(entity != null){
            return new SubscriberDto(entity);
        }else {
            return null;
        }
    }

	public List<Agency> getAgency() {
		List<Agency> entity = agencyRepository.findAllAgencyName();
		return entity;
	}

	//エージェントコード、エージェント名のみの全て
	public List<Agency> getAgencyForCast() {
		List<Agency> entity = agencyRepository.findAllAgencyCode();
		return entity;
	}

	// エージェントのコード・名前を登録日時の降順で取得
	public List<Agency> getAgencyCodeAndName() {
		List<Agency> entity = agencyRepository.findAllAgencyCodeAndName();
		return entity;
	}

    public String getAgencyTypeByModelId(long id) {
        Model model = modelRepository.findById(id).orElse(null);
         if(model.getAgency() != null){
            return "agent";
        }else if(model.getUserByOrganizerId() != null){
            return "production";
        }else{
            return "none";
        }
    }

	public List<Subscriber> getSubscribersByJob(long jobId) {
		return subscriberRepository.findByJobId(jobId);
	}

	/**
	 * Get subscribers by job id and status
	 * @param jobId job id
	 * @param status subscriber status
	 * @return list subscriber detail
	 */
	public List<SubscriberForAdminMessageBatch> getSubscribersByJobAndStatus(long jobId, byte status) {
		return subscriberListForAdminMessageRepository.getListSubscriberForAdminMessage(jobId, status);
	}

	/**
	 * Get offers by job id and offer status
	 * @param jobId job id
	 * @param status offer status
	 * @return list offer detail
	 */
	public List<OfferForAdminMessageBatch> getOffersByJobIdAndStatus(long jobId, byte status) {
		return offerListForAdminMessageRepository.getListOfferForAdminMessage(jobId, status);
	}

//	public List<String> getModelEmails(final long id) {
//		return subscriberRepository.findEmailByJobId(id);
//	}

	public List<CastGenre> getCastGenreList() {
		return castGenreRepository.findAllCastGenre();
	}

	public List<CastGenreDto> getCastGenreDtoList() {
		List<CastGenre> list = getCastGenreList();
		List<CastGenreDto> resultList = new ArrayList();
		for (CastGenre castGenre : list) {
			resultList.add(new CastGenreDto(castGenre));
		}
		return resultList;
	}

	/* アライアンス情報取得 */
	public Alliance getAlliance(String subdomain) {
		Optional<Alliance> alliance = allianceRepository.findBySubdomain(subdomain);
		if(alliance.isPresent()){
			return alliance.get();
		}else{
			return null;
		}
	}

	/* アライアンスカスタム情報取得 */
	public AllianceCustom getAllianceCustom(String subdomain) {
		AllianceCustom allianceCustom = allianceCustomRepository.findAllianceCustomBySubdomain(subdomain);
		if(allianceCustom != null){
			return allianceCustom;
		}else{
			return null;
		}
	}

	/* アライアンスカスタム情報取得 */
	public AllianceCustomDto getAllianceCustomDto(String subdomain) {
		AllianceCustom allianceCustom = allianceCustomRepository.findAllianceCustomBySubdomain(subdomain);

		if(allianceCustom != null){
			AllianceCustomDto allianceCustomDto = new AllianceCustomDto(allianceCustom);
			return allianceCustomDto;
		}else{
			return null;
		}
	}

	/*
     * 事務局:案件管理
     */
	public Page<JobClientLightDto> getJobsPage(final int pageNumber, final int pageSize, final Byte requestNum
			, final String clientName, final String kanaClientName,final String agentCode, final String jobName, final String jobId, final String sortColumn
			, String order) {
		Pageable pageRequest = new PageRequest(pageNumber, pageSize);
		order = order != null ? order : "desc";
		Direction direction = PageUtil.toDirection(order);
		String tmpJobid = null;
		String tmpClientTypeId = null;
		if (jobId != null){
			tmpJobid = getJobId(jobId);
			tmpClientTypeId = getClientTypeId(jobId);
		}
		final String compareJobId = tmpJobid;

		Page<JobClientLightDto> page = jobSearchPagingRepository.getAdminJobsLightPage(sortColumn, order, requestNum, pageRequest, clientName, kanaClientName, agentCode, jobName, tmpJobid, tmpClientTypeId);
		return getPaidJobIdByJobClient(page, pageNumber, pageSize);

	}

    /**
     * 選考結果発表日前日の案件の取得
     */
	public List<Job> getJobsRemaindMail(){
		return jobRepository.findByrecruitmentEndDatetime();
	}

	/**
     * 未判定もしくは検討中の応募者がいる選考結果発表日から2週間以上経過した案件の取得
     */
	public List<Job> getJobsChageStatus(){
		return jobRepository.findByselectionAnnouncement();
	}

    /*
     * クライアント:案件管理
     */
	public Page<ClientJobListDto> getJobsPage(final long userId, final int pageNumber, final int pageSize, final Byte requestNum, final String sortColumn, String order, final String searchValue, final Byte searchType, final Byte jobType) {

		PageRequest pageRequest = new PageRequest(pageNumber, pageSize);
		order = order != null ? order : "desc";

		return jobSearchPagingRepository.getClientJobsPage(sortColumn,order, requestNum, pageRequest, userId, jobType, searchValue, searchType);
	}

	/*
     * EPクライアント:案件管理
     */
	public Page<EnterpriseClientJobListDto> getEnterpriseJobsPage(final long userId, final int pageNumber, final int pageSize, final Byte requestNum, final String sortColumn, String order, final String searchValue, final Byte searchType, final Byte jobType) {

		PageRequest pageRequest = new PageRequest(pageNumber, pageSize);
		order = order != null ? order : "desc";

		return jobSearchPagingRepository.getEnterpriseClientJobsPage(sortColumn,order, requestNum, pageRequest, userId, jobType, searchValue, searchType);
	}


    /*
     * クライアント:各種オファー件数取得
     */
    public ClientJobCountDto getJobCounts(final long clientId) {
        Integer countAll = jobRepository.countAll(clientId);
        Integer countExamination = jobRepository.countExamination(clientId);
        Integer countWanted = jobRepository.countWanted(clientId);
        Integer countPostExit = jobRepository.countPostExit(clientId);
        Integer countEnd = jobRepository.countEnd(clientId);

        ClientJobCountDto countDto = new ClientJobCountDto(
            countAll == null ? 0 : countAll.intValue(),
            countExamination == null ? 0 : countExamination.intValue(),
            countWanted == null ? 0 : countWanted.intValue(),
            countPostExit == null ? 0 : countPostExit.intValue(),
            countEnd == null ? 0 : countEnd.intValue()
        );
        return countDto;
    }

	/*
	 * クライアント:過去オファー案件
	 */
	public Page<ClientJobListDto> getJobsPastOfferPage(final int pageNumber, final int pageSize, final long clientId, final Byte searchColumn, final String searchValue) {

		PageRequest pageRequest = new PageRequest(pageNumber, pageSize);
		return jobSearchPagingRepository.getClientJobsPastOfferPage(pageRequest, clientId, searchColumn, searchValue == null? "" : searchValue); //HBLAB 20210422 Change value to empty string if search value is null
	}

	/*
	 * クライアント: 過去オファーコピー
	 */
	public JobDto copyJobsPast(long jobId, byte kind, String modelIds, final Long accountId) {

		JobSimple entity = jobSimpleRepository.findById(jobId).orElse(null);
		CopyJobForm form = new CopyJobForm(entity);
		form.setClientId(accountId);
		form.setJobType(kind);
		JobDto job = form.saveEntity(jobSimpleRepository, accountId);

		OfferItem offerItem = new OfferItem(
			job.getId(),
			getJob(job.getId()),
			form.getCopyrightedMatterialLimit(),
			form.getImageUsageNoLimit(),
			null,
			null,
			form.getSnsUsage(),
			form.getSnsUrl(),
			form.getSnsPostCount(),
			form.getSnsPostCondition(),
			form.getSnsPostConditionDetail(),
			form.getAcceptsSuggestions(),
			form.getContentionScope(),
			form.getCompetitiveExclusionLimit(),
			null,
			null,
			null,
			form.getInformationPlace(),
			form.getCopyrightedMatterialPlaceDetail(),
			null
		);
		offerItemRepository.save(offerItem);

		//指定オファー
		// 条件：案件種別=指定 and モデル指定 の場合
		if (modelIds != null && kind == (byte)1) {
			String[] casts = modelIds.split(",");
			List<Long> castIdList = Arrays.asList(casts).stream().map(s -> Long.parseLong(s.trim())).collect(Collectors.toList());

			// オファー毎にofferテーブルに追加
			for(long id : castIdList){
				OfferCreate offerCreate = new OfferCreate(
						form.getJobName(),
						accountId,
						id,
						(byte) 0,
						null,
						null,
						form.getUrl(),
						form.getWorkPlace(),
						null,
						null,
						null,
						null,
						null,
						null,
						null,
						null,
						form.getAcceptsSuggestions(),
						form.getRecruitmentNotes(),
						form.getNotes(),
						new Date(),
						job.getId(),
						(byte)0,
						null,
						null,
						null,
						null,
						null,
						null,
						null
				);
				offerCreate = offerCreateRepository.save(offerCreate);
			}
		}
		return job;
	}

	/*
	 * クライアント: オファーテンプレートコピー
	 */
	public JobDto copyJobTemplate(long jobId, byte kind, String modelIds, final UserForLogin user) {

		JobTemplate entity = jobTemplateRepository.findById(jobId).orElse(null);
		CopyJobTemplateForm form = new CopyJobTemplateForm(entity, kind);
		form.setClientId(user.getId());
		form.setClientName(user.getName());
		form.setJobType(kind);
		JobDto job = form.saveEntity(jobSimpleRepository, user.getId());

		try{
			// JobTemplateからJobへのメイン画像リソースのコピー
			if(entity.getMainImg() != null && entity.getMainImg() != ""){
				String copySourcePath = "uploaded/job_template/" + entity.getId() + "/" + entity.getMainImg();
				String copyTargetPath = "uploaded/job/" + job.getId() + "/" + entity.getMainImg();
				fileService.copyFileSameBucket(copySourcePath, copyTargetPath);
			}
		}catch(Exception e){
			throw new BCCEntityNotFoundException("Error DatabaseService.copyJobTemplate : " + e);
		}

		OfferItem offerItem = new OfferItem(
			job.getId(),
			getJob(job.getId()),
			form.getCopyrightedMatterialLimit(),
			form.getImageUsageNoLimit(),
			form.getImageUsageStart(),
			form.getImageUsageEnd(),
			form.getSnsUsage(),
			form.getSnsUrl(),
			form.getSnsPostCount(),
			form.getSnsPostCondition(),
			form.getSnsPostConditionDetail(),
			form.getAcceptsSuggestions(),
			form.getContentionScope(),
			form.getCompetitiveExclusionLimit(),
			form.getContentionStart(),
			form.getContentionEnd(),
			form.getInformationRelease(),
			form.getInformationPlace(),
			form.getCopyrightedMatterialPlaceDetail(),
			null
		);
		offerItemRepository.save(offerItem);

		//指定オファー
		// 条件：案件種別=指定 and モデル指定 の場合
		if (modelIds != null && kind == (byte)1) {
			String[] casts = modelIds.split(",");
			List<Long> castIdList = Arrays.asList(casts).stream().map(s -> Long.parseLong(s.trim())).collect(Collectors.toList());

			// オファー毎にofferテーブルに追加
			for(long id : castIdList){
				OfferCreate offerCreate = new OfferCreate(
						form.getJobName(),
						user.getId(),
						id,
						(byte) 0,
						null,
						null,
						form.getUrl(),
						form.getWorkPlace(),
						null,
						null,
						null,
						null,
						null,
						null,
						null,
						null,
						form.getAcceptsSuggestions(),
						form.getRecruitmentNotes(),
						form.getNotes(),
						new Date(),
						job.getId(),
						(byte)0,
						null,
						null,
						null,
						null,
						null,
						null,
						null
				);
				offerCreate = offerCreateRepository.save(offerCreate);
			}
		}
		return job;
	}

    /*
     * エージェントクライアント:案件管理
     */
    public Page<ClientJobDto> getAgentClientJobsPage(final long organizerId,final Agency agency, final int pageNumber, final int pageSize, final Byte requestNum, final String sortColumn, String order, final String searchValue, final String searchColumn, final Byte jobType,boolean pageFlag,boolean castFlag) {
        List<Long> jobIds = null;
        if(pageFlag && castFlag){
            if(agency != null){
                jobIds = jobRepository.findJobIdByCastNameAndAgencyCode(agency.getAgencyCode(),searchValue);
            }else{
                jobIds = jobRepository.findJobIdByCastNameAndOrganizerId(organizerId,searchValue);
            }
        }else if(pageFlag){
            if(agency != null){
                jobIds = jobRepository.findJobIdByCastAgencyCode(agency.getAgencyCode());
            }else{
                jobIds = jobRepository.findJobIdByCastOrganizerId(organizerId);
            }
        }
        return jobPagingRepository.getClientJobPageByAgency(agency, pageNumber, pageSize, requestNum, sortColumn, order, searchValue, searchColumn, jobType,jobIds);
    }



	/**
	 * 事務局: 応募者一覧
	 *
	 * 軽量化バージョンは getSubscribersByAdmin を参照
	 */
	public Page<SubscriberDto> getSubscribersPageByAdmin(
			int pageNumber,
			int pageSize,
			Integer subscriberStatus,
			Byte messageFlg,
			String jobName,
			String castName,
			String sortColumn,
			String order) {
		return subscriberPagingRepository.getSubscriberPageWithModel(subscriberStatus, messageFlg, jobName, castName
				, sortColumn, order, pageNumber, pageSize);
	}

	/**
	 * 事務局: 【応募者一覧】
     * 軽量化バージョン。以前のメソッドは getSubscribersPageByAdmin を参照
	 *
	 * @param pageNumber
	 * @param pageSize
	 * @param subscriberStatus
	 * @param messageFlg
	 * @param jobName
	 * @param castName
	 * @param sortColumn
	 * @param order
	 * @return
	 */
	public Page<SubscriberForListDto> getSubscribersByAdmin(
			int pageNumber,
			int pageSize,
			Integer subscriberStatus,
			Byte messageFlg,
			String jobName,
			String castName,
			String sortColumn,
			String order
	) {
	    return subscriberForListRepository.findSubscribers(subscriberStatus, messageFlg, jobName, castName, sortColumn, order, pageNumber, pageSize);
	}

	/**
	 * 事務局: クライアントページ取得
	 *
	 * @param pageNumber      ページ番号 (0開始)
	 * @param pageSize        ページあたりのアイテム数
	 * @param clientId        検索対象カラム-クライアントID
	 * @param mailAddress     検索対象カラム-メールアドレス
	 * @param companyName     検索対象カラム-社名
	 * @param kanaCompanyName 検索対象カラム‐社名（カナ）
	 * @param companyAddress  検索対象カラム‐アドレス
	 * @param agentCode　　　　　   検索対象カラム‐所属
	 * @param searchValue     検索キーワード
	 * @param sortColumn      ソート列
	 * @param order           ソート順
	 * @return クライアントリスト
	 */
	public Page<ClientDto> getClientsPage(int pageNumber, int pageSize, boolean clientId, boolean mailAddress, boolean companyName, boolean kanaCompanyName,
			boolean companyAddress, boolean agentCode, String searchValue, String sortColumn, String order) {
		PageRequest pageRequest = new PageRequest(pageNumber, pageSize);
		Page<ClientDto> result=clientPagingRepository.findClient(clientId, mailAddress, companyName, kanaCompanyName,
				companyAddress, agentCode, searchValue, sortColumn, order, pageRequest).map(ClientDto::new);

		return result;
	}


	//XXXXXXXXXXXXXX   代理店　start

	/**
	 * 事務局: 代理店ページ取得
	 *
	 * @param pageNumber   ページ番号 (0開始)
	 * @param pageSize     ページあたりのアイテム数
	 * @param searchColumn 検索対象カラム
	 * @param searchValue  検索キーワード
	 * @param sortColumn   ソート列
	 * @param order        ソート順
	 * @return 代理店リスト
	 */
	public Page<AgencyDto> getAgencyPage(int pageNumber, int pageSize, String searchColumn, String searchValue, String sortColumn, String order) {
		return agencyPagingRepository.getAgencyPage(sortColumn, pageNumber, pageSize, searchColumn, searchValue, order);
	}
	//XXXXXXXXXXXXXX   代理店　end

	public Page<AgencyLightDto> getPageWithAgencyLight(int pageNumber, int pageSize, String searchColumn, String searchValue, String sortColumn, String order) {
		return agencyLightPagingRepository.getAgencyLightPage(sortColumn, pageNumber, pageSize, searchColumn, searchValue, order);
	}

	/**
	 * 事務局: 案件に参加しているキャスト一覧の取得(個人情報あり)
	 */
	public Page<SubscriberDto> getSubscribersModalByJob(
			final long jobId,
			int pageNumber,
			int pageSize,
			String sortColumn,
			Integer subscriberStatus,
			String subscriberName,
			String order,
			String agencyCode) {
		Page<SubscriberDto> subscribers=null;
		Job job = jobRepository.getOne(jobId);
		if(job.getJobType() == 0){	//応募案件
			subscribers = subscriberPagingRepository.getCastByJob(jobId, sortColumn, pageNumber, pageSize, order, agencyCode,subscriberName);
		}else{		//指名案件
			subscribers = offerPagingRepository.getCastByJob(jobId, sortColumn, pageNumber, pageSize, order, agencyCode, subscriberName);
		}

		return subscribers;
	}

	/**
	 * 事務局: 案件に参加しているキャスト一覧の取得(一括メッセージ用)
	 */
	public List<SubscriberForMultipleMessageDto> getModelListForMultipleMessage(long jobId, byte jobType){

		List<SubscriberForMultipleMessageDto> result = new ArrayList<>();

		if(jobType  == (byte)0){
			List<SubscriberForMultipleMessage> list = subscriberForMultipleMessageRepository.findSubscriberByJobId(jobId);
			for(SubscriberForMultipleMessage subscriber : list){
				SubscriberForMultipleMessageDto dto = new SubscriberForMultipleMessageDto(subscriber);
				if(dto != null) result.add(dto);
			}
		}else{
			List<OfferForMultipleMessage> list = offerForMultipleMessageRepository.findOfferByJobId(jobId);
			for(OfferForMultipleMessage offer : list){
				SubscriberForMultipleMessageDto dto = new SubscriberForMultipleMessageDto(offer);
				if(dto != null) result.add(dto);
			}
		}

		return result;
	}

	/**
     * 事務局: 案件に参加しているキャスト一覧の取得(個人情報あり)
     * ただし、決済単位
     */
	public Page<SubscriberDto> getSubscribersModalBySettlement(
			final long settlementId,
			final long jobId,
			int pageNumber,
			int pageSize,
			String sortColumn,
			Integer subscriberStatus,
			String subscriberName,
			String order
	) {
		Page<SubscriberDto> subscribers=null;
		Job job = jobRepository.getOne(jobId);
		SettlementOrder settlementOrder = settlementOrderRepository.findById(settlementId).orElse(null);
		if(!settlementOrder.getAddSettlementFlag()){
			if(job.getJobType() == 0){  //応募案件
				subscribers = subscriberPagingRepository.getCastsBySettlement(settlementId, (byte)1, pageNumber, pageSize, subscriberName);
			}else{      //指名案件
				subscribers = offerPagingRepository.getCastsBySettlement(settlementId, (byte)1, pageNumber, pageSize, subscriberName);
			}
		}else{
			IncreaseRemuneration remuneration = increaseRemunerationRepository.findByOrderId(settlementId);
			if(job.getJobType() == 0){
				List<SubscriberDto> dtoList = new ArrayList<>();
				dtoList.add(new SubscriberDto(remuneration.getSubscriber()));
				subscribers = new PageImpl<SubscriberDto>(dtoList, new PageRequest(pageNumber, pageSize), dtoList.size());
			}else{
				List<SubscriberDto> dtoList = new ArrayList<>();
				dtoList.add(new SubscriberDto(remuneration.getOffer()));
				subscribers = new PageImpl<SubscriberDto>(dtoList, new PageRequest(pageNumber, pageSize), dtoList.size());
			}
		}
		return subscribers;
	}

    /**
     * クライアント: 案件に参加しているキャスト一覧の取得(個人情報なし)
     * ただし、決済単位
     */
    public Page<SubscriberLimitDto> getSubscribersModalBySettlementForClient(
            final long settlementId,
            final long jobId,
            int pageNumber,
            int pageSize,
            String sortColumn,
            Integer subscriberStatus,
            String subscriberName,
            String order
            ) {
        Page<SubscriberLimitDto> subscribers=null;
        Job job = jobRepository.getOne(jobId);
        SettlementOrder settlementOrder = settlementOrderRepository.findById(settlementId).orElse(null);
        if(!settlementOrder.getAddSettlementFlag()){
            if(job.getJobType() == 0){  //応募案件
                subscribers = subscriberPagingRepository.getCastsBySettlementForClient(settlementId, (byte)1, pageNumber, pageSize, subscriberName);
            }else{      //指名案件
                subscribers = offerPagingRepository.getCastsBySettlementForClient(settlementId, (byte)1, pageNumber, pageSize, subscriberName);
            }
        }else{
            IncreaseRemuneration remuneration = increaseRemunerationRepository.findByOrderId(settlementId);
            if(job.getJobType() == 0){
                List<SubscriberLimitDto> dtoList = new ArrayList<>();
                dtoList.add(new SubscriberLimitDto(remuneration.getSubscriber()));
                subscribers = new PageImpl<SubscriberLimitDto>(dtoList, new PageRequest(pageNumber, pageSize), dtoList.size());
            }else{
                List<SubscriberLimitDto> dtoList = new ArrayList<>();
                dtoList.add(new SubscriberLimitDto(remuneration.getOffer()));
                subscribers = new PageImpl<SubscriberLimitDto>(dtoList, new PageRequest(pageNumber, pageSize), dtoList.size());
            }
        }
        return subscribers;
    }

	/**
	 * クライアント: 案件に参加しているキャスト一覧の取得
	 */
	public Page<SubscriberLimitDto> getSubscribersModalLimitByJob(
			final long jobId,
			int pageNumber,
			int pageSize,
			String sortColumn,
			Integer subscriberStatus,
			String subscriberName,
			String order,
			String agencyCode) {
		Page<SubscriberLimitDto> subscribers=null;
		Job job = jobRepository.getOne(jobId);
		if (job.getJobType() == 0) {
			// 募集案件
			subscribers = subscriberPagingRepository.getCastLimitByJob(jobId, sortColumn, pageNumber, pageSize, order, agencyCode, subscriberName);
		} else if (job.getJobType() == 1) {
			// 指名案件
			subscribers = offerPagingRepository.getCastLimitByJob(jobId, sortColumn, pageNumber, pageSize, order, agencyCode, subscriberName);
		}

		return subscribers;
	}

	public Page<SubscriberLimitDto> getSubscribersModalNotLimitByJob(
			final long jobId,
			String sortColumn,
			Integer subscriberStatus,
			String subscriberName,
			String order,
			String agencyCode) {
		Job job = jobRepository.getOne(jobId);
		return getSubscribersOfJob(jobId, "candidateFlag", "instagramFollowerCount", null);
	}

    /**
     * クライアント: 案件に参加しているキャスト一覧の取得
     */
    public List<JobSubscriberLimitDto> getSubscribersListByJob(final long jobId) {
        List<JobSubscriberLimitDto> subscribers = new ArrayList<JobSubscriberLimitDto>();
        JobSimple job = jobSimpleRepository.findById(jobId).orElse(null);
		Map<Long, CancelType> mapCancel = null;
		List<Long> modelIds;

        if (job.getJobType() == (byte)0) {
            // 募集案件
            List<Subscriber> list = subscriberRepository.findByJobId(jobId);

			modelIds = list.stream().map(Subscriber::getModelId).collect(Collectors.toList());
			if (!CollectionUtils.isEmpty(modelIds)) {
				mapCancel = getCancelType(job.getId(), modelIds);
			}

            for (Subscriber subscriber : list) {
				Long organizerId = subscriber.getModel().getOrganizerId();
				subscriber.setCandidateDetail(candidateDetailRepository.getCandidateDetailBySubscriberId(subscriber.getId()));
				JobSubscriberLimitDto dto = new JobSubscriberLimitDto(subscriber);
				if (organizerId != null && organizerId > 0) {
					ProductionLogoDto logo = findProductionLogoByOrganizerId(organizerId);
					if (logo != null) {
						dto.setLogo(logo);
					}
				}

				// Set status job cancel
				if (mapCancel.containsKey(dto.getUserId())) {
					dto.setCancelType(mapCancel.get(dto.getUserId()));
				}

                subscribers.add(dto);
            }
        } else if (job.getJobType() == (byte)1) {
            // 指名案件
			List<Offer> list = offerRepository.findByJobId(jobId);
			List<OfferReject> offerRejectList = offerRejectRepository.findOfferRejectListByJobId(jobId);

			modelIds = list.stream().map(x -> x.getUserByReceiverId().getId()).collect(Collectors.toList());
			if (!CollectionUtils.isEmpty(modelIds)) {
				mapCancel = getCancelType(job.getId(), modelIds);
			}

            for (Offer offer : list) {
				Long organizerId = offer.getTalent().getOrganizerId();
				OfferRejectForDisplayDto offerRejectForDisplayDto = null;
				offer.setCandidateDetail(candidateDetailRepository.getCandidateDetailByOfferId(offer.getId()));
				for(OfferReject offerReject : offerRejectList){
					if(offer.getId() == offerReject.getOfferId()){
						offerRejectForDisplayDto = new OfferRejectForDisplayDto(offerReject);
					}
				}

				JobSubscriberLimitDto dto = new JobSubscriberLimitDto(offer, offerRejectForDisplayDto);
				if (organizerId != null && organizerId > 0) {
					ProductionLogoDto logo = findProductionLogoByOrganizerId(organizerId);
					if (logo != null) {
						dto.setLogo(logo);
					}
				}

				// Set status job cancel
				if (mapCancel.containsKey(dto.getUserId())) {
					dto.setCancelType(mapCancel.get(dto.getUserId()));
				}

                subscribers.add(dto);
            }
        }
        return subscribers;
	}

	/**
	 * EPクライアント: 案件に参加しているキャスト一覧の取得
	 */
	public List<EnterpriseJobSubscriberLimitDto> getEnterpriseSubscribersListByJob(final long jobId) {
		List<EnterpriseJobSubscriberLimitDto> subscribers = new ArrayList<EnterpriseJobSubscriberLimitDto>();
		JobSimple job = jobSimpleRepository.findById(jobId).orElse(null);
		Map<Long, CancelType> mapCancel = null;
		List<Long> modelIds;

		if (job.getJobType() == (byte) 0) {
			// 募集案件
			List<Subscriber> list = subscriberRepository.findByJobId(jobId);

			modelIds = list.stream().map(Subscriber::getModelId).collect(Collectors.toList());
			if (!CollectionUtils.isEmpty(modelIds)) {
				mapCancel = getCancelType(job.getId(), modelIds);
			}

			for (Subscriber subscriber : list) {
				EnterpriseJobSubscriberLimitDto dto = new EnterpriseJobSubscriberLimitDto(subscriber);

				// Set status job cancel
				if (mapCancel.containsKey(dto.getUserId())) {
					dto.setCancelType(mapCancel.get(dto.getUserId()));
				}

				subscribers.add(dto);
			}
		} else if (job.getJobType() == (byte) 1) {
			// 指名案件
			List<Offer> list = offerRepository.findByJobId(jobId);
			List<OfferReject> offerRejectList = offerRejectRepository.findOfferRejectListByJobId(jobId);

			modelIds = list.stream().map(x -> x.getUserByReceiverId().getId()).collect(Collectors.toList());
			if (!CollectionUtils.isEmpty(modelIds)) {
				mapCancel = getCancelType(job.getId(), modelIds);
			}

			for (Offer offer : list) {
				OfferRejectForDisplayDto offerRejectForDisplayDto = null;
				for(OfferReject offerReject : offerRejectList){
					if(offer.getId() == offerReject.getOfferId()){
						offerRejectForDisplayDto = new OfferRejectForDisplayDto(offerReject);
					}
				}
				EnterpriseJobSubscriberLimitDto dto = new EnterpriseJobSubscriberLimitDto(offer, offerRejectForDisplayDto);

				// Set status job cancel
				if (mapCancel.containsKey(dto.getUserId())) {
					dto.setCancelType(mapCancel.get(dto.getUserId()));
				}

				subscribers.add(dto);
			}
		}
		return subscribers;
	}

	/**
	 * 案件に紐づく応募者の一覧を取得
	 *
	 * @param jobId
	 * @param pageNumber
	 * @param pageSize
	 * @param search
	 * @param sortBy
	 * @param order
	 * @return
	 */
	public Page<SubscriberLimitDto> getSubscribersOfJob(
			final long jobId,
			String search,
			String sortBy,
			String order
			) {

		Page<SubscriberLimitDto> subscribers=null;
		JobType job = jobTypeRepository.findById(jobId).orElse(null);
		if (job.getJobType() == 0) {
			// 応募
			subscribers = subscriberPagingRepository.getSubscribersOfJob(jobId, search, sortBy, order);
		} else if (job.getJobType() == 1){
			// 指名
			subscribers = offerPagingRepository.getSubscribersOfJob(jobId, search, sortBy, order);
		}

		return subscribers;
	}

	/**
	 * 案件の候補者フラグのトグル
	 *
	 * @param jobId
	 * @param profileCode
	 * @param candidateFlag
	 * @return
	 */
	public byte updateCandidate(final long jobId, final String profileCode, byte candidateFlag) {

		Job job = jobRepository.getOne(jobId);

		byte updatedFlag = 0;
		if (job.getJobType() == 0) {
			// 応募
			Subscriber subscriber = subscriberRepository.findSubscriberByJobIdAndProfileCode(jobId, profileCode);
			subscriber.setCandidateFlag(candidateFlag);
			subscriber = subscriberRepository.save(subscriber);
			updatedFlag = subscriber.getCandidateFlag();
		} else {
			// 指名
			Model model = modelRepository.findOneByProfileCode(profileCode);
			Offer offer = offerRepository.findOfferByJobIdAndUserId(jobId, model.getUserId());
			offer.setCandidateFlag(candidateFlag);
			offer = offerRepository.save(offer);
			updatedFlag = offer.getCandidateFlag();
		}

		return updatedFlag;
	}

	public Map<String, Integer> getSubscriberCountWithStatusByJob(final long jobId) {

		// condition to fetch
		List<Byte> subscriberStatus;
		List<Byte> settlementStatus;

		// define count value
		int undetermined = 0;
		int finished = 0;
		int underFinished = 0;
		int underReview = 0;
		int failure = 0;
		int all = 0;

		Job job = jobRepository.getOne(jobId);
		if (job.getJobType() == 0) {

			// 募集案件のカウント
			subscriberStatus = new ArrayList<Byte>();

			// 未判定
			subscriberStatus.add((byte)0);
			undetermined = subscriberRepository.countByJobIdAndSubscriberStatusIn(jobId, subscriberStatus);

			// 成立決済完了
			subscriberStatus = new ArrayList<Byte>();
			subscriberStatus.add((byte)2);
			settlementStatus = new ArrayList<Byte>();
			settlementStatus.add((byte)1);
			settlementStatus.add((byte)2);
			finished = subscriberRepository.countByJobIdAndSubscriberStatusInAndSettlementStatusIn(jobId, subscriberStatus, settlementStatus);

			// 成立決済待ち
			subscriberStatus = new ArrayList<Byte>();
			subscriberStatus.add((byte)2);
			settlementStatus = new ArrayList<Byte>();
			settlementStatus.add((byte)0);
			underFinished = subscriberRepository.countByJobIdAndSubscriberStatusInAndSettlementStatusIn(jobId, subscriberStatus, settlementStatus);

			// 検討中
			subscriberStatus = new ArrayList<Byte>();
			subscriberStatus.add((byte)3);
			underReview = subscriberRepository.countByJobIdAndSubscriberStatusIn(jobId, subscriberStatus);

			// 不成立
			subscriberStatus = new ArrayList<Byte>();
			subscriberStatus.add((byte)4);
			failure = subscriberRepository.countByJobIdAndSubscriberStatusIn(jobId, subscriberStatus);

			all = subscriberRepository.countByJobId(jobId);

		} else if (job.getJobType() == 1) {

			// 指名案件のカウント
			subscriberStatus = new ArrayList<Byte>();

			// 未判定
			subscriberStatus.add((byte)6);
			undetermined = offerRepository.countByJobIdAndStatusIn(jobId, subscriberStatus);

			// 成立決済完了
			subscriberStatus = new ArrayList<Byte>();
			subscriberStatus.add((byte)10);
			finished = offerRepository.countByJobIdAndStatusIn(jobId, subscriberStatus);

			// 成立決済待ち
			subscriberStatus = new ArrayList<Byte>();
			subscriberStatus.add((byte)8);
			underFinished = offerRepository.countByJobIdAndStatusIn(jobId, subscriberStatus);

			// 検討中
			subscriberStatus = new ArrayList<Byte>();
			subscriberStatus.add((byte)7);
			underReview = offerRepository.countByJobIdAndStatusIn(jobId, subscriberStatus);

			// 不成立
			subscriberStatus = new ArrayList<Byte>();
			subscriberStatus.add((byte)2);
			subscriberStatus.add((byte)3);
			subscriberStatus.add((byte)4);
			failure = offerRepository.countByJobIdAndStatusIn(jobId, subscriberStatus);

			all = offerRepository.countByJobId(jobId);
		}

		// 格納
		Map<String, Integer> statuses = new HashMap<String, Integer>();
		statuses.put("undetermined", undetermined);
		statuses.put("finished", finished);
		statuses.put("underFinished", underFinished);
		statuses.put("underReview", underReview);
		statuses.put("failure", failure);
		statuses.put("all", all);

		return statuses;
	}

	/**
	 * クライアント: タグ名、身長、年齢からモデル、タレント、インフルエンサーを検索
	 */
    public Page<SearchBijinModelDto> getUsersPage(
            ModelSearchParamDto modelSearchParam

    ) {
		PageRequest pageRequest = new PageRequest(modelSearchParam.getPageNumber(), modelSearchParam.getPageSize());

		switch(modelSearchParam.getSortColumn()) {
			case "name": //あいうえお
				modelSearchParam.setSortColumn("u.name");
				break;
			case "newest": //登録日
				modelSearchParam.setSortColumn("u.created");
				break;
			case "rating": //評価
				modelSearchParam.setSortColumn("m.average_evaluation");
				break;
			case "appointments": //cc起用回数
				modelSearchParam.setSortColumn("m.appointments");
				break;
			case "twitter": //twitterフォロワー数
				modelSearchParam.setSortColumn("COALESCE(m.twitter_follower_count,0)");
				break;
            case "instagram": //instagramフォロワー数
				modelSearchParam.setSortColumn("COALESCE(m.instagram_follower_count,0)");
                break;
            case "youtube": //youtubeチャンネル登録数
				modelSearchParam.setSortColumn("COALESCE(sns.youtube_channel_registered_count,0)");
				break;
            case "tiktok": //tiktokフォロワー数
				modelSearchParam.setSortColumn("COALESCE(sns.tiktok_follower_count,0)");
				break;
			case "response": //平均応答時間
				modelSearchParam.setSortColumn("m.average_response_time");
				break;
			case "lastlogin": //最終ログイン
				modelSearchParam.setSortColumn("u.last_login");
                break;
			case "priority": //表示優先度
				modelSearchParam.setSortColumn("m.priority");
                break;
            case "otherwebsite": //その他ウェブサイト
				modelSearchParam.setSortColumn("ew.follower_count");
                break;
		}

		//検索ワードに「'」が入っていたらエスケープする
		if (!StringUtils.isEmpty(modelSearchParam.getKeyword()) && modelSearchParam.getKeyword().indexOf("'") >= 0) {
			modelSearchParam.setKeyword(modelSearchParam.getKeyword().replace("'", "''"));
		}

		return userSearchPagingRepository.findBijinModelBySearchFilter(modelSearchParam, pageRequest);
	}

    public Page<SearchBijinModelDto> getUsersForAllianacePage(
            ModelSearchParamDto modelSearchParam,
			Long clientId,
			Byte typeId,
			Integer showCastOpenProfileFlg
    ) {
		PageRequest pageRequest = new PageRequest(modelSearchParam.getPageNumber(), modelSearchParam.getPageSize());

		switch(modelSearchParam.getSortColumn()) {
			case "name": //あいうえお
				modelSearchParam.setSortColumn("u.name");
				break;
			case "newest": //登録日
				modelSearchParam.setSortColumn("u.created");
				break;
			case "rating": //評価
				modelSearchParam.setSortColumn("m.average_evaluation");
				break;
			case "appointments": //cc起用回数
				modelSearchParam.setSortColumn("m.appointments");
				break;
			case "twitter": //twitterフォロワー数
				modelSearchParam.setSortColumn("COALESCE(m.twitter_follower_count,0)");
				break;
            case "instagram": //instagramフォロワー数
				modelSearchParam.setSortColumn("COALESCE(m.instagram_follower_count,0)");
                break;
            case "youtube": //youtubeチャンネル登録数
				modelSearchParam.setSortColumn("COALESCE(sns.youtube_channel_registered_count,0)");
				break;
            case "tiktok": //tiktokフォロワー数
				modelSearchParam.setSortColumn("COALESCE(sns.tiktok_follower_count,0)");
				break;
			case "response": //平均応答時間
				modelSearchParam.setSortColumn("m.average_response_time");
				break;
			case "lastlogin": //最終ログイン
				modelSearchParam.setSortColumn("u.last_login");
                break;
			case "priority": //表示優先度
				modelSearchParam.setSortColumn("m.priority");
                break;
			case "otherwebsite": //その他ウェブサイト
				modelSearchParam.setSortColumn("ew.follower_count");
				break;
		}

		//検索ワードに「'」が入っていたらエスケープする
		if (!StringUtils.isEmpty(modelSearchParam.getKeyword()) && modelSearchParam.getKeyword().indexOf("'") >= 0) {
			modelSearchParam.setKeyword(modelSearchParam.getKeyword().replace("'", "''"));
		}

        return userSearchPagingRepository.findBijinModelBySearchFilterAlliance(modelSearchParam, clientId, pageRequest, typeId, showCastOpenProfileFlg);
	}

	/**
	 * クライアント: メッセージ一覧
	 */
	public Page<MessageListDto> getMessageOverviewListPageForClient(final long clientId, final int pageNumber, final int pageSize
			, Byte status, String jobName, String castName, Long jobId, String profileCode, String sortColumn, String sortOrder) {
		PageRequest pageRequest = new PageRequest(pageNumber, pageSize);

		return castMessagePagingRepository.findCastMessageFilterWithSearchType(clientId, status, jobName, castName, jobId, profileCode
				, sortColumn, sortOrder, pageRequest, null, AccountType.CLIENT_ACCOUNT_ID, null, null, null);
	}

	public Page<ListLittleMessageDto> getMessageOverviewListPageForClientWithSearchType(final long clientId, final int pageNumber, final int pageSize
			, Byte status, String jobName, String castName, Long jobId, String profileCode, String sortColumn, String sortOrder, Byte searchType) {

		PageRequest pageRequest = new PageRequest(pageNumber, pageSize);
		Map<Long, List<Long>> jobIdAndModelIdMap = new HashMap<>();
		Page<ListLittleMessageDto> page = castMessagePagingRepository.findCientMessageFilterWithSearchType(clientId, status, jobName, castName, jobId, profileCode
				, sortColumn, sortOrder, pageRequest, null, AccountType.CLIENT_ACCOUNT_ID, searchType, null);
		page.getContent().forEach(
				e -> jobIdAndModelIdMap.computeIfAbsent(e.getJob().getId(), k -> new ArrayList<>()).add(e.getModelId())
		);
		List<CastMessageCancelDto> castMessageCancelList = jobCancelService.getCastMessageCancel(jobIdAndModelIdMap);
		for (CastMessageCancelDto dto : castMessageCancelList) {
			page.getContent()
					.stream()
					.filter(e -> (Objects.equals(e.getJob().getId(), dto.getJobId()) && Objects.equals(e.getModelId(), dto.getModelId())))
					.findFirst()
					.get()
					.setCastMessageCancel(dto);
		}
		return page;
	}

    /**
     * 事務局: メッセージ一覧
     */
	public Page<MessageListDto> getMessageOverviewListPageForAdmin(final long userId, final int pageNumber, final int pageSize
			, Byte status, String jobName, String castName, String jobId, String profileCode, String sortColumn, String sortOrder) {
		PageRequest pageRequest = new PageRequest(pageNumber, pageSize);
		Integer typeCheckId = null;
		Integer clientTypeId = null;
		Long jobIdValue = null;
		if (StringUtils.isNotEmpty(jobId)) {
			String tmpJobid = getJobId(jobId);
			String tmpClientTypeId = getClientTypeId(jobId);
			typeCheckId = getJobType(jobId);
			try {

				if (tmpJobid != null) {
					jobIdValue = Long.parseLong(tmpJobid);
				}

				if (tmpClientTypeId != null) {
					clientTypeId = Integer.parseInt(tmpClientTypeId);
				}

				if(jobId.length() != 15){
					typeCheckId = 99;
				}

			} catch (Exception e) {
				jobIdValue = null;
			}
		}
		return castMessagePagingRepository.findCastMessageFilter(null, status, jobName, castName, jobIdValue, profileCode
				, sortColumn, sortOrder, pageRequest, null, AccountType.ADMIN_ACCOUNT_ID, clientTypeId, typeCheckId);
	}

	/* モデル画面一覧 */

	/*
	 * モデル側案件一覧
	 */
	public Page<CastJobListNewDto> getJobsForModelPage(String profileCode, Long userId, final int pageNumber, final int pageSize, List<String> searchGenreColumn, List<String> searchRegionList, int searchType, String sortColumn, String order, boolean hasTaxCode, int castFeeRatio, boolean inProduction) {
		PageRequest pageRequest = new PageRequest(pageNumber, pageSize);

		Model model = modelRepository.findOneByProfileCode(profileCode);
		Long organizerId = model.getOrganizerId() == null ? 0 : model.getOrganizerId();


		boolean isAuditionOnly = searchType == 2 ? true : false;

		List<Integer> offerTypeList = null;
		if (searchGenreColumn != null && searchGenreColumn.size() > 0) {
			offerTypeList = GenreMappingUtil.getOfferTypeListFromCastGenreRelationList(searchGenreColumn);
		}

		List<Integer> prefectureIdList = new ArrayList<Integer>();
		if (searchRegionList != null && searchRegionList.size() > 0) {
			for (String searchRegionValue : searchRegionList) {
				Integer regionValue;

				try{
					regionValue = new Integer(searchRegionValue);
				} catch (NumberFormatException e){
					//うまく取得できない場合は「全国」を対象
					regionValue = new Integer(0);
				}
				int[] array = Constants.Job.getPrefectureIdList(regionValue);
				for (int i = 0; i < array.length; i++) {
					prefectureIdList.add(array[i]);
				}
			}
		}

		return jobSearchPagingRepository.searchApplicantsJob(profileCode, model.getAgencyCode(), offerTypeList, prefectureIdList, userId, isAuditionOnly, sortColumn, pageRequest, organizerId, hasTaxCode, castFeeRatio, inProduction);
	}

	/*
	 * モデル: 履歴一覧
	 */
	public Page<AllMessageListDto> getJobsAppliedPage(
			final long userId,
			String profileCode,
			final int pageNumber,
			final int pageSize,
			String jobType,
			String searchColumn,
			String searchValue,
			String sortColumn,
			String order
	) {
		PageRequest pageRequest = new PageRequest(pageNumber, pageSize);
		List<Subscriber> subscriberList =null;
		List<Offer> offerList = null;
		if (StringUtils.isEmpty(searchValue)) {
			//ステータス：未選択
			if("0".equals(jobType)){
				//案件：募集の場合
				subscriberList = subscriberRepository.findByAllMessagesModel(profileCode);
			}else if("1".equals(jobType)){
				//案件：指名の場合
				offerList = offerRepository.findOffersHistoryListMessageForReceiver(userId);
			}else{
				//案件：未選択の場合
				subscriberList = subscriberRepository.findByAllMessagesModel(profileCode);
				offerList = offerRepository.findOffersHistoryListMessageForReceiver(userId);
			}
        } else {
        	//ステータス選択あり
			byte status = Byte.parseByte(searchValue);
			if("0".equals(jobType)){
				//案件：募集の場合
				if(status == (byte)0) {
					//ステータス：応募中の場合、検討中も応募中として取得
					subscriberList=subscriberRepository.findSubscribedListForModel(profileCode);
				}else if(status == (byte)4){
					//ステータス：不合格の場合は、castが辞退した案件も取得
					subscriberList=subscriberRepository.findSubscriberListFailureForModel(profileCode);
				}else{
					//ステータス：応募中、不合格以外は、ステータスコード一致で取得（2:合格、3:検討中）
					subscriberList=subscriberRepository.findByMatchMessagesModel(profileCode,status);
				}
			}else if("1".equals(jobType)){
				//案件：指名の場合
				if(status == (byte)2){
					//ステータス：合格
					offerList = offerRepository.findOffersHistoryListPaymentMessageForReceiver(userId);
				}else if(status == (byte)3){
					//ステータス：検討中
					offerList = offerRepository.findOffersHistoryListPendingForReceiver(userId);
				}else if(status == (byte)4){
					//ステータス：不合格
					offerList = offerRepository.findOffersHistoryListFailureForReceiver(userId);
				}else{
					// ステータス：応募中（オファー中）
					offerList = offerRepository.findOffersHistoryListOfferedForReceiver(userId);
				}
			}else{
				//案件：未選択
				if(status == (byte)2){
					//ステータス：合格
					subscriberList=subscriberRepository.findByMatchMessagesModel(profileCode,status);
					offerList = offerRepository.findOffersHistoryListPaymentMessageForReceiver(userId);
				}else if(status == (byte)3){
					//ステータス：検討中
					subscriberList=subscriberRepository.findByMatchMessagesModel(profileCode,status);
					offerList = offerRepository.findOffersHistoryListPendingForReceiver(userId);
				}else if(status == (byte)4){
					//ステータス：不合格
					subscriberList=subscriberRepository.findSubscriberListFailureForModel(profileCode);
					offerList = offerRepository.findOffersHistoryListFailureForReceiver(userId);
				}else{
					// ステータス：応募中（オファー中）
					subscriberList=subscriberRepository.findSubscribedListForModel(profileCode);
					offerList = offerRepository.findOffersHistoryListOfferedForReceiver(userId);
				}
			}
		}

		List<AllMessageListDto> messageDtoList = new ArrayList<>();
		if(offerList!=null) {
			for(Offer offer: offerList){
				if(offer.getStatus() != 1 && offer.getStatus() != 5) messageDtoList.add(new AllMessageListDto(offer));
			}
		}
		if(subscriberList!=null) {
			for(Subscriber subscriber: subscriberList){
				if(subscriber.getJob().getApprovalStatus() != 4 && subscriber.getJob().getApprovalStatus() != 3) messageDtoList.add(new AllMessageListDto(subscriber));
			}
		}
		Collections.sort(messageDtoList, new Comparator<AllMessageListDto>() {
			public int compare(AllMessageListDto o1, AllMessageListDto o2) {
				if (o1.getSortDate() == null || o2.getSortDate() == null)
					return 0;
				return o2.getSortDate().compareTo(o1.getSortDate());
			}
		});

		int start = (int) pageRequest.getOffset();
		int end = (start + pageRequest.getPageSize()) > messageDtoList.size() ? messageDtoList.size() : (start + pageRequest.getPageSize());
		Page<AllMessageListDto> pages = new PageImpl<AllMessageListDto>(messageDtoList.subList(start, end), pageRequest, messageDtoList.size());
		return pages;
	}

	/*
	 * モデル: 履歴一覧（お仕事履歴）
	 */
	public Page<ModelJobHistoryDto> getJobsAppliedPages(final long userId, String profileCode, final int pageNumber, final int pageSize
			, String jobType, String searchColumn, String searchValue, String sortColumn, String order, byte searchType) {
		PageRequest pageRequest = new PageRequest(pageNumber, pageSize);
		Page<ModelJobHistoryDto> pages;
		if(searchValue == null || searchValue.isEmpty()){
			//searchValue=10 ステータス未選択
			pages = modelJobHistoryRepository.getModelJobHistory(userId,profileCode,searchType,order,jobType,"10",pageRequest);
		}else{
			pages = modelJobHistoryRepository.getModelJobHistory(userId,profileCode,searchType,order,jobType,searchValue,pageRequest);
		}
		return pages;
	}

	/*
	 * モデル: メッセージ一覧（軽量版）
	 */
	public Page<ModelMessageSearchDto> getAllMessageModelLight(final long userId,final String profileCode, final int pageNumber, final int pageSize, byte searchType, String sortColumn, String order) {
		PageRequest pageRequest = new PageRequest(pageNumber, pageSize);
		List<BigInteger> offerIdList = offerLightRepository.findOfferIdListByMessage(userId);
		List<BigInteger> subscriberIdList = subscriberLightRepository.findSubscriberIdList(profileCode);
		ArrayList<BigInteger> messageIdList = new ArrayList<BigInteger>();
		List<Long> jobIdList = new ArrayList<>();
		if (!offerIdList.isEmpty() && !subscriberIdList.isEmpty()) {
			messageIdList.addAll(messageRepository.findMessageIdListByOfferAndSubscriber(offerIdList, subscriberIdList));
		} else if (!offerIdList.isEmpty() && subscriberIdList.isEmpty()) {
			messageIdList.addAll(messageRepository.findMessageIdListByOffer(offerIdList));
		} else if (offerIdList.isEmpty() && !subscriberIdList.isEmpty()) {
			messageIdList.addAll(messageRepository.findMessageIdListBySubscriber(subscriberIdList));
		} else {
			List<ModelMessageSearchDto> messageList = new ArrayList<>();
			Pageable pageable = new PageRequest(pageNumber, pageSize);
			return new PageImpl<>(messageList, pageable, 0);
		}

        Page<ModelMessageSearchDto> returnval = modelMessagesPagingRepository.selectModelMessageList(searchType, messageIdList, pageRequest);
		if (!CollectionUtils.isEmpty(returnval.getContent())) {
			returnval.getContent().forEach(e -> jobIdList.add(e.getJobId()));
			List<CastMessageCancelDto> castMessageCancelList = jobCancelService.getCastMessageCancel(jobIdList, userId);
			for (CastMessageCancelDto dto : castMessageCancelList) {
				returnval.getContent().stream().filter(e -> e.getJobId() == dto.getJobId()).findFirst().get().setCastMessageCancel(dto);
			}
		}
		return returnval;
	}

	/*
	 * クライアント・モデル: メッセージ詳細
	 */
	public List<MessageDto> getMessageExchange(long subscriberId, byte receiverType) {

		List<MessageDto> messageDtoList = new ArrayList<MessageDto>();
		Subscriber subscriber = subscriberRepository.findById(subscriberId).orElse(null);

		// 既読フラグ更新
		for (Message message : subscriber.getMessages()) {
			if (message.getReceiverType() == receiverType && !message.isReadFlg()) {
				message.setReadFlg(Constants.Message.ReadFlg.READ);
				message = messageRepository.saveAndFlush(message);
			}

			if (!message.isReadFlg()
					&& receiverType == Constants.Common.AccountType.ORGANIZER_ACCOUNT_ID
					&& message.getReceiverType() == Constants.Common.AccountType.SUBSCRIBER_ACCOUNT_ID) {
				message.setReadFlg(Constants.Message.ReadFlg.READ);
				message = messageRepository.saveAndFlush(message);
			}

			if (receiverType == Constants.Common.AccountType.CLIENT_ACCOUNT_ID
					&& (message.getReceiverType() == Constants.Common.AccountType.ORGANIZER_ACCOUNT_ID
							|| message.getReceiverType() == Constants.Common.AccountType.AGENCY_ACCOUNT_ID)
					&& message.getSenderType() == Constants.Common.AccountType.SUBSCRIBER_ACCOUNT_ID) {
				message.setReadFlg(Constants.Message.ReadFlg.READ);
				message = messageRepository.saveAndFlush(message);
			}

			// キャストの場合は、DisplayFlag = 1のとき非表示
			// クライアントの場合は、DisplayFlag = 2のとき非表示
			if ((message.getDisplayFlag() == 1 && !(receiverType == Constants.Common.AccountType.CLIENT_ACCOUNT_ID || receiverType == Constants.Common.AccountType.ADMIN_ACCOUNT_ID))
			  || message.getDisplayFlag() == 2 && receiverType == Constants.Common.AccountType.CLIENT_ACCOUNT_ID) {
			} else {
				MessageDto dto = new MessageDto(message);
				if (message.getIncreaseRemunerationId() != null) {
					IncreaseRemuneration entity = increaseRemunerationRepository.findById(message.getIncreaseRemunerationId()).orElse(null);
					if (entity != null) {
						dto.setAddFee(entity.getAddFee());
						dto.setIncreaseCondition(entity.getIncreaseCondition());
						dto.setCastAcknowledgmentFlag(entity.getCastAcknowledgmentFlag());
						dto.setAdminApprovalFlag(entity.getAdminApprovalFlag());
						dto.setCompleteSettlementFlag(entity.getCompleteSettlementFlag());
						dto.setOfferType(entity.getOfferType());
						dto.setPaymentTiming(entity.getPaymentTiming());
						dto.setIncreaseType(entity.getIncreaseType());
					}
				}
				messageDtoList.add(dto);
			}

		}

		Collections.reverse(messageDtoList);

		return messageDtoList;
	}

    /**
     * 特集: viviキャスト取得
     *
     * @return 特集キャストリスト
     */
    public List<FeatureCastDto> getVivilist() {
        return featureRepository.featureVivi().stream().map(FeatureCastDto::new).collect(Collectors.toList());
    }

	/**
	 * 事務局: アカウント全取得
	 *
	 * @return アカウントリスト
	 */
	public List<UserDto> findAll() {
		return userRepository.findAll().stream().map(UserDto::new).collect(Collectors.toList());
	}

	/* DBにデータを登録 */

	/**
	 * アライアンス: 新規登録
	 */
	public ClientDto addAlliance(final CreateClientForm form, String subdomain) {
		form.setUserStatus((byte) 0);
		form.setToken(new BigInteger(130, random).toString(32));

		if (form.getAgencyId() != null) {
			form.setAgency(agencyRepository.findById(form.getAgencyId()).orElse(null));
		}

		Optional<User> mailcheck = mailcheck(form.getEmail());
		if (mailcheck.isPresent()) {
			throw new BCCOverlapException("OverlapRequest : " + form.getEmail());
		}

		Optional<Alliance> alliance = allianceRepository.findActiveAllianceBySubdomain(subdomain);
		if(!alliance.isPresent()) {
			throw new BCCEntityNotFoundException("Alliance not found. subdomain : " + subdomain);
		}

		AllianceCustom allianceCustom = allianceCustomRepository.findAllianceCustomBySubdomain(subdomain);

		// Userレコード作成
		User user = new User(
				form.getName(),
				form.getKana(),
				form.getPassword(),
				form.getEmail(),
				Constants.Common.AccountType.CLIENT_ACCOUNT_ID,
				form.getUserStatus(),
				form.getToken(),
				alliance.get().getId(),
				form.getAllianceIndificationCode()
		);
		user = userRepository.save(user);

		// Clientレコード作成
		Client client = new Client(
				user.getId(),
				user,
				form.getStaffName(),
				form.getStaffNameKana(),
				form.getStaffDivision(),
				form.getStaffPosition(),
				form.getUrl(),
				form.getTel(),
				form.getEmergencyContact(),
				form.getFax(),
				form.getZip(),
				form.getPrefectureId(),
				form.getAddress1(),
				form.getAddress2(),
				form.getAgency(),
				form.getUsageCorporateAbbreviation(),
				form.getCorporateAbbreviation(),
				form.getIdentification1(),
				form.getIdentification2(),
				form.getIcon(),
				true,
				100,
				form.getProfileCode(),
				form.getIdentification3(),
				form.getIdentification4(),
				(byte) 1,
				form.getIndustryGroup(),
				form.getIndustryType(),
				form.getMaterialInIndustry()
		);
		client = clientRepository.save(client);

		Timestamp timestamp = new Timestamp(new Date().getTime());

		// 決済方法設定
		byte paymentType = 1;
		byte accountType = 1;
		switch(allianceCustom.getBillingType()){
			case (byte)0:
				// 請求書決済のみ
    		    paymentType = 2;
    		    accountType = 0;
				break;
			case (byte)1:
				// カード決済のみ
    		    paymentType = 1;
    		    accountType = 1;
				break;
			case (byte)2:
				// 通常(決済方法選択)
				if(form.getSettlement() != null) {
					if(!form.getSettlement().equals("カード決済")){
						// 請求書決済
						paymentType = 2;
						accountType = 0;
					}else{
						// カード決済
						paymentType = 1;
						accountType = 1;
					}
				}
				break;
		}

		// Settlementレコード作成
		ClientSettlement settlement = new ClientSettlement(
				client.getUserId(),
				client,
				(byte) 1,
				paymentType,
				accountType,
				(byte) 1,
				"signup",
				timestamp,
				timestamp
			/*
			 * クライアントID
			 * (CLIENT)
			 * 決済マスタID
			 * (SETTLEMENT_CONFIG)
			 * 決済方法（0：その他　１：カード　２：手動）
			 * 課金形態（0：その他　１：従量　２：定額）
			 * レコード状態（0：無効　１：有効　２：削除）
			 * 最終更新者
			 * 作成日時
			 * 更新日時
			 */
		);
		settlement = clientSettlementRepository.save(settlement);
		client.setSettlement(settlement);

		return new ClientDto(client);
	}

	/**
	 * クライアント: 新規登録
	 */
	public ClientDto addClient(final CreateClientForm form) {
		form.setUserStatus((byte) 0);
		form.setToken(new BigInteger(130, random).toString(32));
		if (form.getAgencyId() != null) {
			form.setAgency(agencyRepository.findById(form.getAgencyId()).orElse(null));
		}
		Optional<User> mailcheck = mailcheck(form.getEmail());
		if (mailcheck.isPresent()) {
			throw new BCCOverlapException("OverlapRequest : " + form.getEmail());
		}

		// create saving repository in client Repository
		User user = new User(
				form.getName(),
				form.getKana(),
				form.getPassword(),
				form.getEmail(),
				Constants.Common.AccountType.CLIENT_ACCOUNT_ID,
				form.getUserStatus(),
				form.getToken()
		);
		user = userRepository.save(user);

		Client client = new Client(
				user.getId(),
				user,
				form.getStaffName(),
				form.getStaffNameKana(),
				form.getStaffDivision(),
				form.getStaffPosition(),
				form.getUrl(),
				form.getTel(),
				form.getEmergencyContact(),
				form.getFax(),
				form.getZip(),
				form.getPrefectureId(),
				form.getAddress1(),
				form.getAddress2(),
				form.getAgency(),
				form.getUsageCorporateAbbreviation(),
				form.getCorporateAbbreviation(),
				form.getIdentification1(),
				form.getIdentification2(),
				form.getIcon(),
				true,
				100,
				form.getProfileCode(),
				form.getIdentification3(),
				form.getIdentification4(),
				(byte) 1,
				form.getIndustryGroup(),
				form.getIndustryType(),
				form.getMaterialInIndustry()
		);
		client = clientRepository.save(client);

		Timestamp timestamp = new Timestamp(new Date().getTime());
		byte accountType = 1;
        byte paymentType = 1;
        if(form.getSettlement() != null){
    		if(form.getSettlement().equals("カード決済")){

    		}else{
    		    paymentType = 2;
    		    accountType = 0;
    		}
        }
		ClientSettlement settlement = new ClientSettlement(
				client.getUserId(),
				client,
				(byte) 1,
				paymentType,
				accountType,
				(byte) 1,
				"signup",
				timestamp,
				timestamp
			/*
			 * クライアントID
			 * (CLIENT)
			 * 決済マスタID
			 * (SETTLEMENT_CONFIG)
			 * 決済方法（0：その他　１：カード　２：手動）
			 * 課金形態（0：その他　１：従量　２：定額）
			 * レコード状態（0：無効　１：有効　２：削除）
			 * 最終更新者
			 * 作成日時
			 * 更新日時
			 */
		);
		settlement = clientSettlementRepository.save(settlement);
		client.setSettlement(settlement);

		return new ClientDto(client);
	}

	/**
	 * 指名案件　拒否情報追加
	 */
	public boolean addOfferReject(AddOfferRejectForm form, long receiverId) {

		boolean result = false;

		// 対象キャストが対象指名案件に属しているか確認
		OfferForCast offerForCast = offerForCastRepository.findOfferForReject(form.getOfferId(), receiverId);
		if(offerForCast != null){
			// 指名案件　拒否情報追加
			OfferRejectDto offerRejectDto = form.saveEntity(offerRejectRepository);
			if(offerRejectDto != null) result = true;
		}

		return result;
	}

	/**
	 * 指名案件　拒否情報追加 (Enterprise)
	 */
	public boolean addOfferRejectForEnterprise(AddOfferRejectForm form, long receiverId, long organizerId) {

		boolean result = false;

		// 対象キャストが対象クライアントに属しているか確認
		ModelLight modelLight = modelLightRepository.findCastByOrganizerId(receiverId, organizerId);
		if(modelLight != null){
			// 指名案件　拒否情報追加
			OfferRejectDto offerRejectDto = form.saveEntity(offerRejectRepository);
			if(offerRejectDto != null) result = true;
		}

		return result;
	}

	/**
	 * 対象の指名案件拒否情報のクライアント通知フラグの無効化
	 */
	public boolean disableClientNotificationForOfferReject(long offerId, long submitterId){
		offerRejectRepository.disableClientNotificationFlgByOfferId(offerId, submitterId);
		return true;
	}

	/**
	 * モデル: 仮登録
	 */
	public User addModel(final CreateModelForm form) {
		Optional<User> mailcheck = modelmailcheck(form.getEmail());
		if (mailcheck.isPresent()) {
			throw new BCCOverlapException("OverlapRequest : " + form.getEmail());
		}
        String password = form.getPassword();

        String salt = RandomStringUtils.randomAlphanumeric(40);

        // create saving repository in client Repository
		User user = new User(
				"dumy",
				null,
                messagePasswordEncoderConfig.encodePassword(password,salt),
				form.getEmail(),
				(byte) 2,
				(byte) 0,
				new BigInteger(130, random).toString(32)
		);
		user = userRepository.save(user);

        String profileCode = ProfileCodeCreator.create(user, modelRepository.getModelCount());

        Model entity = new Model(
                user.getId(),
                user,
                profileCode != null ? profileCode : "model" + user.getId(),
                "dumy",
                "dumy",
                form.getBirthdate(),
                (byte)0,
                (short)0,
                (byte) 0,
                (byte) 0,
                (byte) 0,
                null,
                "",
                null,
                (byte) 2, //表示優先度。デフォルト2(B)で登録
                form.getLastName(),
                form.getFirstName(),
                form.getLastNameKana(),
                form.getFirstNameKana(),
                form.getPrefectureId(),
                form.getZip(),
                form.getAddress1(),
                null,
                form.getTel(),
                null,
                false,
                salt,
                null,
                (byte)0,
                null,
                0,
                null,
                null,
                null,
                null,
                null,
                (byte)1,
                null,
                null,
				null,
				null,
				null);
        entity.setCurrentPrefecturesId(form.getCurrentPrefectureId() == null ? 0 : form.getCurrentPrefectureId());

        if(form.getAgencyCode() != null){
			entity.setAgencyCode(form.getAgencyCode());
			CastRegisterAgent agent = castRegisterAgentRepository.findAgencyByAgencyCode(form.getAgencyCode());
			if(agent != null) {
				entity.setIsOpenProfile(agent.getCastRegistPrivateFlg() ? (byte) 0 : (byte) 1);
			}
        }
        if(form.getOrganizerId() != null){
			entity.setOrganizerId(form.getOrganizerId());
			CastRegisterProduction production = castRegisterProductionRepository.findById(form.getOrganizerId()).orElse(null);
			if(production != null) {
				entity.setIsOpenProfile(production.getCastRegistPrivateFlg() ? (byte) 0 : (byte) 1);
			}
        }

        modelRepository.save(entity);

        return user;
	}
	/**
     * モデル: メールアドレスからキャストを取得
     */
    public User getModelByMailAddress(final String mailAddress) {

        // create saving repository in client Repository
        User user = userRepository.findByUser(mailAddress);

        return user;
    }

	/**
	 * 仮登録メール再送 - パスワードを更新
	 * @param form
	 * @param id
	 * @return
	 */
	public void changeReregisterPassword(final CreateModelForm form, final long id) {
		User user = getUser(id);
		Model model = getModel(user.getId());

		String newPassword = form.getPassword();
		user.setPassword(messagePasswordEncoderConfig.encodePassword(newPassword, model.getSalt()));
		userRepository.saveAndFlush(user);
	}



	//XXXXXXXXXXXXXXX 代理店新規登録/編集   START

	public AgencyDto adminEditAgency(final Long entityId, final AdminEditAgencyForm form, final Long accountId) {
		Agency entity = agencyRepository.findById(entityId).orElse(null);
		User userEntity = userRepository.findById(entity.getUserId()).orElse(null);
		Client clientEntity = clientRepository.findById(entity.getUserId()).orElse(null);
		if (entity == null && userEntity == null && clientEntity == null) throw new BCCEntityNotFoundException("Agency not found. id : " + entityId);

		if("delete".equals(form.getClientLogoImg())){
			form.setClientLogoImg(null);
			entity.setClientLogoImg(null);
		}
		if("delete".equals(form.getClientAboutImg1())){
			form.setClientAboutImg1(null);
			entity.setClientAboutImg1(null);
		}
		if("delete".equals(form.getClientAboutImg2())){
			form.setClientAboutImg2(null);
			entity.setClientAboutImg2(null);
		}
		if("delete".equals(form.getCastPanelImg())){
			form.setCastPanelImg(null);
			entity.setCastPanelImg(null);
		}
		if("delete".equals(form.getClientBackgroundImg())){
			form.setClientBackgroundImg(null);
			entity.setClientBackgroundImg(null);
		}

		if(form.getPassword() == null){
		    form.setPassword(entity.getPassword());
		}else {
		    form.setPassword(passwordEncoder.encode(form.getPassword()));
		}
		EntityUtil.checkVersion(entity, form.getVersion());
		clientEntity.setTestFlg(form.getTestFlg());
		clientRepository.save(clientEntity);
		userEntity.setName(form.getAgencyName());
		userRepository.save(userEntity);
		return form.saveEntity(entity, agencyRepository, accountId);
	}

	/**
	 * 代理店: 新規登録
	 */
	public AgencyDto adminAddAgency(final AdminCreateAgencyForm form) {

		form.setPassword(passwordEncoder.encode(form.getPassword()));
		form.setAuthorityLevel((byte)1);
		AgencyDto agencyDto = form.saveEntity(agencyRepository);

		Agency agency = agencyRepository.findById(agencyDto.getId()).orElse(null);
		if (agency == null) throw new BCCEntityNotFoundException("Agency not found. id : " + agencyDto.getId());

		User user = new User(
				agency.getAgencyName(),
				null,
				null,
				agency.getEmail(),
				Constants.Common.AccountType.AGENCY_ACCOUNT_ID,
				(byte) 1,
				null
		);
		user = userRepository.save(user);

		// agencyにuserIdを設定
		agency.setUserId(user.getId());
		agencyRepository.save(agency);

		Client client = new Client(
				user.getId(),
				user,
				"担当者名",
				null,
				null,
				null,
				null,
				(byte) 1,
				null,
				null,
				null,
				true,
				100,
				(byte) 1
		);
		client = clientRepository.save(client);

		Timestamp timestamp = new Timestamp(new Date().getTime());
		byte paymentType = 2;
		byte accountType = 0;

		ClientSettlement settlement = new ClientSettlement(
				client.getUserId(),
				client,
				(byte) 1,
				paymentType,
				accountType,
				(byte) 1,
				"signup",
				timestamp,
				timestamp
		);
		clientSettlementRepository.save(settlement);


		return agencyDto;
	}
//XXXXXXXXXXXXXXXX    代理店新規登録  END


	/*
     * クライアント: 案件登録
     */
	public JobDto addJob(final CreateJobForm form, final Long accountId) {
		form.setClientId(accountId);
        if("delete".equals(form.getImg1())){
            form.setImg1(null);
        }
        if("delete".equals(form.getImg2())){
            form.setImg2(null);
        }
        if("delete".equals(form.getImg3())){
            form.setImg3(null);
        }

        JobDto job = form.saveEntity(jobSimpleRepository, accountId);

		OfferItem offerItem = new OfferItem(
				job.getId(),
				getJob(job.getId()),
				form.getCopyrightedMatterialLimit(),
				form.getImageUsageNoLimit(),
				form.getImageUsageStart(),
				form.getImageUsageEnd(),
				form.getSnsUsage(),
				form.getSnsUrl(),
				form.getSnsPostCount(),
				form.getSnsPostCondition(),
				form.getSnsPostConditionDetail(),
				form.getAcceptsSuggestions(),
				form.getContentionScope(),
				form.getCompetitiveExclusionLimit(),
				form.getContentionStart(),
				form.getContentionEnd(),
				form.getInformationRelease(),
				form.getInformationPlace(),
				form.getCopyrightedMatterialPlaceDetail(),
				null
		);
		offerItemRepository.save(offerItem);

		return job;
	}


	/**
	 * settlementOrder: 新規登録
	 */
	public SettlementOrderDto addSettlementOrder(SettlementOrderDto settlementOrderDto, boolean addSettlementFlag) {
		// create saving repository in client Repository
		Job job = null;
		Offer offer = null;
		if (settlementOrderDto.getJob() != null) {
			job = new Job();
			job.setId(settlementOrderDto.getJob().getId());
		} else if(settlementOrderDto.getOffer() != null) {
			offer = new Offer();
			offer.setId(settlementOrderDto.getOffer().getId());
		}
		SettlementOrder settlementOrder = new SettlementOrder(
				offer,
				job,
				settlementOrderDto.getInvoiceAmount(),
				settlementOrderDto.getRemuneration(),
				0,
				settlementOrderDto.getMatchingCommissionCost(),
				settlementOrderDto.getConsumptionTaxCost(),
				settlementOrderDto.getSonyPaymentCost(),
				settlementOrderDto.getCount(),
				settlementOrderDto.getStatus(),
				settlementOrderDto.getStatusText() != null ? settlementOrderDto.getStatusText() : "",
				settlementOrderDto.getCreditCompanyName(),
				settlementOrderDto.getPaymentType(),
				settlementOrderDto.getAccountType(),
				settlementOrderDto.getTransactionDatetime(),
				new Date(),
				settlementOrderDto.getMatchingCommissionFreeCount(),
                settlementOrderDto.getAddFeeTotal(),
                settlementOrderDto.getOverMatchingCommissionCost(),
                null,
                null,
                settlementOrderDto.getIncreaseType()
		);
		settlementOrder.setAddSettlementFlag(addSettlementFlag);
		settlementOrderRepository.save(settlementOrder);
		settlementOrderDto.setId(settlementOrder.getOrderId());
		return settlementOrderDto;
	}


	/*
     * クライアント: 案件下書き保存
     */
	public JobDto jobDraftSave(final DraftSaveJobForm form, final long accountId) {
		form.setClientId(accountId);
		if (form.getId() == null) {

			if("delete".equals(form.getMainImg())){
				fileService.deleteS3FilesWithChildren(awsBucketName, "uploaded/job/" + form.getId() + "/" + form.getMainImg());
				form.setMainImg(null);
			}
			if("delete".equals(form.getImg1())){
				fileService.deleteS3FilesWithChildren(awsBucketName, "uploaded/job/" + form.getId() + "/" + form.getImg1());
				form.setImg1(null);
			}
			if("delete".equals(form.getImg2())){
				fileService.deleteS3FilesWithChildren(awsBucketName, "uploaded/job/" + form.getId() + "/" + form.getImg2());
				form.setImg2(null);
			}
			if("delete".equals(form.getImg3())){
				fileService.deleteS3FilesWithChildren(awsBucketName, "uploaded/job/" + form.getId() + "/" + form.getImg3());
				form.setImg3(null);
			}
			JobDto job = form.saveEntity(jobSimpleRepository, accountId);

			OfferItem offerItem = new OfferItem(
					job.getId(),
					getJob(job.getId()),
					form.getCopyrightedMatterialLimit(),
					form.getImageUsageNoLimit(),
					form.getImageUsageStart(),
					form.getImageUsageEnd(),
					form.getSnsUsage(),
					form.getSnsUrl(),
					form.getSnsPostCount(),
					form.getSnsPostCondition(),
					form.getSnsPostConditionDetail(),
					form.getAcceptsSuggestions(),
					form.getContentionScope(),
					form.getCompetitiveExclusionLimit(),
					form.getContentionStart(),
					form.getContentionEnd(),
					form.getInformationRelease(),
					form.getInformationPlace(),
					form.getCopyrightedMatterialPlaceDetail(),
					null
			);
			offerItemRepository.save(offerItem);

			return job;
		} else {
			JobSimple entity = jobSimpleRepository.findById(form.getId()).orElse(null);

			if (entity == null) throw new BCCEntityNotFoundException("Job not found. id : " + form.getId());
			//EntityUtil.checkVersion(entity, form.getVersion());

			//TODO:すでにある画像を削除する
			if("delete".equals(form.getImg1())){
				if (Objects.nonNull(entity.getImg1())) {
					fileService.deleteS3FilesWithChildren(awsBucketName, "uploaded/job/" + entity.getId() + "/" + entity.getImg1());
				}
				form.setImg1(null);
				entity.setImg1(null);
			}
			if("delete".equals(form.getImg2())){
				if (Objects.nonNull(entity.getImg2())) {
					fileService.deleteS3FilesWithChildren(awsBucketName, "uploaded/job/" + entity.getId() + "/" + entity.getImg2());
				}
				form.setImg2(null);
				entity.setImg2(null);
			}
			if("delete".equals(form.getImg3())){
				if (Objects.nonNull(entity.getImg3())) {
					if (Objects.nonNull(entity.getImg3())) {
						fileService.deleteS3FilesWithChildren(awsBucketName, "uploaded/job/" + entity.getId() + "/" + entity.getImg3());
					}
				}
				form.setImg3(null);
				entity.setImg3(null);
			}
			entity.setOpenForRecommend(form.getOpenForRecommend());
			JobDto dto = form.saveEntity(entity, jobSimpleRepository, accountId);

			OfferItem item = offerItemRepository.findById(form.getId()).orElse(null);
			if(item != null){
				item.setCopyrightedMatterialLimit(form.getCopyrightedMatterialLimit());
				item.setImageUsageNoLimit(form.getImageUsageNoLimit());
				item.setImageUsageStart(form.getImageUsageStart());
				item.setImageUsageEnd(form.getImageUsageEnd());
				item.setSnsUsage(form.getSnsUsage());
				item.setSnsUrl(form.getSnsUrl());
				item.setSnsPostCount(form.getSnsPostCount());
				item.setSnsPostCondition(form.getSnsPostCondition());
				item.setSnsPostConditionDetail(form.getSnsPostConditionDetail());
				item.setAcceptsSuggestions(form.getAcceptsSuggestions());
				item.setContentionScope(form.getContentionScope());
				item.setCompetitiveExclusionLimit(form.getCompetitiveExclusionLimit());
				item.setContentionStart(form.getContentionStart());
				item.setContentionEnd(form.getContentionEnd());
				item.setInformationRelease(form.getInformationRelease());
				item.setInformationPlace(form.getInformationPlace());
				item.setCopyrightedMatterialPlaceDetail(form.getCopyrightedMatterialPlaceDetail());


			}else {
				//ない場合新規にレコードを作成
				OfferItem offerItem = new OfferItem(
						form.getId(),
						getJob(form.getId()),
						form.getCopyrightedMatterialLimit(),
						form.getImageUsageNoLimit(),
						form.getImageUsageStart(),
						form.getImageUsageEnd(),
						form.getSnsUsage(),
						form.getSnsUrl(),
						form.getSnsPostCount(),
						form.getSnsPostCondition(),
						form.getSnsPostConditionDetail(),
						form.getAcceptsSuggestions(),
						form.getContentionScope(),
						form.getCompetitiveExclusionLimit(),
						form.getContentionStart(),
						form.getContentionEnd(),
						form.getInformationRelease(),
						form.getInformationPlace(),
						form.getCopyrightedMatterialPlaceDetail(),
						null
				);
				offerItemRepository.save(offerItem);
			}


			return dto;
		}
	}

	/*
	 * クライアント: メッセージ送信
	 */
	public MessageLight send(CreateMessageForm form, final long createAccountId, final byte createAccountType) {
		Date now = new Date();
		MessageLight entity = new MessageLight(
				form.getSubscriberId(),
				null,
				createAccountId,
				createAccountType,
				now,
				form.getSubscriberId(),
				Constants.Common.AccountType.SUBSCRIBER_ACCOUNT_ID,
				form.getMessage(),
				Constants.Message.ReadFlg.NOT_READ,
				form.getImg(),
				(byte)0,
				null,
				null,
                form.getFileName()
		);
		entity = messageLightRepository.save(entity);
		return entity;
	}

	/*
	 * アドミン: メッセージ送信
	 */
	public MessageLight sendFromAdmin(CreateMessageForm form, final long createAccountId, final byte createAccountType) {
		Date now = new Date();
		MessageLight entity = new MessageLight(
				form.getSubscriberId(),
				null,
				createAccountId,
				createAccountType,
				now,
				isMessageToCast(form.getReceiverType()) ? form.getSubscriberId() : form.getReceiverId(),
				isMessageToCast(form.getReceiverType()) ? Constants.Common.AccountType.SUBSCRIBER_ACCOUNT_ID : Constants.Common.AccountType.CLIENT_ACCOUNT_ID,
				form.getMessage(),
				Constants.Message.ReadFlg.NOT_READ,
				form.getImg(),
				(byte)0,
				null,
				null,
				form.getFileName()
		);
		return messageLightRepository.save(entity);
	}

	/**
	 * Check if receiver is client or cast
	 * @param receiverType 1 is client and 2 or null is cast
	 * @return is cast or not
	 */
	public boolean isMessageToCast(Byte receiverType) {
		return (receiverType == null || receiverType != Constants.Common.AccountType.CLIENT_ACCOUNT_ID);
	}

	/*
	 * メッセージ送信(EP) キャスト代理
	 */
	public MessageLight sendFromEnterprise(CreateMessageForm form, final long createAccountId, final byte receiverType, final long submitterId) {
		Date now = new Date();
		MessageLight entity = new MessageLight(
				form.getSubscriberId(),
				null,
				createAccountId,
				receiverType,
				now,
				submitterId,
				Constants.Common.AccountType.CLIENT_ACCOUNT_ID,
				form.getMessage(),
				Constants.Message.ReadFlg.NOT_READ,
				form.getImg(),
				(byte)0,
				null,
				null,
				form.getFileName()
		);
		entity = messageLightRepository.save(entity);
		return entity;
	}

	/*
	 * クライアント: メッセージ送信(EP)
	 */
	public MessageLight sendFromEnterpriseClient(CreateMessageForm form, final long createAccountId, final byte receiverType) {
		Date now = new Date();
		MessageLight entity = new MessageLight(
				form.getSubscriberId(),
				null,
				createAccountId,
				receiverType,
				now,
				form.getSubscriberId(),
				Constants.Common.AccountType.SUBSCRIBER_ACCOUNT_ID,
				form.getMessage(),
				Constants.Message.ReadFlg.NOT_READ,
				form.getImg(),
				(byte)0,
				null,
				null,
				form.getFileName()
		);
		entity = messageLightRepository.save(entity);
		return entity;
	}

	/*
	 * クライアント: モデルの案件メッセージの取得
	 */
	public List<Subscriber> getMessagesbyProfileCode(String profileCode){
		return subscriberRepository.findByMessagesModel(profileCode);
	}

	/*
	 * クライアント: モデルの指名オファーメッセージの取得
	 */
	public List<Offer> getMessagesbyUserId(long id){
		return offerRepository.findViewableOffersListMessageForReceiver(id);
	}

	/*
	 * クライアント: オファーメッセージ送信
	 */
	public MessageLight sendOfferMessage(CreateMessageForm form, final long createAccountId, final byte createAccountType, final long receiverId, final byte receiverType) {
		Date now = new Date();
		MessageLight entity = new MessageLight(
				null,
				form.getOfferId(),
				createAccountId,
				createAccountType,
				now,
				receiverId,
				receiverType,
				form.getMessage(),
				Constants.Message.ReadFlg.NOT_READ,
				form.getImg(),
				(byte)0,
				null,
				null,
				form.getFileName()
		);
		entity = messageLightRepository.save(entity);
		return entity;
	}


	/*
	 * アドミン: オファーメッセージ送信
	 */
	public MessageLight sendOfferMessageFromAdmin(CreateMessageForm form, final long createAccountId, final byte createAccountType, final long receiverId, final byte receiverType) {
		Date now = new Date();
		MessageLight entity = new MessageLight(
				null,
				form.getOfferId(),
				createAccountId,
				createAccountType,
				now,
				isMessageToCast(form.getReceiverType()) ? receiverId : form.getReceiverId(), // Change receiver id and type if receiver is client
				isMessageToCast(form.getReceiverType()) ? receiverType : Constants.Common.AccountType.CLIENT_ACCOUNT_ID,
				form.getMessage(),
				Constants.Message.ReadFlg.NOT_READ,
				form.getImg(),
				(byte)0,
				null,
				null,
				form.getFileName()
		);
		return messageLightRepository.save(entity);
	}


	/*
	 * オファーメッセージ送信(EP) キャスト代理
	 */
	public MessageLight sendOfferMessageFromEnterprise(CreateMessageForm form, final long createAccountId, final byte receiverType, final long submitterId) {
		Date now = new Date();
		MessageLight entity = new MessageLight(
				null,
				form.getOfferId(),
				createAccountId,
				receiverType,
				now,
				submitterId,
				Constants.Common.AccountType.CLIENT_ACCOUNT_ID,
				form.getMessage(),
				Constants.Message.ReadFlg.NOT_READ,
				form.getImg(),
				(byte)0,
				null,
				null,
				form.getFileName()
		);
		entity = messageLightRepository.save(entity);
		return entity;
	}

	/*
	 * クライアント: オファーメッセージ送信(EP)
	 */
	public MessageLight sendOfferMessageFromEnterpriseClient(CreateMessageForm form, final long createAccountId, final byte accountType, final long receiverId, final byte receiberType) {
		Date now = new Date();
		MessageLight entity = new MessageLight(
				null,
				form.getOfferId(),
				createAccountId,
				accountType,
				now,
				receiverId,
				receiberType,
				form.getMessage(),
				Constants.Message.ReadFlg.NOT_READ,
				form.getImg(),
				(byte)0,
				null,
				null,
				form.getFileName()
		);
		entity = messageLightRepository.save(entity);
		return entity;
	}

	/*
	 * モデル・オーガナイザー: オファーメッセージ送信
	 */
	public MessageDto sendOfferMessageToClient(CreateMessageForm form) {
		Offer offer = offerRepository.findById(form.getOfferId()).orElse(null);


		Date now = new Date();
		Message entity = new Message(
				offer,
				offer.getUserByReceiverId().getId(),
				offer.getUserByReceiverId().getTypeId(),
				now,
				offer.getUserBySubmitterId().getId(),
				offer.getUserBySubmitterId().getTypeId(),
				form.getMessage(),
				Constants.Message.ReadFlg.NOT_READ,
				form.getImg(),
				(byte)0,
				null,
				null,
				form.getFileName()
		);
		entity = messageRepository.save(entity);
		return new MessageDto(entity);
	}

	/*
	 * モデル: 応募登録
	 */
	public SubscriberV2Dto addSubscriber(CreateSubscriberForm form) {
		Subscriber subscriberCheck = subscriberRepository.findBySameSubscribersCheck(form.getJobId(), form.getProfileCode());
		if (subscriberCheck != null) throw new BCCBadRequestException("すでに応募済みです");
		return form.saveEntity(subscriberRepository);
	}

	/*
	 * モデル: メッセージ送信
	 */
	public MessageDto sendToClient(CreateMessageForm form) {

		Subscriber subscriber = subscriberRepository.findById(form.getSubscriberId()).orElse(null);

		Date now = new Date();
		Message entity = new Message(
				subscriber,
				form.getSubscriberId(),
				Constants.Common.AccountType.SUBSCRIBER_ACCOUNT_ID,
				now,
				subscriber.getJob().getClient().getUserId(),
				Constants.Common.AccountType.CLIENT_ACCOUNT_ID,
				form.getMessage(),
				Constants.Message.ReadFlg.NOT_READ,
				form.getImg(),
				(byte)0,
				null,
				null,
				form.getFileName()
		);
		entity = messageRepository.save(entity);
		return new MessageDto(entity);
	}

	public List<SkillGenre> getSkillGenreList() {
		return skillGenreRepository.findActiveGenre();
	}

	public List<SkillGenreDto> getSkillGenreDtoList() {
		List<SkillGenre> list = getSkillGenreList();
		List<SkillGenreDto> resultList = new ArrayList();
		for (SkillGenre skillGenre : list) {
			resultList.add(new SkillGenreDto(skillGenre));
		}
		return resultList;
	}

	/**
	 * モデル: スキル設定
	 * 登録済みのスキル設定を取得
	 */
	public List<SkillDto> findByProfileCodeActive(String profileCode) {
		return skillRepository.findByProfileCodeActive(profileCode).stream().map(SkillDto::new).collect(Collectors.toList());
	}

	/**
	 * モデル: スキル情報取得
	 * @param id
	 * @return
	 */
	public Skill getSkillDataById (String encId) {
		//ID:デコード
		Hashids hashids = new Hashids("SKD000", 8);
		long[] ids = hashids.decode(encId);
		Skill entity = skillRepository.findById(ids[0]).orElse(null);
		return entity;
	}

	public SkillDto getSkillById (String encId) {
		Skill entity = getSkillDataById(encId);
		if (entity!=null) {
			return new SkillDto(entity);
		}
		return null;
	}

	/*
	 * PIN登録済みのスキル情報件数取得
	 */
	public int numPinOn(String profileCode) { return skillRepository.numPinOn(profileCode); }

	/*
	 * モデル: スキル設定編集
	 */
	public SkillDto editSkillData(final EditSkillForm form) {
		SkillDto dto = new SkillDto();

		Skill entity = null;
		String encId = form.getEncId();
		if (StringUtils.isNotEmpty(encId)) entity = getSkillDataById(encId);

		if (entity == null) {
			// 新規登録
			entity = new Skill();
			entity.setUserId(form.getUserId());
			entity.setProfileCode(form.getProfileCode());
			entity.setSkillGenreId(Long.valueOf(form.getSkillGenreId()));
			entity.setTitle(form.getTitle());
			entity.setReferencePrice(Long.valueOf(form.getReferencePrice()));
			entity.setPeriod(form.getPeriod());
			entity.setDetail(form.getDetail());
			if (form.getAchivementUrl()!=null) entity.setAchivementUrl(form.getAchivementUrl());
			if (form.getCaution()!=null) entity.setCaution(form.getCaution());
			if (form.getPin()!=null) entity.setPin(form.getPin());
			entity.setDeleteFlag((byte) 0);
		} else {
			entity.setSkillGenreId(Long.valueOf(form.getSkillGenreId()));
			entity.setTitle(form.getTitle());
			entity.setReferencePrice(Long.valueOf(form.getReferencePrice()));
			entity.setPeriod(form.getPeriod());
			entity.setDetail(form.getDetail());
			if (StringUtils.isEmpty(form.getAchivementUrl())) {
				entity.setAchivementUrl(null);
			} else {
				entity.setAchivementUrl(form.getAchivementUrl());
			}
			if (form.getCaution()!=null) entity.setCaution(form.getCaution());
			if (form.getPin()!=null) entity.setPin(form.getPin());
			entity.setUpdatedAt(new Date());
		}

		skillRepository.saveAndFlush(entity);
		return new SkillDto(entity);
	}

	/**
	 * モデル: スキル設定を削除
	 *
	 * @param id ID
	 * @return skillDto
	 */
	public SkillDto skillReject(String encId) {
		Skill entity = getSkillDataById(encId);
		entity.setDeleteFlag((byte) 1);
		entity.setUpdatedAt(new Date());
		skillRepository.save(entity);
		return new SkillDto(entity);
	}

	/* DBのデータを変更 */

	/*
     * 事務局: クライアント編集
     */
	public ClientDto adminEditClient(final AdminEditClientForm form, final Long accountId,boolean deleteFlag1,boolean deleteFlag2,boolean deleteFlag3,boolean deleteFlag4) {
		Client entity = clientRepository.findById(form.getId()).orElse(null);
		if (entity == null) throw new BCCEntityNotFoundException("Client not found. id : " + form.getId());

		Optional<User> user = userRepository.mailCheck(form.getEmail(), (byte) 1);
		if (user.isPresent()) {
			throw new BCCOverlapException("OverlapRequest : " + form.getEmail());
		}
		entity.setAgency(form.getAgencyId() == null ? null : getAgencyById(form.getAgencyId()));

		EntityUtil.checkVersion(entity.getUser(), entity.getUser().getVersion());

		if (form.getPassword() != entity.getUser().getPassword()) {
			form.setPassword(passwordEncoder.encode(form.getPassword()));
		}

        //TODO:すでにある画像を削除する
        if(deleteFlag1){
            entity.setIdentification1(null);
            fileService.deleteFileInS3(awsBucketName, "uploaded/client/" + entity.getUserId() + "/" + entity.getUser().getToken() + "/" + entity.getIdentification1());
        }
        if(deleteFlag2){
            entity.setIdentification2(null);
            fileService.deleteFileInS3(awsBucketName, "uploaded/client/" + entity.getUserId() + "/" + entity.getUser().getToken() + "/" + entity.getIdentification2());
        }
        if(deleteFlag3){
            entity.setIdentification3(null);
            fileService.deleteFileInS3(awsBucketName, "uploaded/client/" + entity.getUserId() + "/" + entity.getUser().getToken() + "/" + entity.getIdentification3());
        }
        if(deleteFlag4){
            entity.setIdentification4(null);
            fileService.deleteFileInS3(awsBucketName, "uploaded/client/" + entity.getUserId() + "/" + entity.getUser().getToken() + "/" + entity.getIdentification4());
        }

		ClientSettlement settlement = clientSettlementRepository.findById(form.getId()).orElse(null);
		settlement.setAccountType(form.getAccountType());
		settlement.setPaymentType(form.getPaymentType());
		clientSettlementRepository.save(settlement);

		entity.setTestFlg(form.getTestFlg());
		return form.saveEntity(entity, clientRepository, userRepository, accountId);
	}

	/*
     * 事務局：代理店削除
     */
	public void agencyDelete(Long agencyId) {
		List<Client> entity = clientRepository.findByAgency(getAgencyById(agencyId));
		if (entity != null) {
			userRepository.updateUnsubscribingDateToClients(agencyId);
			clientRepository.resetAgencys(agencyId);
		}
	}

	/*
     * 事務局: 案件編集
     */
	public JobDto adminEditJob(final Long entityId, final AdminEditJobForm form, final Long accountId) {
		Job entity = jobRepository.findById(entityId).orElse(null);
		if (entity == null) throw new BCCEntityNotFoundException("Job not found. id : " + entityId);
		EntityUtil.checkVersion(entity, form.getVersion());

		if("delete".equals(form.getMainImg())){
			if (Objects.nonNull(entity.getMainImg())) {
				if (Objects.nonNull(entity.getMainImg())) {
					fileService.deleteS3FilesWithChildren(awsBucketName, "uploaded/job/" + entity.getId() + "/" + entity.getMainImg());
				}
			}
			form.setMainImg(null);
			entity.setMainImg(null);
		}
		if("delete".equals(form.getImg1())){
			if (Objects.nonNull(entity.getImg1())) {
				fileService.deleteS3FilesWithChildren(awsBucketName, "uploaded/job/" + entity.getId() + "/" + entity.getImg1());
			}
			form.setImg1(null);
			entity.setImg1(null);
		}
		if("delete".equals(form.getImg2())){
			if (Objects.nonNull(entity.getImg2())) {
				fileService.deleteS3FilesWithChildren(awsBucketName, "uploaded/job/" + entity.getId() + "/" + entity.getImg2());
			}
			form.setImg2(null);
			entity.setImg2(null);
		}
		if("delete".equals(form.getImg3())){
			if (Objects.nonNull(entity.getImg3())) {
				fileService.deleteS3FilesWithChildren(awsBucketName, "uploaded/job/" + entity.getId() + "/" + entity.getImg3());
			}
			form.setImg3(null);
			entity.setImg3(null);
		}
		if("delete".equals(form.getRecommendImg())){
			if (Objects.nonNull(entity.getRecommendImg())) {
				fileService.deleteS3FilesWithChildren(awsBucketName, "uploaded/job/" + entity.getId() + "/" + entity.getRecommendImg());
			}
			form.setRecommendImg(null);
			entity.setRecommendImg(null);
        }

		//recommendLevel=2　一押し設定された場合
		if(2 ==  form.getRecommendLevel()){
			//既存の一押し設定を初期化
			initBestRecommend();
		}
		else if((1 == form.getRecommendLevel()) && (countRecommends() > 5) ){
			//もっとも古いおすすめ案件設定初期化
			initOldestRecommends();
		}
		// offer_itemへ登録
		OfferItem offerItem = entity.getOfferItem();
		if (offerItem==null) {
		    offerItem = new OfferItem(entityId, entity);
        }

		if (form.getCopyrightedMatterialLimit() != null) {
			offerItem.setCopyrightedMatterialLimit(form.getCopyrightedMatterialLimit());
		}
		if(form.getImageUsageStart() != null){
			offerItem.setImageUsageStart(form.getImageUsageStart());
		}
		if(form.getImageUsageEnd() != null){
			offerItem.setImageUsageEnd(form.getImageUsageEnd());
		}
		if(form.getImageUsageNoLimit() != null){
			offerItem.setImageUsageNoLimit(form.getImageUsageNoLimit());
			if(form.getImageUsageNoLimit() == (byte) 1) {
				offerItem.setImageUsageStart(null);
				offerItem.setImageUsageEnd(null);
			}
		}
		if(form.getSnsUsage() != null){
			offerItem.setSnsUsage(form.getSnsUsage());
		}
		if(form.getSnsUrl() != null){
			offerItem.setSnsUrl(form.getSnsUrl());
		}
		if (form.getSnsPostCount() != null) {
			if (form.getSnsUsage() == 0 || form.getSnsUsage() == 1) {
				offerItem.setSnsPostCount(form.getSnsPostCount());
			} else {
				offerItem.setSnsPostCount(null);
			}
		}
		if (form.getSnsPostCondition() != null) {
			offerItem.setSnsPostCondition(form.getSnsPostCondition());
		}
		if (form.getSnsPostConditionDetail() != null) {
			offerItem.setSnsPostConditionDetail(form.getSnsPostConditionDetail());
		}
		if(form.getAcceptsSuggestions() != null){
			offerItem.setAcceptsSuggestions(form.getAcceptsSuggestions());
		}
		if(form.getContentionScope() != null){
			offerItem.setContentionScope(form.getContentionScope());
		}
		if (form.getCompetitiveExclusionLimit() != null) {
			offerItem.setCompetitiveExclusionLimit(form.getCompetitiveExclusionLimit());
		}
		if(form.getContentionStart() != null){
			offerItem.setContentionStart(form.getContentionStart());
		}
		if(form.getContentionEnd() != null){
			offerItem.setContentionEnd(form.getContentionEnd());
		}
		if(form.getInformationRelease() != null){
			offerItem.setInformationRelease(form.getInformationRelease());
		}
		if(form.getInformationPlace() != null){
			offerItem.setInformationPlace(form.getInformationPlace());
		}
		if (form.getCopyrightedMatterialPlaceDetail() != null) {
			offerItem.setCopyrightedMatterialPlaceDetail(form.getCopyrightedMatterialPlaceDetail());
		}
		if(form.getSettlementCompleteAutoMessage() != null){
			offerItem.setSettlementCompleteAutoMessage(form.getSettlementCompleteAutoMessage());
		}

		//HBLAB 20210301 Get data for audition and audition external link flag
		if (form.getAuditionFlag() != null) {
			offerItem.setAuditionFlag(form.getAuditionFlag());
		}

		if (form.getAuditionExternalLinkFlag() != null) {
			offerItem.setAuditionExternalLinkFlag(form.getAuditionExternalLinkFlag());
		}
		////HBLAB 20210301 End

		offerItemRepository.save(offerItem);
		return form.saveEntity(entity, jobRepository, accountId);
	}

	public void saveApprovedDateForJob(Long jobId) {
		Job job = jobRepository.findById(jobId).get();
		job.setApprovalDate(new Timestamp(System.currentTimeMillis()));
		jobRepository.save(job);
	}

	/**
	 * 事務局:Castist一覧画面
	 */
	public Page<TagCastlistListDto> getCastlistPages(
			final String searchValue,
			final boolean searchurlCode,
			final boolean searchCastlistName,
			final boolean searchGenreTagName,
			final boolean searchTagId,
			final String sortColumn,
			final String sortOrder,
			final int pageNumber,
			final int pageSize) {
		PageRequest pageRequest = new PageRequest(pageNumber, pageSize);
		return tagCastlistPagingRepository.findTagCastlist(searchValue, searchurlCode, searchCastlistName, searchGenreTagName, searchTagId, sortColumn, sortOrder, pageRequest).map(TagCastlistListDto::new);
	}

	/**
	 * 事務局:Castlist UrlCodeユニークチェック
	 * @return
	 */
	public int checkUrlCode(String urlCode) {
		return tagCastlistRepository.numCountOfHitsForUrlCode(urlCode);
	}

	/**
	 * 事務局：Castlist 設定済み優先順位を取得
	 * @return
	 */
	public List<TagCastlistDto> getCastlistRank() {
		return tagCastlistRepository.findByRank().stream().map(TagCastlistDto::new).collect(Collectors.toList());
	}

	/*
	 * Castlistの存在可否
	 */
	public TagCastlistDto isExistCastlistTagId (long tagid) {
		TagCastlist entity = tagCastlistRepository.findByTagId(tagid);
		if (entity!=null) {
			return new TagCastlistDto(entity);
		}
		return null;
	}

	/*
	 * 事務局： castlist登録（id付番）
	 */
	public long getCastlistId() {
		return tagCastlistRepository.findCurrentMaxId() + 1;
	}

	/*
	 * 事務局: castlist編集
	 */
	public TagCastlistDto adminEditCastlist(final AdminEditCastlistForm form) {
		TagCastlistDto dto = new TagCastlistDto();

		TagCastlist entity = tagCastlistRepository.findById(form.getId()).orElse(null);
		if (entity == null) {
			// 新規登録
			TagCastlist tagcastlist = new TagCastlist();
			if (form.getId()!=null) tagcastlist.setId(form.getId());
			if (form.getTagId()!=null) tagcastlist.setTagId(form.getTagId());
			if (form.getUrlCode()!=null) tagcastlist.setUrlCode(form.getUrlCode());
			if (form.getName()!=null) tagcastlist.setName(form.getName());
			if (form.getCastgenreImage()!=null && !form.getCastgenreImage().equals("delete")) tagcastlist.setCastgenreImage(form.getCastgenreImage());
			if (form.getHeaderImage()!=null && !form.getHeaderImage().equals("delete")) tagcastlist.setHeaderImage(form.getHeaderImage());
			if (form.getOgImage()!=null && !form.getOgImage().equals("delete")) tagcastlist.setOgImage(form.getOgImage());
			if (form.getCaption()!=null) tagcastlist.setCaption(form.getCaption());
			if (form.getTitle()!=null) tagcastlist.setTitle(form.getTitle());
			if (form.getDescription()!=null) tagcastlist.setDescription(form.getDescription());
			if (form.getRank()!=null) tagcastlist.setRank(form.getRank());
			if (form.getPostingStartDate()!=null) tagcastlist.setPostingStartDate(form.getPostingStartDate());
			if (form.getPostingEndDate()!=null) tagcastlist.setPostingEndDate(form.getPostingEndDate());
			if (form.getAvailable()!=null) tagcastlist.setAvailable(form.getAvailable());
			if (form.getDeleteFlag()!=null) tagcastlist.setDeleteFlag(form.getDeleteFlag());

			entity = tagCastlistRepository.save(tagcastlist);
			dto = new TagCastlistDto(entity);
		} else {
			//TODO:すでにある画像を削除する
			if("delete".equals(form.getCastgenreImage())){
				form.setCastgenreImage(null);
				entity.setCastgenreImage(null);
				fileService.deleteFileInS3(awsBucketName, "uploaded/castlist/" + entity.getId() + "/" + entity.getCastgenreImage());
			}
			if("delete".equals(form.getHeaderImage())){
				form.setHeaderImage(null);
				entity.setHeaderImage(null);
				fileService.deleteFileInS3(awsBucketName, "uploaded/castlist/" + entity.getId() + "/" + entity.getHeaderImage());
			}
			if("delete".equals(form.getOgImage())){
				form.setOgImage(null);
				entity.setOgImage(null);
				fileService.deleteFileInS3(awsBucketName, "uploaded/castlist/" + entity.getId() + "/" + entity.getOgImage());
			}

            if (form.getPostingStartDate()!=null) {
                entity.setPostingStartDate(form.getPostingStartDate());
            } else {
                entity.setPostingStartDate(null);
            }
            if (form.getPostingEndDate()!=null) {
                entity.setPostingEndDate(form.getPostingEndDate());
            } else {
                entity.setPostingEndDate(null);
            }

            entity.setUpdatedAt(new Date());
			dto = form.saveEntity(entity, tagCastlistRepository);
		}

		return dto;
	}

	/**
	 * 事務局: Castlist削除
	 *
	 * @param id ID
	 * @return TagCastlist
	 */
	public TagCastlistDto castlistReject(final long id) {
		TagCastlist entity = tagCastlistRepository.findById(id).orElse(null);
		entity.setDeleteFlag((byte) 1);
        entity.setUpdatedAt(new Date());
		tagCastlistRepository.save(entity);
		return new TagCastlistDto(entity);
	}

    /**
     * 事務局：タグ管理・Castlist 該当キャストCSVのバリデーション
     * @param userData
     * @return
     * @throws IOException
     */
    public List<String> validateBundleRegistCsv(List<String> userData) throws IOException{
        //nullのデータを削除
        userData.removeAll(Collections.singleton(null));
        return CsvReaderUtil.validateBundleRegistCsvData(userData);
    }

    /**
	 * 事務局：Castlist 該当キャスト登録
	 */
	public boolean registCastlistForCastCsv(final long id, List<String> userData, final long updateUser) throws IOException{
		//nullのデータを削除
		userData.removeAll(Collections.singleton(null));

		/*
		TagCastlist tcl = tagCastlistRepository.findById(id).get();
		long tagId = tcl.getTagId();
		 */

		Long tagId = tagCastlistRepository.findTagIdById(id);

        bundleUploadCastCsv(tagId, userData, updateUser);
		return true;
	}


    /**
     * 事務局：タグ管理 該当キャスト登録
     */
    public boolean registGenretagForCastCsv(final long id, List<String> userData, final long updateUser) throws IOException {
        //nullのデータを削除
        userData.removeAll(Collections.singleton(null));

        bundleUploadCastCsv(id, userData, updateUser);
        return true;
    }

	/**
	 *
	 * @param tagId
	 * @param userData
	 * @param updateUser
	 * @throws IOException
	 */
	private void bundleUploadCastCsv(long tagId, List<String> userData, long updateUser) throws IOException {

		// 準備：該当タグIDに該当するユーザを無効（status:0）とする。
		// 理由としては、アップロードされたCSVのみがつねに正となるように。
		usergenretagRepository.resetStatusByTagId((byte)0, tagId);

		// CSVに該当するユーザのみ有効（status:1）に変更する。
		for (String profileCode : userData) {
			Long userId = modelRepository.findUserIdByProfileCode(profileCode);
			if (Objects.nonNull(userId)) {
				int tagCount = usergenretagRepository.countByUserIdAndTagId(userId, tagId);
				if (tagCount > 0) {
				    usergenretagRepository.activateUserByTag(userId, tagId, (byte)1, updateUser);
				} else {
					usergenretagRepository.registerUserByTag(userId, tagId, updateUser);
				}
			}
		}
	}

        /*
     * クライアント: 応募者ステータス更新
     */
	private static final List<String> EDIT_PROPERTIES = ImmutableList.of("subscriberId", "subscriberStatus", "subscriberStatusText");

	public SubscriberDto changeStatus(final long id, EditSubscriberForm form, final long updateAccountId) {//TODO: No form needed?
		Subscriber entity = getSubscriber(id);
		EntityUtil.checkVersion(entity, form.getVersion());
		BeanUtil.setIfNotEmpty(form, entity, EDIT_PROPERTIES);
		entity = subscriberRepository.save(entity);

		return new SubscriberDto(entity);
	}

	/**
	 * Change offer status to not pass by client
	 * @param offer
	 */
	public void ChangeOfferStatusToFail(Offer offer) {
		offer.setStatus(Constants.Subscriber.SubscriberStatus.NOT_PASS);
		offerRepository.save(offer);
	}

	/**
	 * 対象案件の応募者をステータスで一括変更する
	 * @param jobId
	 * @param jobType
	 * @param beforeStatus
	 * @param afterStatus
	 */
	public void changeStatusByBatch(long jobId, byte jobType, byte beforeStatus, byte afterStatus) {
		if(jobType==0){
			//応募案件
			subscriberRepository.changeSubscriberStatusBatchByStatus(jobId, beforeStatus, afterStatus);
		}
		else if(jobType==1){
			//指名案件
			List<OfferShallow> offerList = offerShallowRepository.updateOfferStatus(jobId);
			if(!offerList.isEmpty()){
				for(OfferShallow offer : offerList){

					//変更前のフィルタリング
					if(beforeStatus == (byte)6 && offer.getStatus() == (byte)6){
						//未判定
					} else if(beforeStatus == (byte)2 && (offer.getStatus() == (byte)2 || offer.getStatus() == (byte)3 || offer.getStatus() == (byte)4)) {
						//不合格
					} else if(beforeStatus == (byte)7 && offer.getStatus() == (byte)7) {
						//検討中
					} else if(beforeStatus == (byte)8 && (offer.getStatus() == (byte)8 || offer.getStatus() == (byte)10)) {
						//合格
					} else {
						//更新しない
						continue;
					}

					if(afterStatus == (byte)8 && offer.getSettlementStatus() >= (byte)1){
						offer.setStatus((byte)10);
					} else {
						offer.setStatus(afterStatus);
					}
					offerShallowRepository.save(offer);
				}
			}
		}
	}

	public SubscriberDto changeReceiverStatus(final long id, EditSubscriberForm form, final long updateAccountId) {//TODO: No form needed?
		Offer entity = getOffer(id);
		if(form.getSubscriberStatus() == 2){
			entity.setStatus((byte)8);
		}else if(form.getSubscriberStatus() == 3){
			entity.setStatus((byte)7);
		}else if(form.getSubscriberStatus() == 4){
			entity.setStatus((byte)5);
		}

		entity = offerRepository.save(entity);

		return new SubscriberDto(entity);
	}

	/*
     * クライアント: 案件編集
     */
	public JobDto editJob(final EditJobForm form, final Long accountId) {
		Job entity = jobRepository.findById(form.getId()).orElse(null);
		if (entity == null) throw new BCCEntityNotFoundException("Job not found. id : " + form.getId());
		EntityUtil.checkVersion(entity, entity.getVersion());

		//TODO:すでにある画像を削除する
		if("delete".equals(form.getMainImg())){
			if (Objects.nonNull(entity.getMainImg())) {
				fileService.deleteS3FilesWithChildren(awsBucketName, "uploaded/job/" + entity.getId() + "/" + entity.getMainImg());
			}
			form.setImg1(null);
			entity.setImg1(null);
		}
        if("delete".equals(form.getImg1())){
			if (Objects.nonNull(entity.getImg1())) {
				fileService.deleteS3FilesWithChildren(awsBucketName, "uploaded/job/" + entity.getId() + "/" + entity.getImg1());
			}
			form.setImg1(null);
            entity.setImg1(null);
        }
        if("delete".equals(form.getImg2())){
			if (Objects.nonNull(entity.getImg2())) {
				fileService.deleteS3FilesWithChildren(awsBucketName, "uploaded/job/" + entity.getId() + "/" + entity.getImg2());
			}
			form.setImg2(null);
            entity.setImg2(null);
        }
        if("delete".equals(form.getImg3())){
			if (Objects.nonNull(entity.getImg3())) {
				fileService.deleteS3FilesWithChildren(awsBucketName, "uploaded/job/" + entity.getId() + "/" + entity.getImg3());
			}
			form.setImg3(null);
            entity.setImg3(null);
        }

		failAllApplicants(form.getId());
		JobDto dto = form.saveEntity(entity, jobRepository);

		OfferItem item = offerItemRepository.findById(form.getId()).orElse(null);
		if(item != null){
			item.setCopyrightedMatterialLimit(form.getCopyrightedMatterialLimit());
			item.setImageUsageNoLimit(form.getImageUsageNoLimit());
			item.setImageUsageStart(form.getImageUsageStart());
			item.setImageUsageEnd(form.getImageUsageEnd());
			item.setSnsUsage(form.getSnsUsage());
			item.setSnsUrl(form.getSnsUrl());
			item.setSnsPostCount(form.getSnsPostCount());
			item.setSnsPostCondition(form.getSnsPostCondition());
			item.setSnsPostConditionDetail(form.getSnsPostConditionDetail());
			item.setAcceptsSuggestions(form.getAcceptsSuggestions());
			item.setContentionScope(form.getContentionScope());
			item.setCompetitiveExclusionLimit(form.getCompetitiveExclusionLimit());
			item.setContentionStart(form.getContentionStart());
			item.setContentionEnd(form.getContentionEnd());
			item.setInformationRelease(form.getInformationRelease());
			item.setInformationPlace(form.getInformationPlace());
			item.setCopyrightedMatterialPlaceDetail(form.getCopyrightedMatterialPlaceDetail());
		}else {
			//ない場合は新規でレコードを作成
			OfferItem offerItem = new OfferItem(
					form.getId(),
					getJob(form.getId()),
					form.getCopyrightedMatterialLimit(),
					form.getImageUsageNoLimit(),
					form.getImageUsageStart(),
					form.getImageUsageEnd(),
					form.getSnsUsage(),
					form.getSnsUrl(),
					form.getSnsPostCount(),
					form.getSnsPostCondition(),
					form.getSnsPostConditionDetail(),
					form.getAcceptsSuggestions(),
					form.getContentionScope(),
					form.getCompetitiveExclusionLimit(),
					form.getContentionStart(),
					form.getContentionEnd(),
					form.getInformationRelease(),
					form.getInformationPlace(),
					form.getCopyrightedMatterialPlaceDetail(),
					null
			);
			offerItemRepository.save(offerItem);
		}


		return dto;
	}

	/*
     * キャスト以外のユーザー: パスワード再設定
     */
	public boolean resetClientPassword(final long id, final String token, final String newPassword) {
		final User user = userRepository.findById(id).orElse(null);

		if (token.equals(user.getToken())) {
			user.setToken(new BigInteger(130, random).toString(32));
			user.setPassword(passwordEncoder.encode(newPassword));
			userRepository.saveAndFlush(user);

			return true;
		}

		return false;
	}

	/*
     * キャスト: パスワード再設定
     */
	public boolean resetCastPassword(final long id, final String token, final String newPassword) {
		final Model model = modelRepository.findById(id).orElse(null);

		if (token.equals(model.getUser().getToken())) {
			User user = userRepository.findById(id).orElse(null);

			user.setToken(new BigInteger(130, random).toString(32));
			user.setPassword(messagePasswordEncoderConfig.encodePassword(newPassword, model.getSalt()));
			userRepository.saveAndFlush(user);
			return true;
		}

		return false;
	}

	/*
     * キャスト: パスワード変更
     */
	public ModelProfileDto changePassword(final long id, final String newPassword) {
		Model model = getModel(id);
		User user = getUser(model.getUserId());
		user.setPassword(messagePasswordEncoderConfig.encodePassword(newPassword, model.getSalt()));
		userRepository.saveAndFlush(user);
		return new ModelProfileDto(model);
	}

	/*
     * キャスト: ブログURL更新
     */
	public ModelProfileDto updateBlogUrl(final long id, final String blogUrl) {
		Model model = getModel(id);
		model.setBlogUrl(blogUrl);
        model = modelRepository.saveAndFlush(model);
		return new ModelProfileDto(model);
	}

	/*
     * クライアント: 新規登録したアカウントを有効
     */
	public String activateClientAccount(final Long id, final String token) {
		Client entity = clientRepository.findById(id).orElse(null);

		if (entity != null && entity.getUser().getUserStatus() == 0 && entity.getUser().getToken().equals(token)) {
			entity.getUser().setUserStatus((byte) 1);
			clientRepository.save(entity);
			return "client/client/client_registed";
		}else if(entity != null && entity.getUser().getUserStatus() == 1 && entity.getUser().getToken().equals(token)){
			return "redirect:/client/login-form";
		}
		return "error";
	}

	public boolean activateClientAccountSilent(final Long id) {
		Client entity = clientRepository.findById(id).orElse(null);

		if (entity != null && entity.getUser().getUserStatus() == 0) {
			entity.getUser().setUserStatus((byte) 1);
			clientRepository.save(entity);
			return true;
		} else {
			return false;
		}
	}

	public ClientDto getClientDtoById(final Long id) {
		if (id != null) {
			Client entity = clientRepository.findById(id).orElse(null);
			if (entity != null) {
				return new ClientDto(entity);
			}
		}
		return null;
	}

	/*
     * モデル: 仮登録したアカウントを確認
     */
	public String provisionalActivateModelAccount(final Long id, final String token,final Agency agency,final Client client) {
        User entity = userRepository.findById(id).orElse(null);

        if (entity != null && entity.getUserStatus() == 0 && entity.getToken().equals(token)) {
            return "redirect:/cast/public/profile?sent&activated=true";
        }else if(entity != null && entity.getUserStatus() == 1 && entity.getToken().equals(token)){
            return "error";
        }
		return "error";
	}

	public String provisionalActivateModelAccountOIDC(final Long id, final String token,final Agency agency,final Client client, long systemId) {
		User entity = userRepository.findById(id).orElse(null);

		if (entity != null && entity.getUserStatus() == 0 && entity.getToken().equals(token)) {
			return "redirect:/cast/public/profile?sent&activated=true";
		}else if(entity != null && entity.getUserStatus() == 1 && entity.getToken().equals(token)){
			return "error";
		}
		return "error";
	}

	/*
     * モデル: アカウント新規登録：基本情報登録
     */
	public CreateModelBasicForm activateModelAccountBasic(final Long id, final String token, CreateModelBasicForm form) throws ParseException {
		Model entity = modelRepository.findById(id).orElse(null);

        if(form.getTypeId() != null)entity.getUser().setTypeId(form.getTypeId());

        //基本情報をセット
        entity.getUser().setName(form.getNickName());
        entity.setLastName(form.getLastName());
        entity.setFirstName(form.getFirstName());
        entity.setLastNameKana(form.getLastNameKana());
        entity.setFirstNameKana(form.getFirstNameKana());

		entity.setBirthdate(form.getBirthdate());
		entity.setGender(form.getGender());

		entity.setZip(form.getZip());
		entity.setCurrentPrefecturesId(form.getCurrentPrefectureId() == null ? 0 : form.getCurrentPrefectureId());
        entity.setAddress1(form.getAddress1());
        if (form.getAddress2() != null) {
        	entity.setAddress2(form.getAddress2());
        } else {
        	entity.setAddress2(null);
        }

        entity.setPrefectureId(form.getPrefectureId());
        entity.setTel(form.getTel());

		modelRepository.save(entity);

		// 親権者情報が設定されていれば登録
		if(form.getSubProfileForm() != null){
			ModelSubProfile modelSubProfile = new ModelSubProfile(
					form.getId(),
					form.getSubProfileForm().getProtectorName(),
					form.getSubProfileForm().getProtectorAddress(),
					form.getSubProfileForm().getProtectorTel(),
					form.getSubProfileForm().getProtectorEmail());
			modelSubProfileRepository.save(modelSubProfile);
		}

		if(entity.getAgencyCode() != null)form.setAgencyCode(entity.getAgencyCode());
		return form;
	}

	/*
     * モデル: アカウント新規登録：詳細情報登録
     */
	public CreateModelDetailForm activateModelAccount(final Long id, final String token,CreateModelDetailForm form) throws ParseException {
		Model entity = modelRepository.findById(id).orElse(null);

        entity.getUser().setUserStatus((byte) 1);

        entity.setPerformance(form.getPerformance());
        entity.setExperience(form.getExperience());
        entity.setProductionAffiliation(form.isProductionAffiliation());
        entity.setProductionName(form.getProductionName());

        entity.setCatchCopy(form.getCatchCopy());
        entity.setMyAppeal(form.getMyAppeal());
        entity.setOccupation(form.getOccupation());
		if(form.getHeight() != null) entity.setHeight(Short.parseShort(form.getHeight()));

		entity.setBmsImageHash1("/uploaded/model/" + id + "/" + form.getBmsImageHash1());
		entity.setImage2("/uploaded/model/" + id + "/" + form.getImage2());
		if (form.getImage3() != null) {
			entity.setImage3("/uploaded/model/" + id + "/" + form.getImage3());
		} else {
			entity.setImage3(null);
		}
		if(form.getImage4() != null) {
			entity.setImage4("/uploaded/model/" + id + "/" + form.getImage4());
		} else {
			entity.setImage4(null);
		}

		entity.setWishWorkPrefectureId(form.getWishWorkPrefectureId());

		modelRepository.save(entity);

	    form.setEmail(entity.getUser().getEmail());
	    form.setPassword(entity.getUser().getPassword());
	    form.setLastName(entity.getLastName());
	    form.setFirstName(entity.getFirstName());
		return form;
	}

	public CreateModelRegisterForm registerModelAccount(final Long id, final String token,CreateModelRegisterForm form) throws ParseException {
		Model entity = modelRepository.findById(id).orElse(null);

		if(form.getTypeId() != null)entity.getUser().setTypeId(form.getTypeId());

		//基本情報をセット
		entity.getUser().setName(form.getNickName());
		entity.setLastName(form.getLastName());
		entity.setFirstName(form.getFirstName());
		entity.setLastNameKana(form.getLastNameKana());
		entity.setFirstNameKana(form.getFirstNameKana());

		entity.setBirthdate(form.getBirthdate());
		entity.setGender(form.getGender());

		entity.setZip(form.getZip());
		entity.setCurrentPrefecturesId(form.getCurrentPrefectureId() == null ? 0 : form.getCurrentPrefectureId());
		entity.setAddress1(form.getAddress1());
		if (form.getAddress2() != null) {
			entity.setAddress2(form.getAddress2());
		} else {
			entity.setAddress2(null);
		}

		entity.setPrefectureId(form.getPrefectureId());
		entity.setTel(form.getTel());

		modelRepository.save(entity);

		// 親権者情報が設定されていれば登録
		if(form.getSubProfileForm() != null){
			ModelSubProfile modelSubProfile = new ModelSubProfile(
					form.getId(),
					form.getSubProfileForm().getProtectorName(),
					form.getSubProfileForm().getProtectorAddress(),
					form.getSubProfileForm().getProtectorTel(),
					form.getSubProfileForm().getProtectorEmail());
			modelSubProfileRepository.save(modelSubProfile);
		}

		if(entity.getAgencyCode() != null)form.setAgencyCode(entity.getAgencyCode());

		entity.getUser().setUserStatus((byte) 1);

		entity.setPerformance(form.getPerformance());
		entity.setExperience(form.getExperience());
		entity.setProductionAffiliation(form.isProductionAffiliation());
		entity.setProductionName(form.getProductionName());

		entity.setCatchCopy(form.getCatchCopy());
		entity.setMyAppeal(form.getMyAppeal());
		entity.setOccupation(form.getOccupation());
		if(form.getHeight() != null) entity.setHeight(Short.parseShort(form.getHeight()));

		entity.setBmsImageHash1("/uploaded/model/" + id + "/" + form.getBmsImageHash1());
		entity.setImage2("/uploaded/model/" + id + "/" + form.getImage2());
		if (form.getImage3() != null) {
			entity.setImage3("/uploaded/model/" + id + "/" + form.getImage3());
		} else {
			entity.setImage3(null);
		}
		if(form.getImage4() != null) {
			entity.setImage4("/uploaded/model/" + id + "/" + form.getImage4());
		} else {
			entity.setImage4(null);
		}

		entity.setWishWorkPrefectureId(form.getWishWorkPrefectureId());

		modelRepository.save(entity);

		form.setEmail(entity.getUser().getEmail());
		form.setPassword(entity.getUser().getPassword());
		form.setLastName(entity.getLastName());
		form.setFirstName(entity.getFirstName());
		return form;
	}

	/**
	 * 公開フラグをセット
	 * @param id
	 * @param form
	 * @return
	 * @throws ParseException
	 */
	public Model setOpenFlag(final Long id, boolean toOpen) {
		Model entity = modelRepository.findById(id).orElse(null);
		byte openFlag = toOpen ? (byte)1 : (byte)0;
		entity.setIsOpenProfile(openFlag);

		entity = modelRepository.save(entity);

		return entity;
	}

	/*
     * モデル: 新規登録したアカウントを有効
     */
	public CreateModelForm activateModelAccount(final Long id, CreateModelForm form) throws ParseException {
		Model model = modelRepository.findById(id).orElse(null);

		String password = form.getPassword();
		String salt = RandomStringUtils.randomAlphanumeric(40);
		model.getUser().setPassword(messagePasswordEncoderConfig.encodePassword(password,salt));
		model.getUser().setUserStatus((byte) 1);
		model.setSalt(salt);
		modelRepository.save(model);
		form.setEmail(model.getUser().getEmail());
		form.setPassword(password);
		form.setLastName(model.getLastName());
		form.setFirstName(model.getFirstName());
		return form;
	}

	/*
     * モデル: プロフィール編集
     */
	public ModelProfileDto editCast(EditModelProfileForm form) {
		Model entity = modelRepository.findById(form.getId()).orElse(null);
		if (entity == null) throw new BCCEntityNotFoundException("Cast not found. id : " + form.getId());

		EntityUtil.checkVersion(entity.getUser(), form.getVersion());

		if ( form.getPassword() != null && (form.getPassword() != entity.getUser().getPassword())) {
			form.setPassword(messagePasswordEncoderConfig.encodePassword(form.getPassword(),entity.getSalt()));
		}
		entity.setTwitterFollowerCount(form.getTwitterFollowerCount());
		entity.setHasMarriage(form.getHasMarriage());
		entity.setHasChild(form.getHasChild());
		entity.setInstagramFollowerCount(form.getInstagramFollowerCount());
		if(form.getBirthdate() == null)entity.setBirthdate(null);

        ModelProfileDto dto = form.saveEntity(entity, modelRepository, userRepository, form.getId());

        // sns情報更新
        Sns snsEntity = snsRepository.findById(form.getId()).orElse(null);
        if (snsEntity != null) {
        	snsEntity.setYoutubeChannelUrl(form.getYoutubeChannelUrl() != "" ?  form.getYoutubeChannelUrl() : null);
        	snsEntity.setYoutubeChannelRegisteredCount(Optional.ofNullable(form.getYoutubeChannelRegisteredCount()).orElse(null));
        	snsEntity.setTiktokUserId(form.getTiktokUserId() != "" ?  form.getTiktokUserId() : null);
        	snsEntity.setTiktokFollowerCount(Optional.ofNullable(form.getTiktokFollowerCount()).orElse(null));
			snsEntity.setTwitterAccountName(Optional.ofNullable(form.getTwitterName()).orElse(null));
        	snsRepository.save(snsEntity);
        } else {
        	Sns sns = new Sns();
        	sns.setModelId(form.getId());
        	sns.setYoutubeChannelUrl(form.getYoutubeChannelUrl() != "" ?  form.getYoutubeChannelUrl() : null);
        	sns.setYoutubeChannelRegisteredCount(Optional.ofNullable(form.getYoutubeChannelRegisteredCount()).orElse(null));
        	sns.setTiktokUserId(form.getTiktokUserId() != "" ?  form.getTiktokUserId() : null);
        	sns.setTiktokFollowerCount(Optional.ofNullable(form.getTiktokFollowerCount()).orElse(null));
			sns.setTwitterAccountName(Optional.ofNullable(form.getTwitterName()).orElse(null));
        	snsRepository.save(sns);
        }
		dto.setTwitterName(Optional.ofNullable(form.getTwitterName()).orElse(null));
        // Add or update extend website
        List<ExtendWebsite> websites = form.getExtendWebsite();
        List<ExtendWebsite> updatedWebsites = new ArrayList<ExtendWebsite>();
        for (ExtendWebsite website : websites) {
            ExtendWebsite websiteEntity = extendWebsiteRepository.findById(website.getId()).orElse(null);
            if (website.getWebsiteTitle() == null || website.getWebsiteTitle().equals("")) {
                if (websiteEntity == null) {
                    continue;
                }

				extendWebsiteRepository.delete(websiteEntity);
				continue;

            }
            if (websiteEntity != null) {
                websiteEntity.setWebsiteTitle(website.getWebsiteTitle());
                websiteEntity.setUrl(website.getUrl());
                websiteEntity.setFollowerCount(website.getFollowerCount());
                updatedWebsites.add(extendWebsiteRepository.save(websiteEntity));
            } else {
                ExtendWebsite extendWebsite = new ExtendWebsite();
                extendWebsite.setModelId(form.getId());
                extendWebsite.setWebsiteTitle(website.getWebsiteTitle());
                extendWebsite.setUrl(website.getUrl());
                extendWebsite.setFollowerCount(website.getFollowerCount());
                updatedWebsites.add(extendWebsiteRepository.save(extendWebsite));
            }
        }

        dto.setExtendWebsite(updatedWebsites);

        //キャストジャンル更新
        updateCastProfile01(form.getId(), form.getCastGenreIdList());

        Optional<ModelSubProfile> subProfile = modelSubProfileRepository.findById(form.getId());
        if(form.getSubProfileForm() != null && !subProfile.isPresent()){
            ModelSubProfile modelSubProfile = new ModelSubProfile(
                    form.getId(),
                    form.getSubProfileForm().getProtectorName(),
                    form.getSubProfileForm().getProtectorAddress(),
                    form.getSubProfileForm().getProtectorTel(),
                    form.getSubProfileForm().getProtectorEmail());
            modelSubProfileRepository.save(modelSubProfile);
        }else if(form.getSubProfileForm() != null && subProfile.isPresent()){
            subProfile.get().setProtectorName(form.getSubProfileForm().getProtectorName());
            subProfile.get().setProtectorAddress(form.getSubProfileForm().getProtectorAddress());
            subProfile.get().setProtectorTel(form.getSubProfileForm().getProtectorTel());
            subProfile.get().setProtectorEmail(form.getSubProfileForm().getProtectorEmail());

            modelSubProfileRepository.save(subProfile.get());
        }


		return dto;

	}

	/**
	 * Get list extend website of model
	 * @param modelId
	 * @return
	 */
	public List<ExtendWebsite> getExtendWebsites(Long modelId) {
	    return extendWebsiteRepository.findAllWebsiteByModelId(modelId);
	}

	/**
	 * 口座情報
	 */
	public boolean hasBankAccountByProfileCode(String profileCode) {
		Model cast = modelRepository.findOneByProfileCode(profileCode);
		if (cast == null) throw new BCCEntityNotFoundException("Cast not found. profileCode : " + profileCode);

		// 口座情報が設定されているかチェック
		boolean isSet = false;
		BankAccount bankAccount = cast.getBankAccount();
		if (bankAccount != null) {
			isSet = true;
			if (bankAccount.getBankName() == null || bankAccount.getBankName() == "") { isSet = false; }
			if (bankAccount.getBranchName() == null || bankAccount.getBranchName() == "") { isSet = false; }
			if (bankAccount.getAccountNumber() == null || bankAccount.getAccountNumber() == "") { isSet = false; }
			if (bankAccount.getAccountHolderName() == null || bankAccount.getAccountHolderName() == "") { isSet = false; }
		}

        return isSet;
	}

	/**
	 * 口座情報
	 */
	public boolean hasBankAccountById(Long id) {

		// 口座情報が設定されているかチェック
		boolean isSet = false;
		BankAccount bankAccount = bankAccountRepository.findById(id).orElse(null);
		if (bankAccount != null) {
			isSet = true;
			if (bankAccount.getBankName() == null || bankAccount.getBankName() == "") { isSet = false; }
			if (bankAccount.getBranchName() == null || bankAccount.getBranchName() == "") { isSet = false; }
			if (bankAccount.getAccountNumber() == null || bankAccount.getAccountNumber() == "") { isSet = false; }
			if (bankAccount.getAccountHolderName() == null || bankAccount.getAccountHolderName() == "") { isSet = false; }
		}

        return isSet;
	}

	/*
	 * クライアント: パスワード再設定
	 */
	public boolean setPassword(final long clientId, final String newPassword) {
		User entity = getUser(clientId);
		entity.setPassword(passwordEncoder.encode(newPassword));
		userRepository.save(entity);

		return true;
	}

	/**
	 * ユーザーの最終ログイン日時記録の軽量版
	 * @param userId
	 */
	public void updateLastLogin(long userId) {

		Date date = new Date();
		Timestamp now = new Timestamp(date.getTime());

		UserLight loginUser = userLightRepository.findById(userId).orElse(null);
		loginUser.setLastLogin(now);
		loginUser = userLightRepository.saveAndFlush(loginUser);
	}

	/*
	 * 応募者を全員不合格にする
	 */
	public void failAllApplicants(final long jobId) {
		subscriberRepository.failAllApplicants(jobId);
	}

	/**
	 * 事務局: ログインID存在確認
	 *
	 * @param value     検索ログインID
	 * @param excludeId 対象外アカウントID（編集の場合、自分のIDは除外する）
	 * @return 存在有無
	 */
	public boolean checkLoginId(String value, Long excludeId) {
		Optional<User> admin = userRepository.findLoginUser(value);
		return admin.isPresent() && !admin.get().getId().equals(excludeId);

	}

	/*
	 * 代理店一覧、CSV出力
	 */
	public List<Agency> getAllAgencyList() {
		List<Agency> entity = agencyRepository.findAllAgencyList();
		return entity;
	}

	/*
	 * クライアント一覧、CSV出力
	 */
	public List<ClientCsv> getActiveClientCsvList() {
		return clientCsvRepository.activeClientCsvList();
	}

	/*
	 * キャスト一覧、CSV出力
	 */
	public List<ModelCsv> getActiveCastCsvList() {
		return modelCsvRepository.activeCastCsvList();
	}

	/*
	 * オーガナイザー一覧、CSV出力
	 */
	public List<Client> getAllOrganizerList() {
		List<Client> client = clientRepository.findAllOrganizerList();
		return client;
	}

	/**
	 * プロダクション一覧（agency_codeとnameだけ取得）
	 * @return
	 */
	public List<Client> getAllProduction() {
		List<Client> client = clientRepository.findAllProduction();
		return client;
	}

	/**
	 * 所属組織一覧（agency_codeとnameだけ取得）
	 * @return
	 */
	public List<AffiliationDto> getAllAffiliation() {
		return affiliationDtoRepository.findAllAffiliation();
	}

	/*
	 * 指名案件一覧、CSV出力
	 */
	public List<OfferManagementCsv> findAllDesignationJobList(int startPosition) {
		return offerManagementCsvRepository.findByOfferManagementCsv(startPosition);
	}

	/*
	 * 指名案件一覧(案件ごと)、CSV出力
	 */
	public List<ApplicantListCsv> findDesignationJobForJobIdList(long jobId) {
		List<ApplicantListCsv> applicantList = applicantListCsvRepository.getDataForApplicantListCsv(jobId);
		return applicantList;
	}

	/*
	 * 指名案件一覧、CSV全件取得
	 */
	public Integer getAllDesignationOfferCount() {
		return offerManagementCsvRepository.numOfferManagementCsv();
	}

	/*
	 * ジャンルの並び順を取得
	 */
	public List<Genre> findByIdInOrderByOrderAsc(List<Long> ids) {
		return genreRepository.findByIdInOrderByOrderAsc(ids);
	}

	public List<Genretag> findGenretagListByLimit(int min) {
        List<Genretag> genretagList = genretagRepository.findGenretagListByLimit(min);
        return genretagList;
    }

    /**
     * タグ管理CSV出力　ユーザ情報
     */
    public List<UsergenretagCustom> getAllUsergenretagList() {
        List<UsergenretagCustom> usergenretagList = usergenretagCustomRepository.findAllUsergenretagList();
        return usergenretagList;
    }

    /*
     * 募集案件一覧 csv出力
     */
    public List<JobCsv> findByJobList() {
        List<JobCsv> jobList = jobCsvRepository.findByJobList();
        return jobList;
    }

    /*
     * 指名案件一覧 csv出力
     */
    public List<OfferCsv> findByDesignationJobList() {
        List<OfferCsv> offerList = offerCsvRepository.findByOfferList();
        return offerList;
    }

    /*
     * 応募者一覧 csv出力
     */
    public List<SubscriberCsv> FindBySubscriberList() {
        List<SubscriberCsv> subscriberlist = subscriberCsvRepository.findBySubscriberList();
        return subscriberlist;
    }

    /**
     * 評価（募集）csv出力
     */
    public List<ReportCsv> findByEvaluationSubscriber() {
        List<ReportCsv> reportcsv = reportCsvRepository.findByEvaluationSubscriber();
        return reportcsv;
    }

    /**
     * 評価（募集）csv出力
     */
    public List<ReportCsv> findByEvaluationOffer() {
        List<ReportCsv> reportcsv = reportCsvRepository.findByEvaluationOffer();
        return reportcsv;
    }

    // for data portal

	/**
	 * 定期実行CSV出力用キャストリスト
	 */
	public List<RegularCsvCast> getRegularCsvForCast(String start, String end) {
	    List<RegularCsvCast> casts = regularCsvForCastRepository.getRegularCsvCast(start, end);
	    return casts;
	}

	/**
	 * 定期実行CSV出力用クライアントリスト
	 * @return
	 */
	public List<RegularCsvClient> getRegularCsvForClient(String start, String end) {
		List<RegularCsvClient> clients = regularCsvForClientRepository.getRegularCsvClient(start, end);
		return clients;
	}

	/**
	 * 定期実行CSV出力用ジョブリスト
	 * @return
	 */
	public List<RegularCsvJob> getRegularCsvForJob(String start, String end) {
		List<RegularCsvJob> jobs = regularCsvForJobRepository.getRegularCsvJob(start, end);
		return jobs;
	}

	/**
	 * 定期実行CSV出力用オファーリスト
	 * @return
	 */
	public List<RegularCsvOffer> getRegularCsvForOffer(String start, String end) {
		List<RegularCsvOffer> offers = regularCsvForOfferRepository.getRegularCsvOffer(start, end);
		return offers;
	}

	/**
	 * 定期実行CSV出力用登録者リスト
	 * @return
	 */
	public List<RegularCsvSubscriber> getRegularCsvForSubscriber(String start, String end) {
		List<RegularCsvSubscriber> subscribers = regularCsvForSubscriberRepository.getRegularCsvSubscriber(start, end);
		return subscribers;
	}


	/**
	 * 定期実行CSV出力用キャストリスト 論理削除ユーザー含む
	 */
	public List<RegularCsvCastAddRejectUser> getRegularCsvForCastAddRejectUser(String start, String end) {
	    List<RegularCsvCastAddRejectUser> casts = regularCsvForCastAddRejectUserRepository.getRegularCsvCast(start, end);
	    return casts;
	}

	/**
	 * 定期実行CSV出力用クライアントリスト  論理削除ユーザー含む
	 * @return
	 */
	public List<RegularCsvClientAddRejectUser> getRegularCsvForClientAddRejectUser(String start, String end) {
		List<RegularCsvClientAddRejectUser> clients = regularCsvForClientAddRejectUserRepository.getRegularCsvClient(start, end);
		return clients;
	}

// Phase 2 DatabaseService start

	/**
	 * タレント: 新規登録
	 */
	public CastManagementDto addTalent(final CreateCastForm form, final long accountId) {
		//お仕事希望エリアのデフォルト値 [東京(13),愛知(23),大阪(27)]
		String wishWorkPrefectureId = "0,0,0,0,0,0,0,0,0,0,0,0,1,0,0,0,0,0,0,0,0,0,1,0,0,0,1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0";
		if (!StringUtils.isEmpty(form.getWishWorkPrefectureId())) {
			wishWorkPrefectureId = form.getWishWorkPrefectureId();
		}

		Optional<User> mailcheck = userRepository.mailCheck(form.getEmail(), form.getTypeId());
		if (mailcheck.isPresent()) throw new BCCBadRequestException("すでに登録されたメールアドレスです");


		String salt = RandomStringUtils.randomAlphanumeric(40);
		User user = new User(
				form.getName(),
				null,
				messagePasswordEncoderConfig.encodePassword(form.getPassword(),salt),
				form.getEmail(),
				(byte) 2,
				(byte) 1,
				new BigInteger(130, random).toString(32)
		);
		user = userRepository.save(user);

        String profileCode = ProfileCodeCreator.create(user, modelRepository.getModelCount());

		String pathToBase = "/uploaded/model/" + user.getId() + "/";

        String file2 = form.getImage2();
        if(file2 != null) {
            if (file2.equals("delete")) {
                file2 = null;
            } else {
                file2 = pathToBase + file2;
            }
            form.setImage2(file2);
        }

        String file3 = form.getImage3();
        if(file3 != null) {
            if (file3.equals("delete")) {
                file3 = null;
            } else {
                file3 = pathToBase + file3;
            }
            form.setImage3(file3);
        }

        String file4 = form.getImage4();
        if(file4 != null) {
            if (file4.equals("delete")) {
                file4 = null;
            } else {
                file4 = pathToBase + file4;
            }
            form.setImage4(file4);
        }

		Model talent = new Model(
				user.getId(),
				user,
				profileCode != null ? profileCode : "talent" + user.getId(),
				"/uploaded/model/" + user.getId() + "/" + form.getBmsImageHash1(),
				form.getImage2(),
				form.getImage3(),
				form.getImage4(),
				form.getOccupation() == null ? "" : form.getOccupation(),
				form.getBirthdate(),
				form.getCurrentPrefecturesId(),
				form.getHeight(),
				form.getBust(),
				form.getWaist(),
				form.getHip(),
				form.getShoeSize(),
				form.getSpecialSkill(),
				form.getPerformance(),
				form.getMyAppeal(),
				form.getLastName(),
				form.getFirstName(),
				form.getLastNameKana(),
				form.getFirstNameKana(),
				form.getPrefectureId(),
				form.getZip(),
				form.getAddress1(),
				form.getAddress2(),
				form.getTel(),
				form.getGender(),
				form.getProductionAffiliation(),
				form.getProductionName(),
				form.getOccupationDetail(),
				form.getWeight(),
				form.getHasMarriage(),
				form.getHasChild(),
				form.getExperience(),
				salt,
				form.getOrganizerId(),
				form.getAgencyCode(),
				form.getYoutubeUrl(),
				form.getTwitterUrl(),
				form.getInstagramUrl(),
				form.getBlogUrl(),
				form.getTwitterFollowerCount(),
				form.getFacebookFriendCount(),
				form.getInstagramFollowerCount(),
				form.getInstagramAccount(),
				form.getCatchCopy(),
				wishWorkPrefectureId,
				form.getIsOpenProfile(),
				(byte) 2, // 表示優先度。デフォルト2(B)で登録
				form.getCountry()
		);
		talent = modelRepository.save(talent);

		Sns sns = new Sns(
				user.getId(),
				null,
				null,
				form.getTwitterName(),
				form.getYoutubeChannelUrl(),
				form.getYoutubeChannelRegisteredCount(),
				form.getTiktokUserId(),
				form.getTiktokFollowerCount()
		);
		snsRepository.save(sns);

		//キャストジャンル更新
		if (form.getCastGenreList() != null && form.getCastGenreList().size() > 0) {
			updateCastGenreList(form.getCastGenreList(), talent);
		} else {
			//登録画面で設定しなかった場合は、デフォルト値を設定
			CastGenreRelation cgr = new CastGenreRelation(
					user.getId(),
					3L,
					new Timestamp(System.currentTimeMillis())
			);
			cgr = castGenreRelationRepository.save(cgr);
		}

		for (ExtendWebsite extendWebsite : form.getExtendWebsites()) {
			if (extendWebsite.getWebsiteTitle() != null) {
				ExtendWebsite entity = new ExtendWebsite(extendWebsite);
				entity.setModelId(user.getId());
				extendWebsiteRepository.save(entity);
			}
		}

		return new CastManagementDto(talent);
	}


	/**
	 * オーガナイザー: 新規登録
	 */
	public OrganizerDto addOrganizer(final CreateOrganizerForm form) {
		Optional<User> mailcheck = userRepository.mailCheck(form.getEmail(), Constants.Common.AccountType.ORGANIZER_ACCOUNT_ID, PRODUCTION_USER_STATUS);
		if (mailcheck.isPresent()) throw new BCCBadRequestException("すでに登録されたメールアドレスです");

		User user = new User(
				form.getName(),
				form.getKana(),
				passwordEncoder.encode(form.getPassword()),
				form.getEmail(),
				Constants.Common.AccountType.ORGANIZER_ACCOUNT_ID,
				(byte) 1,
				new BigInteger(130, random).toString(32)
		);
		user = userRepository.save(user);

		Client organizer = new Client(
				user.getId(),
				user,
				form.getStaffName(),
				form.getStaffNameKana(),
				form.getTel(),
				form.getFax(),
				form.getZip(),
				form.getPrefectureId(),
				form.getAddress1(),
				form.getAddress2(),
				form.getAgencyCode(),
				true,
				100,
				(byte) 1
		);
		organizer = clientRepository.save(organizer);

		Timestamp timestamp = new Timestamp(new Date().getTime());
		byte paymentType = 2;
		byte accountType = 0;

		ClientSettlement settlement = new ClientSettlement(
				organizer.getUserId(),
				organizer,
				(byte) 1,
				paymentType,
				accountType,
				(byte) 1,
				"signup",
				timestamp,
				timestamp
		);
		clientSettlementRepository.save(settlement);

		return new OrganizerDto(organizer);
	}


	/**
	 * オファー: 新規登録
	 *
	 * @throws ParseException
	 */
	public JobDto addCastOffer(final CreateOfferForm form, final long accountId,List<Long> castId) {

		form.setClientId(accountId);
	    if("delete".equals(form.getImg1())){
	        form.setImg1(null);
	    }
	    if("delete".equals(form.getImg2())){
	        form.setImg2(null);
	    }
	    if("delete".equals(form.getImg3())){
	        form.setImg3(null);
	    }

		JobDto dto = form.saveEntity(jobRepository, accountId);

		OfferItem offerItem = new OfferItem(
				dto.getId(),
				form.getCopyrightedMatterialLimit(),
				form.getImageUsageNoLimit(),
				form.getImageUsageStart(),
				form.getImageUsageEnd(),
				form.getSnsUsage(),
				form.getSnsUrl(),
				form.getSnsPostCount(),
				form.getSnsPostCondition(),
				form.getSnsPostConditionDetail(),
				form.getAcceptsSuggestions(),
				form.getContentionScope(),
				form.getCompetitiveExclusionLimit(),
				form.getContentionStart(),
				form.getContentionEnd(),
				form.getInformationRelease(),
				form.getInformationPlace(),
				form.getCopyrightedMatterialPlaceDetail(),
				null
				);

		offerItemRepository.save(offerItem);

		for(long id : castId){

			OfferCreate offerCreate = new OfferCreate(
					form.getJobName(),
					accountId,
					id,
					(byte) 0,
					null,
					null,
					form.getUrl(),
					form.getWorkPlace(),
					null,
					null,
					form.getWorkStartDatetime(),
					form.getWorkStartDatetime(),
					null,
					null,
					null,
					null,
					form.getAcceptsSuggestions(),
					form.getRecruitmentNotes(),
					form.getNotes(),
					new Date(),
					dto.getId(),
					(byte)0,
					null,
					null,
					null,
					null,
					null,
					null,
					null
					);
			offerCreate = offerCreateRepository.save(offerCreate);
		}

		return dto;

	}

     /**
       * オファー: 新規登録
       *
       * @throws ParseException
     */
    public JobDto addCastOffer(final CreateOfferDraftForm form, final long accountId,List<Long> castId) {

        form.setClientId(accountId);
        if("delete".equals(form.getMainImg())){
            form.setMainImg(null);
        }
        if("delete".equals(form.getImg1())){
            form.setImg1(null);
        }
        if("delete".equals(form.getImg2())){
            form.setImg2(null);
        }
        if("delete".equals(form.getImg3())){
            form.setImg3(null);
        }

        // formに登録された値を登録している
        JobDto dto = form.saveEntity(jobSimpleRepository, accountId);

        OfferItem offerItem = new OfferItem(
                dto.getId(),
                form.getCopyrightedMatterialLimit(),
				form.getImageUsageNoLimit(),
				form.getImageUsageStart(),
				form.getImageUsageEnd(),
				form.getSnsUsage(),
				form.getSnsUrl(),
				form.getSnsPostCount(),
				form.getSnsPostCondition(),
				form.getSnsPostConditionDetail(),
				form.getAcceptsSuggestions(),
				form.getContentionScope(),
				form.getCompetitiveExclusionLimit(),
				form.getContentionStart(),
				form.getContentionEnd(),
				form.getInformationRelease(),
				form.getInformationPlace(),
				form.getCopyrightedMatterialPlaceDetail(),
				null
        		);

        offerItemRepository.save(offerItem);

        // オファー毎にofferテーブルに追加
        for(long id : castId){
			OfferCreate offerCreate = new OfferCreate(
					form.getJobName(),
					accountId,
					id,
					(byte) 0,
					null,
					null,
					form.getUrl(),
					form.getWorkPlace(),
					null,
					null,
					form.getWorkStartDatetime(),
					form.getWorkStartDatetime(),
					null,
					null,
					null,
					null,
					form.getAcceptsSuggestions(),
					form.getRecruitmentNotes(),
					form.getNotes(),
					new Date(),
					dto.getId(),
					(byte)0,
					null,
					null,
					null,
					null,
					null,
					null,
					null
					);
			offerCreate = offerCreateRepository.save(offerCreate);

        }

        return dto;

    }


	/**
	 * 事務局/クライアント: タレントページ取得
	 *
	 * @param pageNumber ページ番号 (0開始)
	 * @param pageSize   ページあたりのアイテム数
	 * @return タレントリスト
	 */
	public Page<TalentDto> getTalentsPage(final String searchColumn, String searchValue, String sortColumn, int pageNumber, int pageSize) {
		PageRequest pageRequest = new PageRequest(pageNumber, pageSize);
		if (StringUtils.isEmpty(searchColumn) && StringUtils.isEmpty(sortColumn)) {
			return modelRepository.acctiveTalents(pageRequest).map(TalentDto::new);
		} else {
			return modelRepository.findTalentsByTypeId(SubParseUtil.toByte(searchValue), pageRequest).map(TalentDto::new);
		}
	}

	/**
	 * 事務局: モデルページ取得
	 *
	 * @param pageNumber ページ番号 (0開始)
	 * @param pageSize   ページあたりのアイテム数
	 * @return モデルリスト
	 */
	public Page<ModelDto> getModelsPage(int pageNumber, int pageSize) {
		PageRequest pageRequest = new PageRequest(pageNumber, pageSize);
		return modelRepository.activeModels(pageRequest).map(ModelDto::new);
	}

	/**
     * 事務局: モデルページ取得
     *
     * @param pageNumber ページ番号 (0開始)
     * @param pageSize   ページあたりのアイテム数
     * @return モデルリスト
     */
    public Page<PrivateModelProfileDto> getCastsPage(int pageNumber, int pageSize) {
        PageRequest pageRequest = new PageRequest(pageNumber, pageSize);
        return modelRepository.activeCasts(pageRequest).map(PrivateModelProfileDto::new);
    }

	/**
	 * 事務局: モデル削除(表示対象外)
	 *
	 * @param id モデルID
	 * @return モデル
	 */
	public ModelDto modelReject(final long id) {
		Model model = modelRepository.findById(id).orElse(null);
		model.getUser().setUserStatus((byte) 0);
		model.getUser().setUnsubscribingDate(new Timestamp(System.currentTimeMillis()));
		modelRepository.save(model);
		return new ModelDto(model);
	}

	/**
	 * 事務局: モデル優先順位変更
	 *
	 * @param id モデルID
	 * @return モデル
	 */
	public ModelDto modelPriority(final long id, byte priority) {
		Model model = modelRepository.findById(id).orElse(null);
		model.setPriority(priority);
		modelRepository.save(model);
		return new ModelDto(model);
	}

	/**
	 * 事務局: クライアント削除(表示対象外)
	 *
	 * @param id クライアントID
	 * @return クライアント
	 */
	public ClientDto clientDelete(final long id) {
		Client client = clientRepository.findById(id).orElse(null);
		Date now = new Date();
		SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
		client.getUser().setUserStatus((byte) 2);
		client.getUser().setUnsubscribingDate(new Timestamp(System.currentTimeMillis()));
		client.getUser().setEmail("delete-" + sdf.format(now) + "-" + id + "@bijint.com");
		clientRepository.save(client);
		return new ClientDto(client);
	}

	/**
	 * 事務局: 通知削除(表示対象外)
	 *
	 * @param id 通知ID
	 * @return 通知DTO
	 */
	public NoticeDto noticeDelete(final long id) {
		Notice notice = getNotice(id);
		Date now = new Date();
		notice.setStatus((byte) 0);
		noticeRepository.save(notice);
		return new NoticeDto(notice);
	}

    /**
     * 事務局: 通知編集
     *
     * @param id 通知ID
     * @return 通知DTO
     */
    public NoticeDto noticeEdit(final long id,Byte userType) {
        Notice notice = getNotice(id);
        notice.setTargetUserType(userType);
        noticeRepository.save(notice);
        return new NoticeDto(notice);
    }

	/**
	 * 事務局: オーガナイザーページ取得
	 *
	 * @param pageNumber ページ番号 (0開始)
	 * @param pageSize   ページあたりのアイテム数
	 * @return オーガナイザーリスト
	 */
	public Page<OrganizerDto> getOrganizersPage(String organizerName,String agentCode,String sortColumn
			,String order,int pageNumber, int pageSize) {
		PageRequest pageRequest = new PageRequest(pageNumber, pageSize);
		return clientPagingRepository.findOrganizer(organizerName,agentCode,sortColumn,order,pageRequest).map(OrganizerDto::new);
	}

	/**
	 * 事務局: 全オーガナイザーの件数を取得
	 * @return 件数
	 */
	public int getAllOrganizerCount() {
		return clientRepository.numAllOrganizerCount();
	}

	/**
	 * 事務局: 下書きオファーページ取得
	 *
	 * @param pageNumber ページ番号 (0開始)
	 * @param pageSize   ページあたりのアイテム数
	 * @return オファーリスト
	 */
	public Page<OfferClientDto> getDraftOffersAdminPage(final Byte requestNum,final String clientName,final String kanaClientName
			,final String castName,final String jobId,final String sortColumn,final String order, final int pageNumber, final int pageSize) {
		return offerReportPagingRepository.getAdminDraftOffer(requestNum, clientName, kanaClientName, castName, jobId
				, sortColumn, order, pageNumber, pageSize);
	}

	/**
	 * 事務局: オファーページ取得
	 *
	 * @param pageNumber ページ番号 (0開始)
	 * @param pageSize   ページあたりのアイテム数
	 * @return オファーリスト
	 */
	public Page<OfferClientDto> getOffersAdminPage(final Byte requestNum,final String clientName,final String kanaClientName
			,final String castName,final String jobId,final String jobName,final String sortColumn,final String order, final int pageNumber, final int pageSize) {
		Page<OfferClientDto> page = offerReportPagingRepository.getAdminOffer(requestNum, clientName, kanaClientName, castName, jobId, jobName
				, sortColumn, order, pageNumber, pageSize);
		return getPaidJobIdByOfferClient(page, pageNumber, pageSize);
	}

	/**
	 * 事務局・クライアント: オファーページ取得
	 *
	 * @param pageNumber ページ番号 (0開始)
	 * @param pageSize   ページあたりのアイテム数
	 * @return オファーリスト
	 */
	public Page<OfferDto> getOffersPage(final Long clientId, String searchColumn, String searchValue, String sortColumn, final int pageNumber, final int pageSize, String order) {
		final Map<String, List<String>> sortColumns = new ImmutableMap.Builder<String, List<String>>()
			.put("receiverName", ImmutableList.of("userByReceiverId.name"))
			.build();
		PageRequest pageRequest = new PageRequest(pageNumber, pageSize);
		order =order !=null?order :"desc";
		Direction direction = PageUtil.toDirection(order);
		List<String> sortList = sortColumn == null ? Collections.singletonList("id") : sortColumns.get(sortColumn);

		Page<OfferDto> offers = offerPagingRepository.getPage((root, cb) -> {
			List<Predicate> predicate = new ArrayList<>();
			if (searchValue != null) {
				if("2".equals(searchValue)){
					predicate.add(
							cb.and(
									cb.lessThanOrEqualTo(root.get("status"), (Expression) cb.literal((byte)4)),
									cb.greaterThanOrEqualTo(root.get("status"), (Expression) cb.literal((byte)2))
							));
				}else if("7".equals(searchValue)){
					predicate.add(
							cb.and(
									cb.lessThanOrEqualTo(root.get("status"), (Expression) cb.literal((byte)9)),
									cb.greaterThanOrEqualTo(root.get("status"), (Expression) cb.literal((byte)7))
							));
				}else if("8".equals(searchValue)){
					predicate.add(cb.lessThanOrEqualTo(root.get("status"), (Expression) cb.literal((byte)9)));
				}else if("10".equals(searchValue)){
					predicate.add(cb.equal(root.get("settlementOrder.status"), (Expression) cb.literal((byte)1)));
				}else{
					predicate.add(cb.equal(root.get("status"), SubParseUtil.toByte(searchValue)));
				}
			}
			if (clientId != null){
				predicate.add(cb.equal(root.get("userBySubmitterId.id"), cb.literal(clientId)));
			}
				return ListUtils.isEmpty(predicate) ? null : predicate.stream().reduce(cb::and).get();
			}, sortList, direction, pageRequest).map(OfferDto::new);
			return offers;
		}

	/**
     * 事務局: オファータレントページ取得
     * @param pageNumber ページ番号 (0開始)
     * @param pageSize ページあたりのアイテム数
     * @return オファータレントリスト
     */
    public Page<OfferTalentDto> getTalentOffersPage(int pageNumber, int pageSize) {
        PageRequest pageRequest = new PageRequest(pageNumber, pageSize);
        return offerTalentRepository.findAll(pageRequest).map(OfferTalentDto::new);
    }

	/**
     * 事務局: モデルページ取得(検索)
     * @PathVariable byte currentPrefecturesId
     * @PathVariable int heightMin
     * @PathVariable int heightMax
     * @param pageNumber ページ番号 (0開始)
     * @param pageSize ページあたりのアイテム数
     * @return モデルリスト
     */
    public Page<PrivateModelProfileDto> getModelsPage(AdminCastModelListSearchForm params) {
        PageRequest pageRequest = new PageRequest(params.getPageNumber(), params.getPageSize());
        if(params.getSortColumn() == null && params.getOrder() == null && params.getMinHeight() == 0 && params.getMinHeight() == 0 && !params.getSearchProfileCode() && !params.getSearchAddress() && !params.getSearchNickName() && !params.getSearchLastName() && !params.getSearchFirstName() && !params.getSearchAffiliation() && !params.getSearchSnsUsername() && !params.getSearchTel() && (params.getSearchValue() == null || "".equals(params.getSearchValue())) && (params.getGenderValue() == null || "0".equals(params.getGenderValue())) && (params.getUserStatus() == (byte)1 || params.getUserStatus() == null)){
        	return modelRepository.activeCasts(pageRequest).map(PrivateModelProfileDto::new);
        }else{
			return modelSearchPagingRepository.findModelBySearchFilter(params, pageRequest);
        }
    }

    /**
     * クライアント: キャストジャンル 一覧取得
     */
    public List<TagCastlistDto> getCastgenreListPage() {
        return tagCastlistRepository.findActiveAll().stream().map(TagCastlistDto::new).collect(Collectors.toList());
    }

	/**
	 * キャストジャンル 一覧取得(ポジティブ)
	 */
    public List<TagCastlistDto> getCastgenreByPositiveList() {
        return tagCastlistRepository.findActiveAndPositive().stream().map(TagCastlistDto::new).collect(Collectors.toList());
    }

	/**
	 * クライアント: エージェントコード付きキャスト 一覧取得
	 */
    public List<ModelLimitDto> getModelByAgencyCode(final String agencyCode){
		return modelRepository.findCastByAgencyCode(agencyCode).stream().map(ModelLimitDto::new).collect(Collectors.toList());
	}

    /** クライアント: ログイン前モデルページ取得 */
	public Page<ModelLimitDto> getAttentionModelsPage(ModelSearchParamDto modelSearchParam, String url, String agencyCode, boolean isAlliancePage, String subDomain, Integer showCastOpenProfileFlg) {
		if (Objects.isNull(modelSearchParam.getSortColumn())) {
			modelSearchParam.setSortColumn("priority");
		}
		if (Objects.isNull(modelSearchParam.getOrder())) {
			modelSearchParam.setOrder("desc");
		}
		PageRequest pageRequest = new PageRequest(modelSearchParam.getPageNumber(), modelSearchParam.getPageSize());
		if ("index".equals(url)) {
			Page<ModelLimitDto> models = modelRepository.attentionModels(pageRequest).map(m -> {
				ModelLimitDto ml = new ModelLimitDto(m);
				ProductionLogoDto logo = null;
				if (m.getOrganizerId() != null) {
					logo = findProductionLogoByOrganizerId(m.getOrganizerId());
					if (logo != null) {
						ml.setLogo(logo);
					}
				}
				return ml;
			});
			return models;
		} else {

			switch (modelSearchParam.getSortColumn()) {
				case "name": //あいうえお
					modelSearchParam.setSortColumn("u.name");
					break;
				case "newest": //新着
					modelSearchParam.setSortColumn("u.created");
					break;
				case "appointments": //cc起用回数
					modelSearchParam.setSortColumn("m.appointments");
					break;
				case "twitter": //twitterフォロワー数
					modelSearchParam.setSortColumn("COALESCE(m.twitter_follower_count,0)");
					break;
				case "instagram": //instagramフォロワー数
					modelSearchParam.setSortColumn("COALESCE(m.instagram_follower_count,0)");
					break;
				case "youtube": //youtubeチャンネル登録数
					modelSearchParam.setSortColumn("COALESCE(s.youtube_channel_registered_count,0)");
					break;
				case "tiktok": //tiktokフォロワー数
					modelSearchParam.setSortColumn("COALESCE(s.tiktok_follower_count,0)");
					break;
				case "evaluation":
					modelSearchParam.setSortColumn("m.average_evaluation");
					break;
				case "priority":
					modelSearchParam.setSortColumn("m.priority");
					break;
				case "otherwebsite":
					modelSearchParam.setSortColumn("ew.follower_count");
					break;
			}

			if (agencyCode == null) {
				List<Integer> prefectureIdList = new ArrayList<>();

				if (Objects.nonNull(modelSearchParam.getRegionIdList())) {
					for (int regionId : modelSearchParam.getRegionIdList()) {
						prefectureIdList.addAll(PrefectureHandler.getRegionPrefectureIdList(regionId));
					}
				}

				//絞り込み検索用
				return modelLimitDtoRepository.findByList(modelSearchParam, prefectureIdList, agencyCode, pageRequest, isAlliancePage, subDomain, showCastOpenProfileFlg);
			} else {
				pageRequest = new PageRequest(modelSearchParam.getPageNumber(), modelSearchParam.getPageSize(), new Sort(PageUtil.toDirection(modelSearchParam.getOrder()), modelSearchParam.getSortColumn()));
				//キーワード検索用(agencyCodeあり)
				Page<ModelLimitDto> models = modelRepository.searchCastByFreewordAndAgencyCode(pageRequest, modelSearchParam.getKeyword(), agencyCode).map(m -> {
					ModelLimitDto ml = new ModelLimitDto(m);
					ProductionLogoDto logo = null;
					if (m.getOrganizerId() != null) {
						logo = findProductionLogoByOrganizerId(m.getOrganizerId());
						if (logo != null) {
							ml.setLogo(logo);
						}
					}
					return ml;
				});
				return models;
			}
		}
	}

	/**
	 * Save keywords that users search for
	 * @param searchData searchData object
	 * @return searchData
	 */
	public SearchData saveSearchData(SearchData searchData) {
		SearchData searchData1 = new SearchData();
		if (Objects.nonNull(searchData.getClientId())) {
			searchData1.setSearchData(searchData.getClientId(), searchData.getNameSearch(), searchData.getSearchDatetime());
		} else {
			searchData1.setSearchData(null, searchData.getNameSearch(), searchData.getSearchDatetime());
		}
		return searchDataRepository.save(searchData1);
	}

	public int getPreLoginCastSearchCount(ModelSearchParamDto modelSearchParam,
										  final String agencyCode, boolean isAlliancePage, String subDomain, Integer showCastOpenProfileFlg) {

		List<Integer> prefectureIdList = new ArrayList<>();

		if (Objects.nonNull(modelSearchParam.getRegionIdList())) {
			for (int regionId : modelSearchParam.getRegionIdList()) {
				prefectureIdList.addAll(PrefectureHandler.getRegionPrefectureIdList(regionId));
			}
		}

		// 絞り込み検索用
		return modelLimitDtoRepository.getCount(modelSearchParam, prefectureIdList, agencyCode, isAlliancePage, subDomain, showCastOpenProfileFlg);
	}

    /**
     * クライアント: Castlist情報取得
     */
    public TagCastlistDto getCastlistByUrlCode(String urlCode) {
        return new TagCastlistDto(tagCastlistRepository.findByUrlCode(urlCode));
    }

    /**
     * クライアント: Castlistモデルページ取得
     **/
    public Page<ModelLimitDto> getCastlistModelsPage(final List<Byte> regionIdList,
                                                      final int minAge,
                                                      final int maxAge,
                                                      final int minHeight,
                                                      final int maxHeight,
                                                      final List<String> genderList,
                                                      final String keyword,
                                                      final int pageNumber,
                                                      final int pageSize,
                                                      final String url,
                                                      final Long tagId,
                                                      String order,
                                                      String sortColumn) {

        if(sortColumn == null){
            sortColumn = "priority";
        }
        if(order == null){
            order = "desc";
        }

        PageRequest pageRequest = new PageRequest(pageNumber, pageSize);
        if(keyword == null || keyword.isEmpty()){
            List<Integer> prefectureIdList = new ArrayList<>();

            if(regionIdList != null){
                for(int regionId : regionIdList){
                    prefectureIdList.addAll(PrefectureHandler.getPrefectureIdListByRegionId(regionId));
                }
            }

			switch(sortColumn) {
				case "name": //あいうえお
					sortColumn="u.name";
					break;
				case "newest": //新着
					sortColumn="u.created";
					break;
				case "appointments": //cc起用回数
					sortColumn="m.appointments";
					break;
				case "twitter": //twitterフォロワー数
					sortColumn="COALESCE(m.twitter_follower_count,0)";
					break;
				case "instagram": //instagramフォロワー数
					sortColumn="COALESCE(m.instagram_follower_count,0)";
					break;
	            case "youtube": //youtubeチャンネル登録数
					sortColumn="COALESCE(s.youtube_channel_registered_count,0)";
					break;
	            case "tiktok": //tiktokフォロワー数
					sortColumn="COALESCE(s.tiktok_follower_count,0)";
					break;
				case "evaluation": //評価
					sortColumn="m.average_evaluation";
					break;
				case "priority": //表示優先度（おすすめ順）
					sortColumn="m.priority DESC, COALESCE(m.instagram_follower_count,0)";
					break;
			}
			//絞り込み検索用
            return modelLimitDtoRepository.findByCastlist(minAge, maxAge, minHeight, maxHeight, genderList, prefectureIdList, tagId, order, sortColumn, pageRequest);
        }else{

            switch(sortColumn) {
				case "name": //あいうえお
					sortColumn="user.name";
					break;
				case "newest": //新着
					sortColumn="user.created";
					break;
				case "appointments": //cc起用回数
					sortColumn="appointments";
					break;
				case "twitter": //twitterフォロワー数
					sortColumn="COALESCE(twitterFollowerCount,0)";
					break;
				case "instagram": //instagramフォロワー数
					sortColumn="COALESCE(instagramFollowerCount,0)";
					break;
	            case "youtube": //youtubeチャンネル登録数
					sortColumn="COALESCE(m.sns.youtubeChannelRegisteredCount,0)";
					break;
	            case "tiktok": //tiktokフォロワー数
					sortColumn="COALESCE(m.sns.tiktokFollowerCount,0)";
					break;

				case "evaluation":
					sortColumn="averageEvaluation";
					break;
			}

            pageRequest = new PageRequest(pageNumber, pageSize,  JpaSort.unsafe(Sort.Direction.fromString(order), sortColumn));
            return modelRepository.searchCastByFreewordAndCastlist(pageRequest, keyword, tagId).map(ModelLimitDto::new);
        }
    }

    /**
     * クライアント: オファータレントページ取得
     * @param pageNumber ページ番号 (0開始)
     * @param pageSize ページあたりのアイテム数
     * @return オファータレントリスト
     */
    public Page<OfferTalentDto> getTalentOffersClientPage(final long clientId, int pageNumber, int pageSize, String sortColumn, String order) {
        PageRequest pageRequest = new PageRequest(pageNumber, pageSize);
        return offerTalentRepository.findOfferTalentsBySubmitterId(clientId,pageRequest).map(OfferTalentDto::new);
    }

    public Page<OfferTalentDetailDto> getOfferMessageTalentsClientPage(final long clientId, int pageNumber, int pageSize, String sortColumn, String order) {
        PageRequest pageRequest = new PageRequest(pageNumber, pageSize);
        return offerTalentRepository.findOfferMessageTalentsBySubmitterId(clientId,pageRequest).map(OfferTalentDetailDto::new);
    }

    public Page<OfferTalentDetailDto> getOfferMessageInfluencersClientPage(final long clientId, int pageNumber, int pageSize, String sortColumn, String order) {
        PageRequest pageRequest = new PageRequest(pageNumber, pageSize);
        return offerTalentRepository.findOfferMessageInfluencersBySubmitterId(clientId,pageRequest).map(OfferTalentDetailDto::new);
    }

    /**
     * クライアント: オファーモデルページ取得
     * @param pageNumber ページ番号 (0開始)
     * @param pageSize ページあたりのアイテム数
     * @return オファーモデルリスト
     */
    public Page<OfferModelDto> getModelOffersClientPage(final long clientId, int pageNumber, int pageSize, String sortColumn, String order) {
        PageRequest pageRequest = new PageRequest(pageNumber, pageSize);
        return offerModelRepository.findOfferModelsBySubmitterId(clientId,pageRequest).map(OfferModelDto::new);
    }

    /**
     * モデル: オファーページ取得
     * @param pageNumber ページ番号 (0開始)
     * @param pageSize ページあたりのアイテム数
     * @return オファーリスト
     */
    public Page<OfferDto> getOffersPageForModel(final Long userId, int pageNumber, int pageSize, String searchColumn, String searchValue) {
        PageRequest pageRequest = new PageRequest(pageNumber, pageSize);
        if(StringUtils.isEmpty(searchColumn)){
        	return offerRepository.findViewableOffersForReceiver(userId,pageRequest).map(OfferDto::new);
        }else if("2".equals(searchValue)){
        	return offerRepository.findFailureOffersReceiver(userId,pageRequest).map(OfferDto::new);
        }else if("7".equals(searchValue)){
        	return offerRepository.findReviewOffersReceiver(userId,pageRequest).map(OfferDto::new);
        }else{
        	return offerRepository.findOffersByStatusReceiver(userId,SubParseUtil.toByte(searchValue),pageRequest).map(OfferDto::new);
        }
    }

    /*
	 * クライアント・モデル: オファーメッセージ詳細
	 */
	public List<MessageDto> getOfferMessageExchange(long offerId, byte receiverType) {

		List<MessageDto> messageDtoList = new ArrayList<MessageDto>();
		Offer offer = offerRepository.findById(offerId).orElse(null);

		// 既読フラグ更新
		for (Message message : offer.getMessages()) {
            // クライアントは、自分宛てと、プロダクションからの未読メッセージを既読に更新
            if (receiverType == Constants.Common.AccountType.CLIENT_ACCOUNT_ID && !message.isReadFlg()) {
                if (message.getReceiverType() == receiverType
                        || message.getSenderType() == Constants.Common.AccountType.ORGANIZER_ACCOUNT_ID) {
                    message.setReadFlg(Constants.Message.ReadFlg.READ);
                    message = messageRepository.saveAndFlush(message);
				}
				if ((message.getReceiverType() == Constants.Common.AccountType.ORGANIZER_ACCOUNT_ID
						|| message.getReceiverType() == Constants.Common.AccountType.AGENCY_ACCOUNT_ID)
                        && message.getSenderType() == Constants.Common.AccountType.SUBSCRIBER_ACCOUNT_ID) {
                    message.setReadFlg(Constants.Message.ReadFlg.READ);
                    message = messageRepository.saveAndFlush(message);
				}
            // プロダクションは、自分宛てと、送信者が自分でないキャスト宛ての未読メッセージを既読に更新
            } else if (receiverType == Constants.Common.AccountType.ORGANIZER_ACCOUNT_ID && !message.isReadFlg()) {
                if (message.getReceiverType() == receiverType
                        || (!(message.getSenderType() == receiverType)
                                && (message.getReceiverType() == Constants.Common.AccountType.SUBSCRIBER_ACCOUNT_ID
                                || message.getReceiverType() == Constants.Common.AccountType.TALENT_ACCOUNT_ID
                                || message.getReceiverType() == Constants.Common.AccountType.INFLUENCER_ACCOUNT_ID
                                || message.getReceiverType() == Constants.Common.AccountType.ATHLETE_ACCOUNT_ID
                                || message.getReceiverType() == Constants.Common.AccountType.ARTIST_ACCOUNT_ID))) {
                    message.setReadFlg(Constants.Message.ReadFlg.READ);
                    message = messageRepository.saveAndFlush(message);
                }
            // キャスト(クライアント、プロダクション、事務局以外)は、クライアントまたは事務局からの未読メッセージを既読に更新
            } else if (receiverType != Constants.Common.AccountType.ADMIN_ACCOUNT_ID && !message.isReadFlg()) {
                if (message.getSenderType() == Constants.Common.AccountType.CLIENT_ACCOUNT_ID
                        || (message.getSenderType() == Constants.Common.AccountType.ADMIN_ACCOUNT_ID
                        && !(message.getReceiverType() == Constants.Common.AccountType.CLIENT_ACCOUNT_ID))) {
                    message.setReadFlg(Constants.Message.ReadFlg.READ);
                    message = messageRepository.saveAndFlush(message);
                }
            }

			// キャストの場合は、DisplayFlag = 1のとき非表示
            // クライアントの場合は、DisplayFlag = 2のとき非表示
			if ((message.getDisplayFlag() == 1 && !(receiverType == Constants.Common.AccountType.CLIENT_ACCOUNT_ID || receiverType == Constants.Common.AccountType.ADMIN_ACCOUNT_ID))
			  || message.getDisplayFlag() == 2 && receiverType == Constants.Common.AccountType.CLIENT_ACCOUNT_ID){
			} else {
				MessageDto dto = new MessageDto(message);
				if (message.getIncreaseRemunerationId() != null) {
					IncreaseRemuneration entity = increaseRemunerationRepository.findById(message.getIncreaseRemunerationId()).orElse(null);
					if (entity != null) {
						dto.setAddFee(entity.getAddFee());
						dto.setIncreaseCondition(entity.getIncreaseCondition());
						dto.setCastAcknowledgmentFlag(entity.getCastAcknowledgmentFlag());
						dto.setAdminApprovalFlag(entity.getAdminApprovalFlag());
						dto.setCompleteSettlementFlag(entity.getCompleteSettlementFlag());
						dto.setOfferType(entity.getOfferType());
						dto.setPaymentTiming(entity.getPaymentTiming());
						dto.setIncreaseType(entity.getIncreaseType());
					}
				}
				messageDtoList.add(dto);
			}

		}

		Collections.reverse(messageDtoList);

		return messageDtoList;
	}

	/**
     * オファー取得
     */
    public Offer getOffer(Long id) {
    	Offer entity = offerRepository.findById(id).orElse(null);
		if (entity == null) throw new BCCEntityNotFoundException("Offer not found. id : " + id);
		return entity;
	}

	/**
	 * Get offer by offer id
	 * @param id offer id
	 * @return offer for admin message
	 */
	public OfferForAdminMessage getOfferForAdminMessage(Long id) {
		return offerForAdminMessageRepository.getOfferForAdminMessage(id);
	}

	/**
	 * オファー取得
	 */
	public Offer getOfferDetail(long jobId, long userId) {
		Offer entity = offerRepository.findOfferByJobIdAndModelId(jobId,userId);
		return entity;
	}

    /**
     * 事務局: オーガナイザー削除
     */
    public void  organizerDelete(Long organizerId) {
    	Client client = getClient(organizerId);
    	if(client!=null) {
    		if(client.getUser()!=null) {
    			client.getUser().setUserStatus((byte)2);
				client.getUser().setUnsubscribingDate(new Timestamp(System.currentTimeMillis()));
    			clientRepository.save(client);
    		}
    	}
    }

    /**
     * 事務局: オーガナイザー編集
     */
	public OrganizerDto adminEditOrganizer (final EditOrganizerForm form, final Long accountId) {
		Client entity = clientRepository.findById(form.getId()).orElse(null);
		if (entity == null) throw new BCCEntityNotFoundException("Client not found. id : " + form.getId());

		EntityUtil.checkVersion(entity.getUser(), form.getVersion());

		if (form.getPassword() != entity.getUser().getPassword()) {
			form.setPassword(passwordEncoder.encode(form.getPassword()));
		}

		return form.saveEntity(entity, clientRepository, userRepository, accountId);
	}

	/**
     * 事務局: オファーステータス更新
     */

	public OfferDto changeOfferStatusAdmin(final long id, final byte status, String statusText, Short passLevel, String settlementCompleteAutoMessage) {//TODO: No form needed?
		Offer entity = getOffer(id);
		Job job = entity.getJob();
		long jobId = job.getId();
		entity.setStatus(status);
		entity.setStatusText(statusText);
		entity = offerRepository.save(entity);

		//変数名がupdateOfferStatusだがjobIdに紐付いたオファーデータ取得
		List<Offer> offers = offerRepository.updateOfferStatus(job.getId());
		if((int)status >= 6){
			Timestamp approvalDate = new Timestamp(System.currentTimeMillis());
			job.setApprovalStatus((byte)2);
			job.setPassLevel(passLevel);
			entity.setApprovalDate(approvalDate);
			job.setApprovalDate(approvalDate);
		}else if((int)status == 5){
			if(checkOfferListStatus(offers,(byte)5)) {
				job.setApprovalStatus((byte) 3);
			}
				job.setApprovalNotes(statusText);
		}else{
			if(checkOfferListStatus(offers,(byte)1))job.setApprovalStatus((byte)4);
		}

		jobRepository.save(job);

		// 自動送信メッセージ更新
		this.updateJobSettlementCompleteAutoMessageByAdmin(jobId, settlementCompleteAutoMessage);

		return new OfferDto(entity);
	}

	/**
     * 事務局: オファーステータス更新
     */
	public OfferDto changeOfferStatusAdminDecision(final long id, final byte status) {
		Offer entity = getOffer(id);
		entity.setStatus(status);
		entity = offerRepository.save(entity);
		return new OfferDto(entity);
	}

	/**
     * 事務局: ジョブの自動送信メッセージ更新
     */

	public boolean updateJobSettlementCompleteAutoMessageByAdmin(final long jobId, String settlementCompleteAutoMessage) {//TODO: No form needed?

		OfferItemLight offerItemLight = this.getOfferItemLightByJobId(jobId);
		offerItemLight.setSettlementCompleteAutoMessage(settlementCompleteAutoMessage);
		offerItemLightRepository.save(offerItemLight);

		return true;
	}
	public boolean updateJobSettlementCompleteAutoMessageByAdmin(final long jobId, String settlementCompleteAutoMessage, Byte receiverType) {

		OfferItemLight offerItemLight = this.getOfferItemLightByJobId(jobId);
		offerItemLight.setSettlementCompleteAutoMessage(settlementCompleteAutoMessage);
		offerItemLight.setReceiverType(receiverType);
		offerItemLightRepository.save(offerItemLight);

		return true;
	}

	public void saveAutoMessageOfferByAdmin(List<AutoMessageOffer> autoMessageOffer) {
		autoMessageOfferRepository.saveAll(autoMessageOffer);
	}

	public AutoMessageOffer findAutoMessageOffer(Long offerId, Byte offerStatus) {
		return autoMessageOfferRepository.findByOfferIdAndOfferStatus(offerId, offerStatus);
	}

	private boolean checkOfferListStatus(List<Offer> offers, final byte checkStatusNumber){
		int count = 0;

		for(Offer offer : offers){
			if(offer.getStatus() == checkStatusNumber)count++;
		}

		if(offers.size() == count){
			return true;
		}else{
			return false;
		}
	}

	/**
     * 共通: オファーステータス更新
     */

	public OfferDto changeOfferStatus(final long id, byte status,Long orderId) {//TODO: No form needed?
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
	 * オーガナイザー:キャスト編集
	 * @param form
	 * @param userId
	 * @param accountId
	 * @return
	 */
	public ModelProfileDto editCast(EditCastForm form, final long userId, final long accountId) {
		Model entity = getModel(userId);

		EntityUtil.checkVersion(entity.getUser(), form.getVersion());

		//model更新エラー回避のため、キャストジャンルをコピー後、formをnullにする
		List<Long> castGenreIdList = new ArrayList<Long>(form.getCastGenreList());
        form.setCastGenreList(null);

        //メールアドレスが消去されたらnullを登録
        if (StringUtils.isEmpty(form.getEmail())) {
        	entity.getUser().setEmail(null);
		}

		if (form.getPassword() != null && form.getPassword() != entity.getUser().getPassword()) {
			form.setPassword(messagePasswordEncoderConfig.encodePassword(form.getPassword(),entity.getSalt()));
		}

		// 「生年月日」項目　入力値がNullの場合はNullを登録
		if(form.getBirthdate() == null){
			entity.setBirthdate(null);
		}
		// 「結婚」項目　入力値がNullの場合はNullを登録
		if(form.getHasMarriage() == null){
			entity.setHasMarriage(null);
		}
		// 「こども」項目　入力値がNullの場合はNullを登録
		if(form.getHasChild() == null){
			entity.setHasChild(null);
		}

		// 「性別」項目　入力値がNullの場合はNullを登録
		if(form.getGender() == null){
			entity.setGender(null);
		}

		// 「体重」項目　入力値がNullの場合は0を登録
		if(form.getWeight() == null){
			entity.setWeight((short)0);
		}

        String pathToBase = "/uploaded/model/" + userId + "/";
        String file1 = form.getBmsImageHash1();
        if(file1 != null) {
            if (file1.equals("delete")){
                file1 = null;
            } else {
                file1 = pathToBase + file1;
            }
            form.setBmsImageHash1(file1);
            entity.setBmsImageHash1(file1);
        }

        String file2 = form.getImage2();
        if(file2 != null) {
            if (file2.equals("delete")) {
                file2 = null;
            } else {
                file2 = pathToBase + file2;
            }
            form.setImage2(file2);
            entity.setImage2(file2);
        }

        String file3 = form.getImage3();
        if(file3 != null) {
            if (file3.equals("delete")) {
                file3 = null;
            } else {
                file3 = pathToBase + file3;
            }
            form.setImage3(file3);
            entity.setImage3(file3);
        }

        String file4 = form.getImage4();
        if(file4 != null) {
            if (file4.equals("delete")) {
                file4 = null;
            } else {
                file4 = pathToBase + file4;
            }
            form.setImage4(file4);
            entity.setImage4(file4);
        }

		Sns sns = snsRepository.findById(userId).orElse(null);
		if(sns != null){
			sns.setTwitterAccountName(form.getTwitterName());
			sns.setYoutubeChannelUrl(form.getYoutubeChannelUrl() != "" ?  form.getYoutubeChannelUrl() : null);
			sns.setYoutubeChannelRegisteredCount(Optional.ofNullable(form.getYoutubeChannelRegisteredCount()).orElse(null));
			sns.setTiktokUserId(form.getTiktokUserId() != "" ?  form.getTiktokUserId() : null);
			sns.setTiktokFollowerCount(Optional.ofNullable(form.getTiktokFollowerCount()).orElse(null));
			snsRepository.save(sns);
		}else{
			sns = new Sns(
					userId,
					null,
					null,
					form.getTwitterName(),
					form.getYoutubeChannelUrl() != "" ?  form.getYoutubeChannelUrl() : null,
					Optional.ofNullable(form.getYoutubeChannelRegisteredCount()).orElse(null),
					form.getTiktokUserId() != "" ?  form.getTiktokUserId() : null,
					Optional.ofNullable(form.getTiktokFollowerCount()).orElse(null)
			);
			snsRepository.save(sns);
		}

		entity.setCountry(form.getCountry());

		entity.setInstagramFollowerCount(form.getInstagramFollowerCount());
		entity.setTwitterFollowerCount(form.getTwitterFollowerCount());

		ModelProfileDto dto =  form.saveEntity(entity, modelRepository, userRepository, accountId);

		// キャストジャンル更新
		updateCastProfile01(userId, castGenreIdList);

		return dto;
	}

	public JobDto EditCastOffer(long jobId,final EditOfferForm form, final Long accountId) {
		Job entity = jobRepository.findById(jobId).orElse(null);
		if (entity == null) throw new BCCEntityNotFoundException("Job not found. id : " + jobId);
		EntityUtil.checkVersion(entity, entity.getVersion());

		//TODO:すでにある画像を削除する
        if("delete".equals(form.getImg1())){
            form.setImg1(null);
            entity.setImg1(null);
            fileService.deleteFileInS3(awsBucketName, "uploaded/job/" + entity.getId() + "/" + entity.getImg1());
        }
        if("delete".equals(form.getImg2())){
            form.setImg2(null);
            entity.setImg2(null);
            fileService.deleteFileInS3(awsBucketName, "uploaded/job/" + entity.getId() + "/" + entity.getImg2());
        }
        if("delete".equals(form.getImg3())){
            form.setImg3(null);
            entity.setImg3(null);
            fileService.deleteFileInS3(awsBucketName, "uploaded/job/" + entity.getId() + "/" + entity.getImg3());
        }
		failAllApplicants(jobId);
		JobDto dto = form.saveEntity(entity, jobRepository);

		OfferItem offerItem = entity.getOfferItem();
		if(form.getImageUsageNoLimit() != null){
			offerItem.setImageUsageNoLimit(form.getImageUsageNoLimit());
		}
		if(form.getImageUsageStart() != null){
			offerItem.setImageUsageStart(form.getImageUsageStart());
		}
		if(form.getImageUsageEnd() != null){
			offerItem.setImageUsageEnd(form.getImageUsageEnd());
		}
		if(form.getAcceptsSuggestions() != null){
			offerItem.setAcceptsSuggestions(form.getAcceptsSuggestions());
		}
		if(form.getContentionScope() != null){
			offerItem.setContentionScope(form.getContentionScope());
		}
		if(form.getContentionStart() != null){
			offerItem.setContentionStart(form.getContentionStart());
		}
		if(form.getContentionEnd() != null){
			offerItem.setContentionEnd(form.getContentionEnd());
		}
		if(form.getInformationRelease() != null){
			offerItem.setInformationRelease(form.getInformationRelease());
		}
		if(form.getInformationPlace() != null){
			offerItem.setInformationPlace(form.getInformationPlace());
		}
		if(form.getSnsUsage() != null){
			offerItem.setSnsUsage(form.getSnsUsage());
		}
		if(form.getSnsUrl() != null){
			offerItem.setSnsUrl(form.getSnsUrl());
		}

		offerItemRepository.save(offerItem);


        for(Offer offer : entity.getOffers()){
            offer.setStatus((byte)0);
            offerRepository.save(offer);
        }


		return dto;
	}

	   public JobDto updateDraftOffer(long jobId,final CreateOfferForm form, final Long accountId) {
	        Job entity = jobRepository.findById(jobId).orElse(null);
	        if (entity == null) throw new BCCEntityNotFoundException("Job not found. id : " + jobId);
	        EntityUtil.checkVersion(entity, entity.getVersion());

	        //TODO:すでにある画像を削除する
		   if("delete".equals(form.getMainImg())){
			   if (Objects.nonNull(entity.getMainImg())) {
				   fileService.deleteS3FilesWithChildren(awsBucketName, "uploaded/job/" + entity.getId() + "/" + entity.getMainImg());
			   }
			   form.setMainImg(null);
			   entity.setMainImg(null);
		   }
	        if("delete".equals(form.getImg1())){
				if (Objects.nonNull(entity.getImg1())) {
					fileService.deleteS3FilesWithChildren(awsBucketName, "uploaded/job/" + entity.getId() + "/" + entity.getImg1());
				}
				form.setImg1(null);
	            entity.setImg1(null);
	        }
	        if("delete".equals(form.getImg2())){
				if (Objects.nonNull(entity.getImg2())) {
					fileService.deleteS3FilesWithChildren(awsBucketName, "uploaded/job/" + entity.getId() + "/" + entity.getImg2());
				}
				form.setImg2(null);
	            entity.setImg2(null);
	        }
	        if("delete".equals(form.getImg3())){
				if (Objects.nonNull(entity.getImg3())) {
					fileService.deleteS3FilesWithChildren(awsBucketName, "uploaded/job/" + entity.getId() + "/" + entity.getImg3());
				}
				form.setImg3(null);
	            entity.setImg3(null);
	        }

            List<Offer> offerList = offerRepository.updateOfferStatus(jobId);
			if(!offerList.isEmpty()){
				for(Offer offer : offerList){
					offer.setStatus((byte)0);
					offerRepository.save(offer);

					//change status cast recommend
					if (offer.getRecommendId() != null) {
						//set detail reason and reason sending proposal into null if status == 2
						Integer status = castRecommendRepository.findStatusById(offer.getRecommendId());
						if (status == 2) {
							castRecommendRepository.updateSendingProposal(offer.getRecommendId());
						}

						//update status cast recommend
						castRecommendRepository.updateStatusById(offer.getRecommendId());
					}
				}
			}

	        JobDto dto = form.saveEntity(entity, jobRepository);

	        OfferItem offerItem = entity.getOfferItem();
	        if(form.getImageUsageNoLimit() != null){
	            offerItem.setImageUsageNoLimit(form.getImageUsageNoLimit());
	        }
	        if(form.getImageUsageStart() != null){
	            offerItem.setImageUsageStart(form.getImageUsageStart());
	        }
	        if(form.getImageUsageEnd() != null){
	            offerItem.setImageUsageEnd(form.getImageUsageEnd());
	        }
	        if(form.getAcceptsSuggestions() != null){
	            offerItem.setAcceptsSuggestions(form.getAcceptsSuggestions());
	        }
	        if(form.getContentionScope() != null){
	            offerItem.setContentionScope(form.getContentionScope());
	        }
	        if(form.getContentionStart() != null){
	            offerItem.setContentionStart(form.getContentionStart());
	        }
	        if(form.getContentionEnd() != null){
	            offerItem.setContentionEnd(form.getContentionEnd());
	        }
	        if(form.getInformationRelease() != null){
	            offerItem.setInformationRelease(form.getInformationRelease());
	        }
	        if(form.getInformationPlace() != null){
	            offerItem.setInformationPlace(form.getInformationPlace());
	        }
	        if(form.getSnsUsage() != null){
	            offerItem.setSnsUsage(form.getSnsUsage());
	        }
	        if(form.getSnsUrl() != null){
	            offerItem.setSnsUrl(form.getSnsUrl());
	        }
	        offerItemRepository.save(offerItem);


	        return dto;
	    }

	   public JobDto EditCastOffer(long jobId,final CreateOfferDraftForm form, final Long accountId) {
	        JobSimple entity = jobSimpleRepository.findById(jobId).orElse(null);
	        if (entity == null) throw new BCCEntityNotFoundException("Job not found. id : " + jobId);
	        EntityUtil.checkVersion(entity, entity.getVersion());

	        //TODO:すでにある画像を削除する
	        if("delete".equals(form.getMainImg())){
				if (Objects.nonNull(entity.getMainImg())) {
					fileService.deleteS3FilesWithChildren(awsBucketName, "uploaded/job/" + entity.getId() + "/" + entity.getMainImg());
				}
				form.setMainImg(null);
                entity.setMainImg(null);
            }
	        if("delete".equals(form.getImg1())){
				if (Objects.nonNull(entity.getImg1())) {
					fileService.deleteS3FilesWithChildren(awsBucketName, "uploaded/job/" + entity.getId() + "/" + entity.getImg1());
				}
				form.setImg1(null);
	            entity.setImg1(null);
	        }
	        if("delete".equals(form.getImg2())){
				if (Objects.nonNull(entity.getImg2())) {
					fileService.deleteS3FilesWithChildren(awsBucketName, "uploaded/job/" + entity.getId() + "/" + entity.getImg2());
				}
				form.setImg2(null);
	            entity.setImg2(null);
	        }
	        if("delete".equals(form.getImg3())){
				if (Objects.nonNull(entity.getImg3())) {
					fileService.deleteS3FilesWithChildren(awsBucketName, "uploaded/job/" + entity.getId() + "/" + entity.getImg3());
				}
				form.setImg3(null);
	            entity.setImg3(null);
	        }
		    List<Offer> offerList = offerRepository.updateOfferStatus(jobId);
		   	if(offerList.isEmpty()){
				for(Offer offer : offerList){
					offer.setStatus(null);
					offerRepository.save(offer);
				}
			}
		   JobDto dto = form.saveEntity(entity, jobSimpleRepository);

		   OfferItem offerItem = entity.getOfferItem();
		   if (form.getImageUsageNoLimit() != null) {
			   offerItem.setImageUsageNoLimit(form.getImageUsageNoLimit());
		   }
		   if (form.getImageUsageStart() != null) {
			   offerItem.setImageUsageStart(form.getImageUsageStart());
		   }
		   if (form.getImageUsageEnd() != null) {
			   offerItem.setImageUsageEnd(form.getImageUsageEnd());
		   }
		   if (form.getAcceptsSuggestions() != null) {
			   offerItem.setAcceptsSuggestions(form.getAcceptsSuggestions());
		   }
		   if (form.getContentionScope() != null) {
			   offerItem.setContentionScope(form.getContentionScope());
		   }
		   if (form.getContentionStart() != null) {
			   offerItem.setContentionStart(form.getContentionStart());
		   }
		   if (form.getContentionEnd() != null) {
			   offerItem.setContentionEnd(form.getContentionEnd());
		   }
		   if (form.getInformationRelease() != null) {
			   offerItem.setInformationRelease(form.getInformationRelease());
		   }
		   if (form.getInformationPlace() != null) {
			   offerItem.setInformationPlace(form.getInformationPlace());
		   }
		   if (form.getSnsUsage() != null) {
			   offerItem.setSnsUsage(form.getSnsUsage());
		   }
		   if (form.getSnsUrl() != null) {
			   offerItem.setSnsUrl(form.getSnsUrl());
		   }

		   if (form.getCopyrightedMatterialLimit() != null) {
			   offerItem.setCopyrightedMatterialLimit(form.getCopyrightedMatterialLimit());
		   }

		   if (form.getCopyrightedMatterialPlaceDetail() != null) {
			   offerItem.setCopyrightedMatterialPlaceDetail(form.getCopyrightedMatterialPlaceDetail());
		   }

		   if (form.getCompetitiveExclusionLimit() != null) {
			   offerItem.setCompetitiveExclusionLimit(form.getCompetitiveExclusionLimit());
		   }

		   if (form.getSnsPostCount() != null) {
			   offerItem.setSnsPostCount(form.getSnsPostCount());
		   }

		   if (form.getSnsPostCondition() != null) {
			   offerItem.setSnsPostCondition(form.getSnsPostCondition());
		   }

		   if (form.getSnsPostConditionDetail() != null) {
			   offerItem.setSnsPostConditionDetail(form.getSnsPostConditionDetail());
		   }


		   offerItemRepository.save(offerItem);
		   return dto;
	    }

	public String checkPrefecture(byte prefectureId) {
		String[] prefectureList = {"全国","北海道","青森県","岩手県","宮城県","秋田県","山形県","福島県","茨城県","栃木県","群馬県","埼玉県","千葉県","東京都","神奈川県","新潟県","富山県","石川県","福井県","山梨県","長野県","岐阜県","静岡県","愛知県","三重県","滋賀県","京都府","大阪府","兵庫県","奈良県","和歌山県","鳥取県","島根県","岡山県","広島県","山口県","徳島県","香川県","愛媛県","高知県","福岡県","佐賀県","長崎県","熊本県","大分県","宮崎県","鹿児島県","沖縄県"};

		String prefecture = prefectureList[prefectureId];

		return prefecture;
	}

	public JobsForModelDto getJob (final String profileCode, final long jobId) {
		boolean canApply = jobRepository.canApply(profileCode, jobId);

		if (canApply == false && subscriberRepository.hasApplied(profileCode, jobId) == false) {
			return null;
		}

		JobsForModelDto dto = new JobsForModelDto(getJob(jobId), canApply);

		return dto;
	}

	public Model getTalent(Long talentId) {
		return modelRepository.findById(talentId).orElse(null);
	}

	public List<User> getManagementAdmin() {
	    return userRepository.findManageAdmin();
	}

	public TalentDto getTalentDto(final long talentId) {
		TalentDto dto = new TalentDto(modelRepository.findById(talentId).orElse(null));
		return dto;
	}

	public OfferDto getOfferDto(Long offerId) {
		OfferDto dto = new OfferDto(offerRepository.findById(offerId).orElse(null));
		return dto;
	}

	// created 2016.04.25 - changing status by batch
	/**
     *  応募者一括ステータス変更
     */
    public List<SubscriberForMultipleMessage> findSubscriberBatch(Long jobId, long clientId) {
    	List<SubscriberForMultipleMessage> listSubcriber = subscriberForMultipleMessageRepository.findSubscriberBatch(jobId, clientId);
		return listSubcriber;
	}

	/**
     *  応募者一括ステータス変更(チェックボックス)
     */
    public List<SubscriberForMultipleMessage> findSubscriberSelectBatch(Long jobId, long clientId) {
    	List<SubscriberForMultipleMessage> listSubcriber = subscriberForMultipleMessageRepository.findSubscriberSelectBatch(jobId, clientId);
		return listSubcriber;
	}
	public List<SubscriberForMultipleMessage> findSubscriberSelectBatchList(List<Long> subscriberIdList) {
		return subscriberForMultipleMessageRepository.findSubscriberForMultipleMessagesByIdIn(subscriberIdList);
	}

    /**
     * クライアント: 応募者一括ステータス変更
     */
	public void changeStatusByBatch(Subscriber subscriber, byte updateStatus) {
		subscriberRepository.changeStatusByBatch(subscriber.getId(), updateStatus);
	}

    /**
     * クライアント: 応募者一括ステータス変更
     */
	public void changeStatusForMultipleMessage(SubscriberForMultipleMessage subscriber, byte updateStatus) {
		subscriberRepository.changeStatusByBatch(subscriber.getId(), updateStatus);
	}

	/**
	 * クライアント: 応募者一括メール送信
	 */
	public List<SubscriberForMultipleMessage> findSubscriberBatchToMessage(final long jobId, final List<Long> subscriberIds, final long clientId) {
		return subscriberForMultipleMessageRepository.findSubscriberBatchToMessage(jobId, subscriberIds, clientId);
	}

	/**
     * クライアント: 指名候補者一括メール送信
     */
    public List<OfferForMultipleMessage> findOfferBatchToMessage(final long jobId, final List<Long> offerIds) {
        return offerForMultipleMessageRepository.findOfferBatchToMessage(jobId, offerIds);
	}

    public List<OfferForMultipleMessage> findOfferByOfferIds(final List<Long> offerIds) {
        return offerForMultipleMessageRepository.findOfferByOfferIds(offerIds);
    }

    /**
    * モデル: 応募者のそれそれ件数取得
    */
	public ModelItemsCountDto findNumbersOfModel(final String profileCode, final long userId){

		ModelItemsCount entity = modelItemsCountRepository.findOneBy(userId, profileCode);
		ModelItemsCountDto dto = new ModelItemsCountDto(entity);
		return dto;
	}

	/**
	 * 事務局:ジャンルタグ管理画面
	 */
	public Page<GenretagDto> getGenretags(final String genreTag,final String sortColumn
			,final String sortOrder,final int pageNumber,final int pageSize, final Byte negativeFlag, final Byte status, final Long genreTagId) {
        PageRequest pageRequest = new PageRequest(pageNumber, pageSize);
		return genretagPagingRepository.findGenreTag(genreTag, sortColumn, sortOrder, pageRequest, negativeFlag, status, genreTagId).map(GenretagDto::new);
    }

	/**
	 * 事務局:ジャンルタグ管理画面 タグの総数
	 */
	public int getAllTagCount() {
		return genretagRepository.numAllTagCount();
	}

	/**
	 * 事務局:ジャンルタグ登録
	 */
	public GenretagDto addGenretag(CreateGenretagForm genretag) {
		return genretag.saveEntity(genretagRepository);
	}

    /**
     * 事務局：ジャンルタグ名の編集
     */
    public GenretagDto editGenreTagByName(long id, final CreateGenretagForm form) {
        Genretag entity = genretagRepository.findById(id).orElse(null);
        if (form.getName()!=null) {
            entity.setName(form.getName());
        }
		entity.setUpddate(new Timestamp(new Date().getTime()));
        genretagRepository.save(entity);
        return new GenretagDto(entity);

    }

	/**
	 * 事務局:ジャンルタグ画像登録
	 */
	public GenretagDto setTagImg(long genretagId, final CreateGenretagForm form) {
		Genretag genretag = genretagRepository.findById(genretagId).orElse(null);
		if("delete".equals(form.getMainImg())){
			form.setMainImg(null);
			genretag.setMainImg(null);
		}else if(form.getMainImg() != null){
			genretag.setMainImg(form.getMainImg());
		}

		//最新の表示エリア情報取得
		genretag.setDisplayAreaPublic(form.getDisplayAreaPublic());
		genretag.setDisplayAreaCastManagement(form.getDisplayAreaCastManagement());
		genretag.setDisplayAreaCandidateList(form.getDisplayAreaCandidateList());
		genretag.setDisplayAreaSearch(form.getDisplayAreaSearch());

		//1:ネガティブ 0:ポジティブ null:どちらでもない
		genretag.setNegativeFlag(form.getNegativeFlag());

		// userIdの登録
		genretag.setUserId(form.getUserId());

		genretagRepository.save(genretag);
		return new GenretagDto(genretag);
	}

	/**
	 * 事務局:ジャンルタグステータス変更
	 */
	public GenretagDto changeGenretagStatus(long genretagId, byte status) {
		Genretag genretag = genretagRepository.findById(genretagId).orElse(null);
		genretag.setStatus(status);
		genretagRepository.save(genretag);
		return new GenretagDto(genretag);
	}

	/**
	 * タグ情報削除
	 * 関連テーブル : user_genre_tag, tag_castlist も削除
	 */
	public void deleteGenretag(long genretagId) {
		List<Usergenretag> usergenretagEntityList = usergenretagRepository.findByTagId(genretagId);
		if (!usergenretagEntityList.isEmpty()) {
			usergenretagRepository.deletebyTagIds(usergenretagEntityList.stream().map(entity -> entity.getTagId()).collect(Collectors.toList()));
		}

		List<TagCastlist> tagCastlistEntityList = tagCastlistRepository.findByTagIdList(genretagId);
		if (!tagCastlistEntityList.isEmpty()) {
			tagCastlistRepository.deletebyTagIds(tagCastlistEntityList.stream().map(entity -> entity.getTagId()).collect(Collectors.toList()));
		}

		Genretag genretagEntity = genretagRepository.findById(genretagId).orElse(null);
		genretagRepository.deleteTag(genretagEntity.getId());

	}

	/**
	 * 事務局:ユーザーにジャンルタグを紐づける
	 */
	public boolean UsergenretagConfiguration(UserGenretagForm form ,final long userId) {

		List<Usergenretag> usergenretags = findUsergenretags(form.getUserId());
		List<Usergenretag> saveUserGenreTags = new ArrayList<>();
		//DBに存在しているレコード
		usergenretags.stream().forEach(userTag -> {
		    if(!form.getTagId().stream().anyMatch( tagId -> tagId == userTag.getTagId())){
		        userTag.setStatus((byte)0);
		    }else{
		        userTag.setStatus((byte)1);
		    }
            saveUserGenreTags.add(userTag);
		});

		//DB以外に存在しているレコード
		form.getTagId().stream().forEach(tagId -> {
		    Usergenretag userGenreTag = null;
		    if(!usergenretags.stream().anyMatch( userTag -> userTag.getTagId() == tagId)){
                userGenreTag = new Usergenretag(
                        form.getUserId(),
                        tagId,
                        userId
                        );
                userGenreTag.setStatus((byte)1);
                saveUserGenreTags.add(userGenreTag);
		    }
		});

		User user = userRepository.findById(form.getModel().getUserId()).orElse(null);
		user.setEmail(StringUtils.isEmpty(form.getEmail()) ? null : form.getEmail());
		user.setName(StringUtils.isEmpty(form.getName()) ? null : form.getName());

		userRepository.save(user);

        Model model = form.getModel();
        Model model2 = modelRepository.findById(form.getUserId()).orElse(null);

        //キャストジャンル更新
        updateCastGenreList(form.getCastGenreList(), model2);

        if(form.getAgencyCode() != null){
            model.setAgencyCode(form.getAgencyCode());
        }else{
            model.setAgencyCode(null);
        }
        if(form.getOrganizerId() != null){
            model.setOrganizerId(form.getOrganizerId());
        }else{
            model.setOrganizerId(null);
        }
        if(model.getProductionAffiliation() == null){
            model.setProductionAffiliation(model2.getProductionAffiliation());
        }
        if(model.getBmsImageHash1() == null){
            model.setBmsImageHash1(model2.getBmsImageHash1());
        }else if(model.getBmsImageHash1().equals("delete")){
            model.setBmsImageHash1(null);
        }
        if(model.getImage2() == null){
            model.setImage2(model2.getImage2());
        }else if(model.getImage2().equals("delete")){
            model.setImage2(null);
        }
        if(model.getImage3() == null){
            model.setImage3(model2.getImage3());
        }else if(model.getImage3().equals("delete")){
            model.setImage3(null);
        }
        if(model.getImage4() == null){
            model.setImage4(model2.getImage4());
        }else if(model.getImage4().equals("delete")){
            model.setImage4(null);
        }
        model.setSalt(model2.getSalt());
        // model.setOrganizerId(model2.getOrganizerId());
        model.setGenre(model2.getGenre());
        model.setReach(model2.getReach());
        model.setRoots(model2.getRoots());
        model.setProfile(model2.getProfile());
        model.setPrice(model2.getPrice());
        model.setMynumber(model2.getMynumber());
		model.setMailMagazine(model2.getMailMagazine());
		modelRepository.save(model);

		Sns sns = snsRepository.findById(model2.getUserId()).orElse(null);
		if (sns != null) {
			sns.setTwitterAccountName(form.getTwitterName());
			sns.setYoutubeChannelUrl(form.getYoutubeChannelUrl() != "" ?  form.getYoutubeChannelUrl() : null);
			sns.setYoutubeChannelRegisteredCount(Optional.ofNullable(form.getYoutubeChannelRegisteredCount()).orElse(null));
			sns.setTiktokUserId(form.getTiktokUserId() != "" ?  form.getTiktokUserId() : null);
			sns.setTiktokFollowerCount(Optional.ofNullable(form.getTiktokFollowerCount()).orElse(null));
			snsRepository.save(sns);
		} else {
			sns = new Sns(model2.getUserId(), null, null, form.getTwitterName(),
					form.getYoutubeChannelUrl() != "" ?  form.getYoutubeChannelUrl() : null,
					Optional.ofNullable(form.getYoutubeChannelRegisteredCount()).orElse(null),
					form.getTiktokUserId() != "" ?  form.getTiktokUserId() : null,
					Optional.ofNullable(form.getTiktokFollowerCount()).orElse(null));
			snsRepository.save(sns);
		}

		usergenretagRepository.saveAll(saveUserGenreTags);
		return true;
	}

	public List<Usergenretag> findUsergenretags(final long userId){
		return usergenretagRepository.findByUserId(userId);
	}

	public List<GenreTagForListDto> getGenretagList(String rool) {
		if("HOME".equals(rool)){
			return genretagRepository.ExceptingPrefectureTags().stream().map(GenreTagForListDto::new).collect(Collectors.toList());
		}else if("MODEL".equals(rool)){
			return genretagRepository.tagsForModel().stream().map(GenreTagForListDto::new).collect(Collectors.toList());
		}else if("INFLUENCER".equals(rool)){
			return genretagRepository.tagsForInflfuencer().stream().map(GenreTagForListDto::new).collect(Collectors.toList());
		}else if("TALENT".equals(rool)){
			return genretagRepository.tagsForTalent().stream().map(GenreTagForListDto::new).collect(Collectors.toList());
		}else if("PREFECTURE".equals(rool)){
			return genretagRepository.getPrefectureTags().stream().map(GenreTagForListDto::new).collect(Collectors.toList());
		}else{
			return genretagRepository.acctiveTags().stream().map(GenreTagForListDto::new).collect(Collectors.toList());
		}
	}


    /**
	 * 事務局: 決済一覧取得
	 */
	public Page<SettlementOrderAdminDto> getSettlementOrdersPage(
			final int pageNumber,
			final int pageSize,
			final Integer settlementType,
			final Integer paymentType,
			final String clientName,
			final String kanaClientName,
			final String jobCode,
			final String castName,
			final String sortColumn,
			final String sortOrder,
			final String jobName,
			final String orderId,
			final String profileCode,
			final Integer startAmount,
			final Integer endAmount,
			final String startDate,
			final String endDate,
			final Byte cancelType
			) {

		String tmpJobid = null;
		if (jobCode != null && !jobCode.trim().isEmpty()){
			tmpJobid = getJobId(jobCode);
		}

		return settlementOrderDtoRepository.findByList(pageNumber, pageSize, settlementType, paymentType, clientName, kanaClientName, tmpJobid, castName, sortColumn, sortOrder, jobName, orderId, profileCode, startAmount, endAmount, startDate, endDate, cancelType);
	}

	/**
	 * 事務局: クライアント完了報告一覧取得
	 */
	public Page<ClientReportSearchDto> getClientReportPage(
			final int pageNumber,
			final int pageSize,
			final boolean jobName,
			final boolean jobId,
			final boolean clientId,
			final String searchValue,
			final String sortColumn,
			String order
	){
		PageRequest pageRequest = new PageRequest(pageNumber, pageSize);
		return clientReportSearchPagingRepotory.findBySearchFilter(
				jobName,
				jobId,
				clientId,
				searchValue,
				pageRequest,
				sortColumn,
				order
		);
	}

	/**
	 * 事務局: クライアント完了報告CSV取得
	 */
	public List<ClientReportSearchDto> getClientReportList(){
		return clientReportSearchPagingRepotory.findByList();
	}

	/**
	 * 事務局: クライアント完了報告モーダル一覧取得
	 */
	public List<ClientReportDto> getClientReports(final long jobId){
        JobType job = jobTypeRepository.findById(jobId).orElse(null);
		if(job.getJobType() == (byte)1){
			return reportRepository.findByJobIdOffer(jobId).stream().map(ClientReportDto::new).collect(Collectors.toList());
		}else{
			return reportRepository.findByJobIdSubscriber(jobId).stream().map(ClientReportDto::new).collect(Collectors.toList());
		}
	}

    /**
    * クライアント: 決済履歴の取得
    */
    public Page<SettlementClientOrderDto> getClientSettlementOrdersPage(
            final int pageNumber,
            final int pageSize,
            final Integer settlementType,
            final Integer settlementStatus,
            final Long userId,
            final Byte status,
            final Byte accountType,
            final String sortColumn,
            final String sortOrder
    		){
    	PageRequest pageRequest = new PageRequest(pageNumber, pageSize);
    	return settlementClientOrderPagingRepository.findSettlementClientOrderFilter(
    			settlementType,
    			settlementStatus,
    			userId,
    			status,
    			accountType,
    			sortColumn,
    			sortOrder,
    			pageRequest
    			);
    }

    /**
     * Get map job id and status report complete.
     *
     * @param settlementClientOrderDtoList
     * @return map job id and status report complete
     */
    public Map<Long, Boolean> getCompleteStatusMap(List<SettlementClientOrderDto> settlementClientOrderDtoList) {
    	if (Objects.isNull(settlementClientOrderDtoList) || settlementClientOrderDtoList.isEmpty()){
    		return new HashMap<>();
    	}
    	//get list job id for subscriber
    	List<Long> jobIdListForSubscriber =
    		settlementClientOrderDtoList.stream().filter(dto -> dto.getJob().getJobType() == Constants.Job.Jobtype.SUBSCRIBE)
    			.map(e -> e.getJob().getId())
    			.collect(Collectors.toList());
    	//get list job id for offer
    	List<Long> jobIdListForOffer =
    		settlementClientOrderDtoList.stream().filter(dto -> dto.getJob().getJobType() == Constants.Job.Jobtype.OFFER)
    			.map(e -> e.getJob().getId())
    			.collect(Collectors.toList());
    	return settlementClientOrderPagingRepository.findSettlementCompleteStatus(jobIdListForSubscriber, jobIdListForOffer);
    }

    /*
     * クライアント:決済履歴各件数取得
     */
    public ClientSettlementCountDto getSettlementCounts(final long clientId) {
        Integer countAll = settlementOrderRepository.countAll(clientId);
        Integer countPreOperation = settlementOrderRepository.countPreOperation(clientId);
        Integer countEvaluationBefore = settlementOrderRepository.countEvaluationBefore(clientId);
        Integer countEnd = settlementOrderRepository.countEnd(clientId);

        ClientSettlementCountDto countDto = new ClientSettlementCountDto(
            countAll == null ? 0 : countAll.intValue(),
            countPreOperation == null ? 0 : countPreOperation.intValue(),
            countEvaluationBefore == null ? 0 : countEvaluationBefore.intValue(),
            countEnd == null ? 0 : countEnd.intValue()
        );
        return countDto;
    }

    /**
    * 決済情報取得
    */
    public SettlementOrderDto getSettlementOrder(
            final long id
            ){
        return new SettlementOrderDto(settlementOrderRepository.findById(id).orElse(null));
    }

    public Integer getSubscriberStatusCount(final long jobId,
                                            final List<Byte> statuses,
                                            final List<Byte> settlementStatuses) {
        if(ListUtils.isEmpty(settlementStatuses)){
            return subscriberRepository.countByJobIdAndSubscriberStatusIn(jobId, statuses);
        }else{
            return subscriberRepository.countByJobIdAndSubscriberStatusInAndSettlementStatusIn(jobId, statuses, settlementStatuses);
        }
    }

    public Integer getOfferStatusCount(final long jobId,
            final List<Byte> statuses) {
        return offerRepository.countByJobIdAndStatusIn(jobId, statuses);
    }

    public int getSubscriberCount(final long jobId){
        Job job = jobRepository.findById(jobId).orElse(null);
        if(job.getJobType() == 0){
            return job.getSubscribers().size();
        }else{
            return job.getOffers().size();
        }
    }

	public String csvFormatChange(Object o){
		String columnWord = String.valueOf(o);
		String result = "\"" + columnWord.replaceAll("\"","\"\"") + "\"";
		return result;
	}

	public Optional<User> mailcheck(String email){
		Optional<User> mailcheck = userRepository.mailCheck(email, Constants.Common.AccountType.CLIENT_ACCOUNT_ID);
		return mailcheck;
	}

	public Optional<User> modelmailcheck(String email){
		Optional<User> mailcheck = userRepository.mailCheck(email, (byte) 2);
		return mailcheck;
	}

	//uploadされた画像ファイルのパス
	public String uploadImageUrl(final String domainName, final String directory, final String id, final String image){
		if(image != null){
			return "https://" + domainName + "/csv/uploaded/" + directory + "/" + BigIntObfuscator.obfuscate(Integer.parseInt(id)) + "/" + image;
		} else {
			return "";
		}
	}

	public String getProfileImageUrl(final String domainName, final String image) {
    	if (Objects.isNull(image)) {
    		return "";
		}
    	return "https://" + domainName + image;
	}

	/*
	 * 完了報告登録
	 */
    public ReportDto createReport(CreateReportForm form,final String profileCode) {
    	if(form.getJobId() != null){
    		Job job = getJob(BigIntObfuscator.deobfuscate(form.getJobId()));
			if(job.getJobType() == (byte)0){
				form.setSubscriber(subscriberRepository.findBySameSubscribersCheck(BigIntObfuscator.deobfuscate(form.getJobId()),profileCode));
			}else{
				form.setOffer(offerRepository.findBySameOffersCheck(BigIntObfuscator.deobfuscate(form.getJobId()),profileCode));
			}
		}
		return form.saveEntity(reportRepository);
    }

    public Page<NoticeForEndUserDto> getAllNoticesForCasts(final byte userTypes, final int pageNumber, final int pageSize, final byte currentPrefecturesId) {
        PageRequest pageRequest = new PageRequest(pageNumber, pageSize);
        int i = 0;
        int substringPosition = 0;
        if(currentPrefecturesId != 0){
            i = currentPrefecturesId - 1;
            substringPosition = PrefectureHandler.locAr[i] + 1;
        }
        if(currentPrefecturesId != 0)i = currentPrefecturesId - 1;
        return noticeRepository.findActiveAllNoticesForCast(substringPosition, pageRequest).map(NoticeForEndUserDto::new);
    }

    public Page<NoticeForEndUserDto> getNomalNoticesForCasts(final byte userTypes, final int pageNumber, final int pageSize, final byte currentPrefecturesId) {
        PageRequest pageRequest = new PageRequest(pageNumber, pageSize);
        int i = 0;
        int substringPosition = 0;
        if(currentPrefecturesId != 0){
            i = currentPrefecturesId - 1;
            substringPosition = PrefectureHandler.locAr[i] + 1;
        }
        if(currentPrefecturesId != 0)i = currentPrefecturesId - 1;
        return noticeRepository.findActiveNomalNoticesForCast(substringPosition, pageRequest).map(NoticeForEndUserDto::new);
    }

    public Notice getNotice(long id) {
		Notice entity = noticeRepository.findById(id).orElse(null);
		if (entity == null) throw new BCCEntityNotFoundException("Notice not found. id : " + id);
		return entity;
    }

	public NoticeForEndUserDto getNoticeForModel(byte currentPrefecturesId) {
		int i = 0;
		int substringPosition = 0;
		if(currentPrefecturesId != 0){
			i = currentPrefecturesId - 1;
			substringPosition = PrefectureHandler.locAr[i] + 1;
		}
		Optional<Notice> entity = noticeRepository.findActiveNoticeForCast(substringPosition);
		if(entity.isPresent()){
			return new NoticeForEndUserDto(entity.get());
		}else {
			return null;
		}

	}

    public List<JobDto> getJobListByClientTop(long clientId) {
        List<Job> jobList = jobRepository.getListByClientTop(clientId);
        List<JobDto> dtoList = new ArrayList<JobDto>();
        for (Job job : jobList) {
        	JobDto jobDto = new JobDto(job);
        	//APIの不具合のため、JobからJobDtoを生成した場合はsubscriberNumberの件数を取得しなおす
        	if (jobDto.getJobType() == (byte)0) {
        		jobDto.setSubscriberNumber(subscriberRepository.countByJobId(jobDto.getId()));
        	} else {
        		jobDto.setSubscriberNumber(offerRepository.countByJobId(jobDto.getId()));
        	}
        	jobDto.setCastRecommendNumber(castRecommendRepository.countCastRecommendByJobId(jobDto.getId()));
            dtoList.add(jobDto);
        }
        return dtoList;
    }

    public List<NoticeForEndUserDto> getClientNoticeList(){
        List<NoticeForEndUserDto> notices = noticeRepository.findActiveNoticesList().stream().map(NoticeForEndUserDto::new).collect(Collectors.toList());;
        return notices;
    }

    public List<NoticeForEndUserDto> getClientImportantNoticeList(){
        List<NoticeForEndUserDto> notices = noticeRepository.findActiveImportantNoticesList().stream().map(NoticeForEndUserDto::new).collect(Collectors.toList());;
        return notices;
    }

    public List<NoticeForEndUserDto> getNoticeForClient(){
        List<NoticeForEndUserDto> notices = noticeRepository.findAllActiveNoticesForClient().stream().map(NoticeForEndUserDto::new).collect(Collectors.toList());;
        return notices;
	}

    public List<NoticeForEndUserDto> getImportantNoticeForClient(){
        List<NoticeForEndUserDto> notices = noticeRepository.findAllActiveImportantNoticesForClient().stream().map(NoticeForEndUserDto::new).collect(Collectors.toList());;
        return notices;
    }

	/**
	 * 指定IDのお知らせを取得
	 *
	 * @param id
	 * @return
	 */
	public NoticeForEndUserDto getNotificationById(long id) {
		NoticeForEndUserDto notification = new NoticeForEndUserDto(noticeRepository.findActiveNotificationById(id));
		return notification;
	}

    public List<ModelLimitDto> getCastList(String castType){
        List<Model> casts;
        if(castType.equals("model")) {
            casts = modelRepository.attentionModels();
        }else if(castType.equals("talent")) {
            casts = modelRepository.attentionTalents();
        }else {
            casts = modelRepository.attentionInfluencers();
        }
        List<ModelLimitDto> castList = new ArrayList<>();
        for(Model model : casts){
            castList.add(new ModelLimitDto(model));
        }
        return castList;
    }

	public List<RegionDto> getPrefctureCount(String profileCode, Long userId) {
		List<RegionDto> list = new ArrayList<RegionDto>();
		for(int i = 0;i < 7;i++){
			List<Integer> regionList = new ArrayList<Integer>();
			int[] array = Constants.Job.getPrefectureIdList(i);
			for (int j = 0; j < array.length; j++) {
				regionList.add(new Integer(array[j]));
			}
			RegionDto region = new RegionDto(i,Constants.Job.REGION[i],jobSearchPagingRepository.numJobsByRegion(profileCode,userId,regionList));
			list.add(region);
		}
		return list;
	}

    public ModelProfileDto updateProfileImage(final SaveProfileImageForm form, final long userId) {
    	Model entity = modelRepository.findById(userId).orElse(null);
		if (entity == null) throw new BCCEntityNotFoundException("Model not found. id : " + userId);

		if(form.getBmsImageHash1() != null && form.getBmsImageHash1().indexOf("/uploaded/model/" + userId + "/") == -1 && form.getBmsImageHash1().indexOf("http://img.bijinand.co.jp") == -1){
			form.setBmsImageHash1("/uploaded/model/" + userId + "/" + form.getBmsImageHash1());
		}
		if(form.getImage2() != null && form.getImage2().indexOf("/uploaded/model/" + userId + "/") == -1 && form.getImage2().indexOf("http://img.bijinand.co.jp") == -1){
			form.setImage2("/uploaded/model/" + userId + "/" + form.getImage2());
		}
		if(form.getImage3() != null && form.getImage3().indexOf("/uploaded/model/" + userId + "/") == -1 && form.getImage3().indexOf("http://img.bijinand.co.jp") == -1){
            if ((form.getImage3()).indexOf("delete")>=0) {
				form.setImage3("");
			} else if (!(form.getImage3()).isEmpty() && (form.getImage3()).indexOf("delete")<0){
                form.setImage3("/uploaded/model/" + userId + "/" + form.getImage3());
			}
		}else if (form.getImage3() == null) {
            form.setImage3("");
        }
        if(form.getImage4() != null && form.getImage4().indexOf("/uploaded/model/" + userId + "/") == -1 && form.getImage4().indexOf("http://img.bijinand.co.jp") == -1){
            if ((form.getImage4()).indexOf("delete")>=0) {
            	form.setImage4("");
			} else if (!(form.getImage4()).isEmpty() && (form.getImage4()).indexOf("delete")<0){
                form.setImage4("/uploaded/model/" + userId + "/" + form.getImage4());
            }
        }else if (form.getImage4() == null) {
            form.setImage4("");
		}

		return form.saveEntity(entity,modelRepository);
    }

	/**
	 * 全ユーザー: 退会申請
	 *
	 * @param id ユーザーID
	 * @return boolean
	 */
	public UserDto userDelete(final long id) {
		User user = userRepository.findById(id).orElse(null);
		if (user == null) throw new BCCEntityNotFoundException("User not found. id : " + id);
		Date now = new Date();
		SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
		user.setUserStatus((byte) 2);
		user.setEmail("delete-" + sdf.format(now) + "-" + id + "@bijint.com");
		user.setUnsubscribingDate(new Timestamp(System.currentTimeMillis()));
		user = userRepository.save(user);
		return new UserDto(user);
	}

	/**
	 * 全ユーザー: 削除
	 *
	 * @param id ユーザーID
	 * @return boolean
	 */
	public UserLight deleteUserByUserId(final long id) {
		UserLight user = userLightRepository.findById(id).orElse(null);
		if (user == null) throw new BCCEntityNotFoundException("User not found. id : " + id);
		Date now = new Date();
		user.setUserStatus((byte) 2);
		user.setEmail(null);
		user = userLightRepository.save(user);
		return user;
	}

	/**
     *	モデルのメールアドレスを更新
	 *
	 *  @param id ユーザーID
	 *  @param email メールアドレス
	 *  @return ModelProfileDto
	 *
	 */
	public ModelProfileDto changeModelEmail(final Long id,final String email) {
		User user=userRepository.findByUser(email);
    	if(user!=null) {
    		throw new BCCOverlapException("Already exists email address. email : " + email);
    	}
    	Model model = modelRepository.findById(id).orElse(null);
    	model.getUser().setEmail(email);
    	return new ModelProfileDto(modelRepository.save(model));
	}

	/**
     *	モデルのYoutube URLを更新
	 *
	 *  @param id ユーザーID
	 *  @param youtubeUrl YouTube　URL　
	 *  @return ModelProfileDto
	 *
	 */
	public ModelProfileDto changeMovieUrl(final Long id,final String youtubeUrl) {
		Model model=modelRepository.findById(id).orElse(null);
		model.setYoutubeUrl(youtubeUrl);
		return new ModelProfileDto(modelRepository.save(model));
	}

	/**
     *	クライアントのお気に入り一覧を取得
	 *
	 *  @param clientId クライアントID
	 *  @param pageNumber ページ番号
	 *  @param pageSize ページサイズ
	 *  @param sortColumn ソート対象列
	 *  @param direction ソート順
	 *  @return Page<SearchBijinModelDto>
	 *
	 */
	public Page<SearchBijinModelDto> getModelLikeList(final Long clientId,final int pageNumber, final int pageSize,
			String sortColumn,String direction) {
		sortColumn=sortColumn != null ? sortColumn : "newest";
		direction=direction != null ? direction : "desc";
		switch(sortColumn) {
			case "name": //あいうえお
				sortColumn="model.user.name";
				break;
			case "newest": //新着
				sortColumn="upddate";
				break;
			case "rating": //評価
				sortColumn="model.averageEvaluation";
				break;
			case "appointments": //cc起用回数
				sortColumn="model.appointments";
				break;
			case "follower": //フォロワー数
				sortColumn="COALESCE(model.facebookFriendCount,0) + COALESCE(model.twitterFollowerCount,0)"
						+ " + COALESCE(model.instagramFollowerCount,0)";
				break;
			case "response": //平均応答時間
				sortColumn="model.averageResponseTime";
				break;
		}
		Direction to_direction = PageUtil.toDirection(direction);
		Pageable pagerequest=new PageRequest(pageNumber,pageSize,to_direction,sortColumn);
		Page<ModelLike>	model_like = modelLikeRepository.findActiveAllModelLikesByClientId(pagerequest,clientId);
        List<SearchBijinModelDto> modelResources = new ArrayList<>();
    	if(model_like!=null && model_like.hasContent()
    			&& model_like.getContent().size()>0){
            for (ModelLike model : model_like.getContent()) {
				ProductionLogoDto logo = null;
				if (model.getModel().getOrganizerId() != null) {
					logo = findProductionLogoByOrganizerId(model.getModel().getOrganizerId());
				}

            	modelResources.add(new SearchBijinModelDto(new ModelDto(model.getModel()),null,null,
            			Optional.ofNullable(model.getModel().getSns()).map(sns -> sns.getYoutubeChannelUrl()).orElse(null),
            			Optional.ofNullable(model.getModel().getSns()).map(sns -> sns.getYoutubeChannelRegisteredCount()).orElse(null),
            			Optional.ofNullable(model.getModel().getSns()).map(sns -> sns.getTiktokUserId()).orElse(null),
						Optional.ofNullable(model.getModel().getSns()).map(sns -> sns.getTiktokFollowerCount()).orElse(null),
						logo,
						getExtendWebsites(model.getModelId()),
						model.getModel().getCountry()));
            }
    	}
		return new PageImpl<SearchBijinModelDto>(modelResources,pagerequest,model_like.getTotalElements());
	}

	/**
     *	クライアントのお気に入りを更新
	 *
	 *  @param clientId クライアントID
	 *  @param modelIds モデルID配列
	 *  @param status ステータス
	 *  @return Page<ModelLikeDto>
	 *
	 */
	public Page<ModelLikeDto> changeModelLikeStatus(final long clientId,final long[] modelIds
				,final byte status) {
		List<ModelLikeDto> dto_list=new ArrayList<>();
		if(modelIds!=null && modelIds.length>0) {
	        for (long modelId: modelIds) {
	        	List<ModelLike> ml_list=modelLikeRepository.findModelLikeByClientIdAndModelId(clientId,modelId);
	        	ModelLike ml=null;
	        	if(ml_list.size()==0) {		//お気に入りに存在しないときは追加
	        		ml = new ModelLike(
	        				modelId,
	        				clientId,
	        				clientId,
	        				status,
	        				new Timestamp(System.currentTimeMillis())
	        				);
	        	} else {
	        		ml=ml_list.get(0);
        			ml.setStatus(status);
	        		ml.setUpddate(new Timestamp(System.currentTimeMillis()));
	        	}
	        	if(ml!=null) {
	        		dto_list.add(new ModelLikeDto(modelLikeRepository.save(ml)));
	        	}
			}
		}
		Pageable pagerequest=new PageRequest(0,20);
		return new PageImpl<ModelLikeDto>(dto_list,pagerequest,dto_list.size());
	}

	/**
     *	クライアントの対象キャストのお気に入りステータス反転
	 *
	 *  @param clientId クライアントID
	 *  @param modelId モデルID配列
	 *  @return true/false
	 *
	 */
	public Byte reverseModelLikeStatus(final long clientId,final long modelId) {
		List<ModelLike> ml_list=modelLikeRepository.findModelLikeByClientIdAndModelId(clientId,modelId);
		byte status = 0;
		ModelLike ml=null;
		if(ml_list.size()==0) {		//お気に入りに存在しないときは追加
			ml = new ModelLike(
					modelId,
					clientId,
					clientId,
					(byte)1,
					new Timestamp(System.currentTimeMillis())
					);
					modelLikeRepository.save(ml);
		} else {
			ml=ml_list.get(0);
			if(ml.getStatus() == (byte)0){
				status = (byte)1;
			}else{
				status = (byte)0;
			}
			ml.setStatus(status);
			ml.setUpddate(new Timestamp(System.currentTimeMillis()));
		}
		// 保存
		if(ml!=null) modelLikeRepository.saveAndFlush(ml);

		return status;
	}

	public List<ModelLike> getLikesByClientIdAndModelId(final long clientId, final long modelId) {
		return modelLikeRepository.findModelLikeByClientIdAndModelId(clientId, modelId);
	}

	/**
     *	クライアント完了報告一覧取得
	 *
	 *  @param settlementOrderId 決済ID
	 *  @param pageNumber ページ番号
	 *  @param pageSize ページサイズ
	 *  @param status 抽出条件
	 *  @return PageImpl<SettlementReportDto>
	 *
	 */
    public Page<SettlementReportDto> getJobReportList(final long settlementOrderId,final int pageNumber
    		,final int pageSize,final byte status) {
    	SettlementOrder order=settlementOrderRepository.findById(settlementOrderId).orElse(null);
    	if(order==null) {
    		throw new BCCEntityNotFoundException("SettlementOrder not found. id : " + settlementOrderId);
    	}
    	long allItemCount=0;
    	List<SettlementReportDto> reportResources = new ArrayList<>();
    	Pageable pagerequest=new PageRequest(pageNumber,pageSize,PageUtil.toDirection("desc"),"id");
    	if(order.getJob().getJobType()==0) {	//0:応募案件
    		long absenceCount=subscriberRepository.numAbsence(settlementOrderId);
    		long allCastCount=subscriberRepository.numSubscriberByJobId(settlementOrderId);
    		Page<Subscriber> subscriberPage=subscriberPagingRepository.getSettlementCast(settlementOrderId,status,pageNumber,pageSize);
    		allItemCount=subscriberPage.getTotalElements();
    		boolean isComplete= subscriberRepository.numEvaluationCast(settlementOrderId)==allCastCount ? true : false;
    		if(subscriberPage.hasContent()) {
                for (Subscriber subscriber : subscriberPage.getContent()) {
                	reportResources.add(new SettlementReportDto(subscriber,allCastCount,absenceCount,isComplete));
                }
    		}
    	} else {						//1:指名オファー
    		long absenceCount=offerRepository.numAbsence(settlementOrderId);
    		long allCastCount=offerRepository.numOfferByJobId(settlementOrderId);
    		Page<Offer> offerPage=offerReportPagingRepository.getSettlementCast(settlementOrderId,status,pageNumber,pageSize);
    		allItemCount=offerPage.getTotalElements();
			boolean isComplete= offerRepository.numEvaluationCast(settlementOrderId)==allCastCount ? true : false;
			if(offerPage.hasContent()) {
				for (Offer offer : offerPage.getContent()) {
					reportResources.add(new SettlementReportDto(offer,allCastCount,absenceCount,isComplete));
				}
			}
    	}
    	return new PageImpl<SettlementReportDto>(reportResources,pagerequest,allItemCount);
    }

    /**
     *  オファー管理 クライアント完了報告一覧取得
     *
     *  @param jobId 案件ID
     *  @return List<SettlementReportDto>
     *
     */
    public List<SettlementReportDto> getJobReportListByJob(final long jobId, final byte jobType, final byte status) {
        List<SettlementReportDto> reportResources = new ArrayList<>();
        long allItemCount = 0L;
        long absenceCount = 0L;
        long allCastCount = 0L;
        boolean isComplete = false;
        if(jobType == (byte)0) {    //0:応募案件
            List<Subscriber> subscriberList = subscriberRepository.findByJobIdForReport(jobId);
            allItemCount = subscriberList.size();
            for (Subscriber subscriber : subscriberList) {
                SettlementReportDto dto = new SettlementReportDto(subscriber,allCastCount,absenceCount,isComplete);
                if (status != (byte)0) {
                    if (dto.getStatus() != null && status == dto.getStatus()) {
                        reportResources.add(dto);
                    }
                } else {
                    reportResources.add(dto);
                }
            }
        } else {                               //1:指名オファー
            List<Offer> offerList = offerRepository.findSettledOffersByJobId(jobId);
            allItemCount = offerList.size();
            for (Offer offer : offerList) {
                SettlementReportDto dto = new SettlementReportDto(offer,allCastCount,absenceCount,isComplete);
                if (status != (byte)0) {
                    if (dto.getStatus() != null && status == dto.getStatus()) {
                        reportResources.add(dto);
                    }
                } else {
                    reportResources.add(dto);
                }
            }
        }
        return reportResources;
    }

	/**
     *	決済報告のステータス変更
	 *
     *  @param jobId 案件ID
     *  @param modelIds モデルID一覧
     *  @param evaluation 評価一覧
     *  @param status ステータス一覧
	 *  @return List<ReportDto>
	 *
	 */
	public List<ReportDto> changeSettlementStatus(final long jobId,final long[] modelIds
			,final Byte[] evaluation,final Byte[] status, final long settlementOrderId) {
		List<ReportDto> dto_list=new ArrayList<>();
    	Job jobOne=jobRepository.findById(jobId).orElse(null);
    	if(jobOne==null) {
    		throw new BCCEntityNotFoundException("Job not found. id : " + jobId);
    	}
    	byte jobType=jobOne.getJobType();
		if(modelIds.length>0) {
			int index=0;
	        for (long modelId : modelIds) {
	        	if(evaluation[index]!=null || status[index]==2) {
		    		Report clientReport=SaveClientReport(jobType,jobId,modelId,evaluation[index],status[index],null,false);
		        	dto_list.add(new ReportDto(clientReport));
		        	if (evaluation[index] != null) {
						saveAverageEvaluation(modelId);
					}
	        	}
	        	index++;
			}
	        long castCount=0;
	        long evaluationCastCount=0;
        	if(jobType==0) {	//0:応募案件
        		castCount=subscriberRepository.numSubscriberBySettlementOrderJobId(jobId);
        		evaluationCastCount=subscriberRepository.numEvaluationCastBySettlementOrderJobId(jobId);
        	} else {			//1:指名オファー
        		castCount=offerRepository.numOfferBySettlementOrderJobId(jobId);
        		evaluationCastCount=offerRepository.numEvaluationCastBySettlementOrderJobId(jobId);
        	}
        	if(castCount>0 && castCount==evaluationCastCount) {
        		jobOne.setReportFlag((byte)1);
        		jobRepository.save(jobOne);
        	}
		}
		return dto_list;
	}

	/**
     *	完了報告評価更新
	 *
     *  @param jobId 案件ID
     *  @param modelId モデルID
     *  @param　comment　
	 *  @return ReportDto
	 */
	public ReportDto changeClientEvaluation(final long jobId,final long modelId
			,final String[] comments) {
    	Job jobOne=jobRepository.findById(jobId).orElse(null);
    	if(jobOne==null) {
    		throw new BCCEntityNotFoundException("Job not found. id : " + jobId);
    	}
		String clientComment=null;
		StringBuilder sb = new StringBuilder();
		if(comments!=null) {
			for (String str : comments) {
			    if (sb.length() > 0) {
			        sb.append(",");
			    }
			    sb.append(str);
			}
			clientComment=sb.toString();
		}
		return new ReportDto(SaveClientReport(jobOne.getJobType(),jobId,modelId,null,null,clientComment,true));
	}

	private Report SaveClientReport(final byte jobType,final long jobId,final long modelId
			,final Byte evaluation,final Byte status,final String clientComment
			,final boolean isCommentForm) {
    	List<Report> reportList=null;
    	Subscriber subscriber=null;
    	Offer offer=null;
    	if(jobType==0) {	//0:応募案件
    		subscriber=subscriberRepository.findSubscriberByJobIdAndModelId(jobId,modelId);
    		if(subscriber==null) {
        		throw new BCCEntityNotFoundException("ModelId not found. id : " + modelId);
    		}
    		reportList=subscriber.getReport();
    	} else {			//1:指名オファー
    		offer=offerRepository.findOfferByJobIdAndModelId(jobId,modelId);
    		if(offer==null) {
        		throw new BCCEntityNotFoundException("ModelId not found. id : " + modelId);
    		}
    		reportList=offer.getReport();
    	}
    	Report clientReport=null;
    	if(reportList.size()>0) {
    		for(Report report : reportList){
    			if(report.getReporterType()==1){
    				clientReport = report;
    				break;
    			}
    		}
    	}
    	if(clientReport==null) {
    		clientReport=new Report(offer
    								,subscriber
    								,status
    								,clientComment
    								,null
    								,evaluation
    								,new Timestamp(System.currentTimeMillis())
    								,(byte)1);
    	} else {
    		if(isCommentForm) {
    			clientReport.setReview(clientComment);
    		} else {
        		clientReport.setEvaluation(evaluation);
        		clientReport.setStatus(status);
    		}
    	}
    	Report result=reportRepository.save(clientReport);
    	if(result==null) {
    		throw new BCCEntityNotFoundException("Report not found. id : " + clientReport.getId());
    	}
    	return result;
	}

	/**
     *	完了報告評価取得
	 *
     *  @param id 完了報告ID
	 *  @return SettlementReportDto
	 */
	public SettlementReportDto getSettlementReportDto(final long jobId,final long modelId) {
    	Job jobOne=jobRepository.findById(jobId).orElse(null);
    	if(jobOne==null) {
    		throw new BCCEntityNotFoundException("Job not found. id : " + jobId);
    	}
    	SettlementReportDto dto=null;
    	if(jobOne.getJobType()==0) {	//0:応募案件
    		Subscriber subscriber=subscriberRepository.findSubscriberByJobIdAndModelId(jobId,modelId);
    		if(subscriber==null) {
        		throw new BCCEntityNotFoundException("ModelId not found. id : " + modelId);
    		}
    		dto=new SettlementReportDto(subscriber,0,0,null);
    	} else {			//1:指名オファー
    		Offer offer=offerRepository.findOfferByJobIdAndModelId(jobId,modelId);
    		if(offer==null) {
        		throw new BCCEntityNotFoundException("ModelId not found. id : " + modelId);
    		}
    		dto=new SettlementReportDto(offer,0,0,null);
    	}
    	return dto;
	}

    /**
     * 平均応答時間の単位を変換する
     * @param response 平均応答時間
     * @return 単位変換した平均返答時間
     */
    public String convertResponseTime(Double response){
    	String time = "";
    	Double surplus;
    	if(response >= 86400){
    		surplus = response % 86400;
    		time = time + ((int)(response / 86400)) + "日" + convertResponseTime(surplus);
    	}else if(response >= 3600){
    		surplus = response % 3600;
    		time = time + ((int)(response / 3600)) + "時間" + convertResponseTime(surplus);
    	}else if(response >= 60){
    		surplus = response % 60;
    		time = time + ((int)(response / 60)) + "分" + convertResponseTime(surplus);
    	}else{
    		BigDecimal bd = new BigDecimal(response);
        	BigDecimal bd1 = bd.setScale(0, BigDecimal.ROUND_HALF_UP);
    		time = bd1.toString() + "秒";
    	}
    	return time;
    }
    /**
     * 関連する全応募案件の平均返答時間を求める
     * @param list 応募案件のリスト
     * @return 平均返答時間
     */
    public double getResponseTimebySubscriber(List<Subscriber> list){
    	double response = 0;
    	int jobCount = 0;

    	for(int i = 0;i < list.size();i++){
    		response = response + calcResponseTime(list.get(i));
    		jobCount++;
    	}

    	return jobCount == 0 ? 0 : response / jobCount;

    }

    /**
     * 関連する全指名オファーの平均返答時間を求める
     * @param list 指名オファーのリスト
     * @return 平均返答時間
     */
    public double getResponseTimebyOffer(List<Offer> list){
    	double response = 0;
    	int jobCount = 0;

    	for(int i = 0;i < list.size();i++){
    		response = response + calcResponseTime(list.get(i));
    		jobCount++;
    	}

    	return jobCount == 0 ? 0 : response / jobCount;

    }

    /**
     * 1応募案件の平均返答時間を求める
     * @param job 応募案件のエンティティ
     * @return 平均返答時間
     */
    public double calcResponseTime(Subscriber job){
    	double response = 0;
    	int count = 0;
    	byte responseType = 0;
    	byte senderType = 0;
    	for(int i = job.getMessages().size()-1;i >= 1;i--){
    		responseType = job.getMessages().get(i).getReceiverType();
    		senderType= job.getMessages().get(i-1).getReceiverType();
    		if(responseType == 1&&senderType == 2){
    			response = response + differenceDays(job.getMessages().get(i).getSenderDatetime(),job.getMessages().get(i-1).getSenderDatetime());
    			count++;
    		}
    	}
    	return count == 0 ? 0 : response / count;
    }

    /**
     * 1指名オファーの平均返答時間を求める
     * @param job 指名オファーのエンティティ
     * @return 平均返答時間
     */
    public double calcResponseTime(Offer job){
    	double response = 0;
    	int count = 0;
    	byte responseType = 0;
    	byte senderType = 0;
    	for(int i = job.getMessages().size()-1;i >= 1;i--){
    		responseType = job.getMessages().get(i).getReceiverType();
    		senderType= job.getMessages().get(i-1).getReceiverType();
    		if(responseType == 1&&senderType == 2){
    			response = response + differenceDays(job.getMessages().get(i).getSenderDatetime(),job.getMessages().get(i-1).getSenderDatetime());
    			count++;
    		}
    	}
    	return count == 0 ? 0 : response / count;
    }

    /**
     * 2つの時間の差（秒）を求める。
     * @param strDate1 日付文字列 yyyy/MM/dd
     * @param strDate2 日付文字列 yyyy/MM/dd
     * @return 2つの時間の差（秒）
     * @throws ParseException 日付フォーマットが不正な場合
     */
    public double differenceDays(String strDate1,String strDate2)
        throws ParseException {
        Date date1 = DateFormat.getDateInstance().parse(strDate1);
        Date date2 = DateFormat.getDateInstance().parse(strDate2);
        return differenceDays(date1,date2);
    }

    /**
     * 2つの時間の差（秒）を求める
     * @param date1 日付 java.util.Date
     * @param date2 日付 java.util.Date
     * @return 2つの時間の差（秒）
     */
    public double differenceDays(Date date1,Date date2) {
        double datetime1 = date1.getTime();
        double datetime2 = date2.getTime();
        double one_date_time = 1000;
        double diffDays = (datetime1 - datetime2) / one_date_time;
        return (double)diffDays;
    }

    /**
     * 平均応答時間を登録
     * 案件ごとに、クライアントのメッセージに対してキャストがはじめて応答したメッセージの応答時間から、平均応答時間を算出する。
     * @param userId
     * @return boolean
     */
	public boolean saveResponseTime(final long userId, final byte jobType, final long id, final long messageId){

		Model model = getModel(userId);
    	double result = 0;
		//単位を「分」にする
		final int time = 60;

		long responeTime = 0L;
		long countJobResponse = 1L;
		//すでに平均応答時間が設定されている場合は、合計時間を算出
		if(model.getAverageResponseTime() != null){
			long subscriberIdCount = 0L;
			long offerIdCount = 0L;
			//募集オファーidごとのメッセージ件数を取得
            List<Long> subscriberIdCounts = messageRepository.countSendMessagePerSubscriber(userId);
            //指名オファーidごとのメッセージ件数を取得
			List<Long> offerIdCounts = messageRepository.countSendMessagePerOffer(userId);
			if(subscriberIdCounts != null){
				subscriberIdCount = subscriberIdCounts.size();
            }
			if(offerIdCounts != null){
				offerIdCount = offerIdCounts.size();
			}

			countJobResponse = subscriberIdCount + offerIdCount;

			//いままでの合計応答時間を算出
			responeTime = model.getAverageResponseTime() * (subscriberIdCount + offerIdCount - 1);
		}

		//クライアントからの最初のメッセージへの返答にかかった時間で計算(そうでない場合は計算に含めない)
		if(jobType == (byte)0){
			Optional<Message> clientMessage = messageRepository.findFirstClientMessage(id);
			if(clientMessage.isPresent()){
				Optional<Message> modelFirstResponseMessage = messageRepository.findModelFirstResponseMessage(clientMessage.get().getId(), clientMessage.get().getSenderId(), id);

				//最初にクライアントから送信されたメッセージにキャストが返答したメッセージがあれば
				if(modelFirstResponseMessage.isPresent()){

					//最初にクライアントから送信されたメッセージにキャストが返答したメッセージが今回送信したメッセージであれば
					if(modelFirstResponseMessage.get().getId() == messageId){

						//今回の応答時間(時間)を切り上げ
						double thisTimeResponseTime = Math.ceil(differenceDays(modelFirstResponseMessage.get().getSenderDatetime(),clientMessage.get().getSenderDatetime()) / time);
						updateAverageResponseTime(model, (int)((responeTime + Integer.valueOf((int)thisTimeResponseTime)) / countJobResponse));
					}
				}
			}
		}else{
			Optional<Message> clientMessage = messageRepository.findFirstClientMessageForOffer(userId,id);
			if(clientMessage.isPresent()){
				Optional<Message> modelFirstResponseMessage = messageRepository.findModelFirstResponseMessageForOffer(clientMessage.get().getId(), clientMessage.get().getSenderId(), id);

				//最初にクライアントから送信されたメッセージにキャストが返答したメッセージがあれば
				if(modelFirstResponseMessage.isPresent()){

					//最初にクライアントから送信されたメッセージにキャストが返答したメッセージが今回送信したメッセージであれば
					if(modelFirstResponseMessage.get().getId() == messageId){
						//今回の応答時間(時間)を切り上げ
						double thisTimeResponseTime = Math.ceil(differenceDays(modelFirstResponseMessage.get().getSenderDatetime(),clientMessage.get().getSenderDatetime()) / time);
						updateAverageResponseTime(model, (int)((responeTime + Integer.valueOf((int)thisTimeResponseTime)) / countJobResponse));
					}
				}
			}
		}

		return true;
	}

	/*
	 * 平均応答時間を登録
	 */
	Model updateAverageResponseTime(Model model, int averageResponseTime){
		//result(時間)でDBに保存
		model.setAverageResponseTime(averageResponseTime);
		return modelRepository.save(model);
	}

    /**
     * 平均評価を登録
     * @param modelId
     * @return boolean
     */
	public boolean saveAverageEvaluation(long modelId){
		Model model = modelRepository.getOne(modelId);
		model.setAverageEvaluation(reportRepository.countAverageEvaluation(modelId));
		modelRepository.save(model);
		return true;
	}


    public List<ModelSimple> getCastCsvReference() {
        return modelSimpleRepository.findModels();
    }


    //モデル: 通報登録
	public ModelViolationReportDto saveViolation(ViolationForm form, final long id) {
		Report report = getReport(id);

		report.setViolationType(form.getViolationType());
		report.setViolationDetail(form.getViolationDetail());

		report = reportRepository.save(report);

		return new ModelViolationReportDto(report);
	}

	//管理キャスト件数を取得
	public int getManagementCastCount(final Long organizerId, final String agencyCode){
		if(organizerId != null){
			return modelRepository.numOrganizerCastCount(organizerId);
		}else{
			return modelRepository.numAgentCastCount(agencyCode);
		}
	}

	//Adminキャスト件数を取得
    public int getActiveCastCount(){
        return modelRepository.numActiveCastCount();
    }

	/**
	 * ステータスが有効でプロフィールを公開しているキャストの人数を取得
	 *
	 * @return user.user_statu = 1 and model.is_open_profile = 1 の総数
	 */
	public int getActivePublicCastNum() {
		return modelRepository.numActivePublicCast();
	}

    /**
     * 管理クライアント一覧を取得
     * @param agentId
     * @return Page<ClientDto>
     */
	public Page<ClientDto> getAgencyInClientList(final long agentId,final int pageNumber,final int pageSize
			,final String companyName,final String kanaCompanyName,final String sortColumn,String sortOrder) {
    	PageRequest pageRequest = new PageRequest(pageNumber, pageSize);
		Page<Client> result=clientPagingRepository.findClientFromAgency(agentId, companyName, kanaCompanyName, sortColumn
				, sortOrder, pageRequest);
        List<ClientDto> clientList = new ArrayList<>();
    	if(result.hasContent()
    			&& result.getContent().size()>0){
            for (Client client : result.getContent()) {
            	clientList.add(new ClientDto(client));
            }
    	}
		return new PageImpl<ClientDto>(clientList,pageRequest,result.getTotalElements());
	}

	/**
	 * LINEアクセストークンを保存
	 * @param accessToken
	 * @param userId
	 */
    public void saveLineAccessToken(final String accessToken, final long userId) {
    	Model model = modelRepository.findById(userId).orElse(null);
		Sns sns = snsRepository.findById(userId).orElse(null);
		if(sns != null){
			sns.setLineAccessToken(accessToken);
			snsRepository.save(sns);
		}else{
			sns = new Sns(
					userId,
					model,
					accessToken
			);
			snsRepository.save(sns);
		}
    }

    public List<Model> getActiveCastList() {
        return modelRepository.activeCastList();
    }


	/**
     * 事務局: 通報管理ページ取得
     *
     * @param pageNumber      ページ番号 (0開始)
     * @param pageSize        ページあたりのアイテム数
     * @param violationDetail 検索対象カラム-フリーワード
     * @param castName        検索対象カラム‐キャスト名
     * @param profileCode     検索対象カラム‐プロフィールコード
     * @param jobToken　　　　　     検索対象カラム‐案件コード
     * @param searchValue     検索キーワード
     * @param sortColumn      ソート列
     * @param order           ソート順
     * @return 通報リスト
     */
    public Page<ViolationDto> getViolationPage(int pageNumber, int pageSize, boolean violationDetail, boolean castName,
    		boolean profileCode, boolean jobToken, String searchValue, String sortColumn, String order) {
    	PageRequest pageRequest = new PageRequest(pageNumber, pageSize);

    	Page<ViolationDto> result=violationPagingRepository.findViolantion(violationDetail, castName,
    			profileCode, jobToken, searchValue, sortColumn, order, pageRequest).map(ViolationDto::new);

    	return result;
    }

	/**
	 * 事務局: 通報管理CSV取得
	 * @return 通報リスト
	 */
	public List<Report> getAllViolationList() {
		return reportRepository.getAllViolationList();
	}

    public List<NoticeDto> getNoticeDtoList() {
        List<NoticeDto> noticeDtoList = new ArrayList<>();

        for (Notice notice : noticeRepository.findAll()) {
            noticeDtoList.add(new NoticeDto(notice));
        }

        return noticeDtoList;
    }

	public Page<NoticeDto> getNoticeDtoListPage(final int pageNumber, final int pageSize, final String sortColumn, final String sortOrder, final String searchColumn, final String search) {

		final PageRequest pageRequest = new PageRequest(pageNumber, pageSize);
		final List<String> sortColumns = Arrays.asList(sortColumn == null ? "registerDatetime" : sortColumn);
		final Sort.Direction direction = sortOrder == null ? Sort.Direction.DESC : PageUtil.toDirection(sortOrder);

		Page<NoticeDto> noticeDtoPage = noticePagingRepository.getPage((root, cb) -> {
			List<Predicate> predicate = new ArrayList<>();
			predicate.add(cb.equal(root.get("status"),(byte)1));
			if (searchColumn != null) {
				predicate.add(cb.like(root.get("title"), "%" + search + "%"));
			}
			return ListUtils.isEmpty(predicate) ? null : predicate.stream().reduce(cb::and).get();
		}, sortColumns, direction, pageRequest).map(NoticeDto::new);
	    return noticeDtoPage;
    }

	private <Entity> Page<Entity> getPage(final PagingRepository<Entity> pagingRepository, final int pageNumber, final int pageSize, final String sortColumn, final String sortOrder, final String searchColumn, final String search) {
		final PageRequest pageRequest = new PageRequest(pageNumber, pageSize);
		final List<String> sortColumns = Arrays.asList(sortColumn);
		final Sort.Direction direction = sortOrder == null ? Sort.Direction.DESC : PageUtil.toDirection(sortOrder);

		if (searchColumn != null) {
			final List<String> searchColumns = Arrays.asList(searchColumn);

			return pagingRepository.getPageLike(searchColumns, search, sortColumns, direction, pageRequest);
		}

		return pagingRepository.getPage(sortColumns, direction, pageRequest);
	}

    public ReportDto editReport(long id, EditReportForm form) {
    	Report entity = getReport(id);

		if(form.getStatus() != null)entity.setStatus(form.getStatus());
		if(form.getEvaluation() != null)entity.setEvaluation(form.getEvaluation());
		if(form.getOperatedDatetime() != null)entity.setOperatedDatetime(form.getOperatedDatetime());

		return new ReportDto(reportRepository.save(entity));
    }

    public NoticeDto createNotice(CreateNoticeForm form) {

		Calendar calendar = Calendar.getInstance();
		calendar.setTime(form.getStartDisplayDatetime());
		calendar.add(Calendar.MONTH, 1);
		form.setEndDisplayDatetime(calendar.getTime());
		form.setTargetCount(getTargetCountOfNotice(form));
		if(isNationalTaget(form.getTargetPrefecturesBinarySwitchCsv())){
			form.setTargetPrefecturesBinarySwitchCsv(null);
		}

		return form.saveEntity(noticeRepository);
    }

	/**
	 * Reassign the value to the Notice and update the database
	 * @param form User data changes
	 * @param id id of search data
	 * @return Notice after it has been modified and saved to the database
	 */
	public Notice editNotice(CreateNoticeForm form, Long id) {
		Notice notice = noticeRepository.findById(id).orElse(null);

		if (Objects.isNull(notice)) {
			return null;
		}

		// set notice data
		notice.setTitle(form.getTitle());
		// check if the photo has been changed
		if (Objects.nonNull(form.getMainImg())) {
			notice.setMainImg(form.getMainImg());
		}
		notice.setDetail(form.getDetail());
		notice.setGenre(form.getGenre());
		notice.setRelatedLinkUrl(form.getRelatedLinkUrl());
		notice.setTargetUserType(form.getTargetUserType());
		notice.setTargetCount(getTargetCountOfNotice(form));

		if (isNationalTaget(form.getTargetPrefecturesBinarySwitchCsv())) {
			form.setTargetPrefecturesBinarySwitchCsv(null);
		}
		notice.setTargetPrefecturesBinarySwitchCsv(form.getTargetPrefecturesBinarySwitchCsv());

		return noticeRepository.saveAndFlush(notice);
	}

	/**
	 * get Notice location number
	 *
	 * @param form Edited data from admin
	 * @return number of selected locations
	 */
	private Long getTargetCountOfNotice(CreateNoticeForm form) {
		Long targetCount = 0L;
		if (isNationalTaget(form.getTargetPrefecturesBinarySwitchCsv())) {
			targetCount = clientRepository.ActiveClientCount() + modelRepository.numActiveCastCountCheckEmail();
		} else {
			for (byte prefectureId : PrefectureHandler.getPrefectureIdList(form.getTargetPrefecturesBinarySwitchCsv())) {
				targetCount += modelRepository.numActiveCastForCurrentPrefectureCount(prefectureId);
			}
		}
		return targetCount;
	}

	/**
	 * Check if nationwide is selected
	 *
	 * @param targetBinary Binary value of the selected location
	 * @return
	 */
	private boolean isNationalTaget(String targetBinary) {
		return Constants.Job.PREFACTURE_SELECT_ALL.equals(targetBinary);
	}

    /**
     * 事務局　ログイン後トップ画面
     * @return
     */
	public AdminCountDto getAdminCountData(){

	    Calendar calendar = Calendar.getInstance();
	    String dateNum = new SimpleDateFormat("yyyyMM").format(calendar.getTime());
//        String dateNum = "201707";

        int sumMonthlyClientApplicationCount = jobRepository.sumSearchMonthlyApplicationCount(dateNum);
        int sumMonthlyClientDesignationCount = offerRepository.sumSearchMonthlyDesignationCount(dateNum);
        int monthlyOfferClientCount = clientRepository.numSearchMonthlyOfferClientCount(dateNum);

        int sumAllMonthlyApplicationCount = subscriberRepository.sumAllMonthlyApplicationCount(dateNum);//当月のキャスト全応募者数
        int sumAllMonthlyApplicationCastCount = subscriberRepository.sumAllMonthlyApplicationCastCount(dateNum);//当月のキャスト全応募者数
        int sumAllMonthlyDesignationCount = offerRepository.sumAllMonthlyDesignationCount(dateNum);//当月の全指名された回数
        int sumAllMonthlyDesignationCastCount = offerRepository.sumAllMonthlyDesignationCastCount(dateNum);//当月の全指名された人数

		// cast関連
		int allCastCount = modelRepository.numAllCastCount();//全モデル数
		int sumAllApplicationCount = subscriberRepository.sumAllApplicationCount();//当月までの累計応募回数
		int sumAllApplicationCastCount = subscriberRepository.sumAllApplicationCastCount();//当月までの累計応募者数
		int sumAllDesignationCount = offerRepository.sumAllCastDesignationCount();//当月までの累計指名数
		int sumAllDesignationCastCount = offerRepository.sumAllDesignationCastCount();//当月までの累計指名された人数
//		int sumAllMonthlyApplicationDesignationCount = sumAllMonthlyApplicationCount + sumAllMonthlyDesignationCount;

		// client関連
		int allClientCount = clientRepository.numAllAgencyClientCount();
		int sumAllClientApplicationCount = jobRepository.sumAllApplicationCount();
		int sumAllClientDesignationCount = offerRepository.sumAllDesignationCount();
		int offerClientCount = clientRepository.offerClientCount();
		int monthlyLoginClientCount = userRepository.getmonthlyLoginClientCount();
		int allLoginClientCount = userRepository.getAllLoginClientCount();


		//共通
        int allApplicationEstablishmentCount = subscriberRepository.allApplicationEstablishmentCount();
        int allDesignationEstablishmentCount = offerRepository.allDesignationEstablishmentCount();
//	    int sumAllMonthlyApplicationDesignationEstablishCount = subscriberRepository.sumMonthlyApplicationEstablishmentCount(dateNum) + (offerRepository.sumMonthlyDesignationEstablishmentCount(dateNum));
	    int sumMonthlyApplicationEstablishmentCastCount = subscriberRepository.sumMonthlyApplicationEstablishmentCastCount(dateNum);//募集の稼働予定者数
	    int sumMonthlyDesignationEstablishmentCastCount = offerRepository.sumMonthlyDesignationEstablishmentCastCount(dateNum);//指名の稼働予定者数
        int sumMonthlyAppointment = subscriberRepository.numAdminMonthlyAppointment(dateNum) + offerRepository.numAdminMonthlyAppointment(dateNum);

	    return new AdminCountDto(
				allCastCount,
				sumAllApplicationCount,
				sumAllApplicationCastCount,
				sumAllDesignationCount,
				sumAllDesignationCastCount,
				sumAllMonthlyApplicationCount,
				sumAllMonthlyApplicationCastCount,
				sumAllMonthlyDesignationCount,
				sumAllMonthlyDesignationCastCount,
				sumMonthlyApplicationEstablishmentCastCount,
				sumMonthlyDesignationEstablishmentCastCount,
				allClientCount,
				sumAllClientApplicationCount,
				sumAllClientDesignationCount,
				offerClientCount,
				sumMonthlyClientApplicationCount,
				sumMonthlyClientDesignationCount,
				monthlyLoginClientCount,
				monthlyOfferClientCount,
				allApplicationEstablishmentCount,
				allDesignationEstablishmentCount,
				allLoginClientCount,
				sumMonthlyAppointment
				);
	}

    /**
     * 事務局　ログイン後トップ画面
     * @return
     */
    public AdminCountDto getAdminClientCountData(final int month,final int year){
        String dateNum = String.valueOf(year) + String.format("%02d", month);

        // client関連
        int sumMonthlyClientApplicationCount = jobRepository.sumSearchMonthlyApplicationCount(dateNum);
        int sumMonthlyClientDesignationCount = offerRepository.sumSearchMonthlyDesignationCount(dateNum);
        int monthlyOfferClientCount = clientRepository.numSearchMonthlyOfferClientCount(dateNum);

        return new AdminCountDto(
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                sumMonthlyClientApplicationCount,
                sumMonthlyClientDesignationCount,
                0,
                monthlyOfferClientCount,
                0,
                0,
                0,
                0
                );
    }

    /**
     * 事務局　ログイン後トップ画面
     * @return
     */
    public AdminCountDto getAdminCastCountData(final int month,final int year){
        String dateNum = String.valueOf(year) + String.format("%02d", month);
        // cast関連
        int sumAllMonthlyApplicationCount = subscriberRepository.sumAllMonthlyApplicationCount(dateNum);//当月のキャスト全応募者数
        int sumAllMonthlyApplicationCastCount = subscriberRepository.sumAllMonthlyApplicationCastCount(dateNum);//当月のキャスト全応募者数
        int sumAllMonthlyDesignationCount = offerRepository.sumAllMonthlyDesignationCount(dateNum);//当月の全指名された回数
        int sumAllMonthlyDesignationCastCount = offerRepository.sumAllMonthlyDesignationCastCount(dateNum);//当月の全指名された人数

        return new AdminCountDto(
                0,
                0,
                0,
                0,
                0,
                sumAllMonthlyApplicationCount,
                sumAllMonthlyApplicationCastCount,
                sumAllMonthlyDesignationCount,
                sumAllMonthlyDesignationCastCount,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0
                );
    }

    /**
     * 事務局　ログイン後トップ画面
     * @return
     */
    public AdminCountDto getAdminAppointmentCountData(final int month,final int year){
        String dateNum = String.valueOf(year) + String.format("%02d", month);

        // appointment関連
        //今月の起用確定数
        int sumMonthlyAppointmentSubscriber = subscriberRepository.numAdminMonthlyAppointment(dateNum);
        int sumMonthlyAppointmentOffer = offerRepository.numAdminMonthlyAppointment(dateNum);
        int sumMonthlyAppointment = sumMonthlyAppointmentSubscriber + sumMonthlyAppointmentOffer;

        // 今月の稼働数（予定）
//        int sumAllMonthlyApplicationDesignationEstablishCountSubscriber = subscriberRepository.sumMonthlyApplicationEstablishmentCount(dateNum);
//        int sumAllMonthlyApplicationDesignationEstablishCountOffer = offerRepository.sumMonthlyDesignationEstablishmentCount(dateNum);
//        int sumAllMonthlyApplicationDesignationEstablishCount = sumAllMonthlyApplicationDesignationEstablishCountSubscriber + sumAllMonthlyApplicationDesignationEstablishCountOffer;

        // 募集の稼働予定者数
        int sumMonthlyApplicationEstablishmentCastCount = subscriberRepository.sumMonthlyApplicationEstablishmentCastCount(dateNum);

        // 指名の稼働予定者数
        int sumMonthlyDesignationEstablishmentCastCount = offerRepository.sumMonthlyDesignationEstablishmentCastCount(dateNum);

        return new AdminCountDto(
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                sumMonthlyApplicationEstablishmentCastCount,
                sumMonthlyDesignationEstablishmentCastCount,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                sumMonthlyAppointment
                );
    }

	private Integer getJobType(String prefix) {
		if (prefix.length() > 2) {
			if (prefix.substring(0, 2).equals("JB") || prefix.substring(0, 2).equals("PJ") || prefix.substring(0, 2).equals("AJ")) {
				return 0;
			} else if (prefix.substring(0, 2).equals("OF") || prefix.substring(0, 2).equals("AO") || prefix.substring(0, 2).equals("PO")) {
				return 1;
			} else {
				return null;
			}
		} else {
			return null;
		}
	}
	private String getJobId(final String target){
		String result = null;
		String regex = "[1-9](.+$)";

		if (getClientTypeId(target) != null){
			Pattern pattern = Pattern.compile(regex);
			Matcher matcher = pattern.matcher(target);
			if (matcher.find()){
				//前方から0以外の数値を確認したら行末まで取得
				result = matcher.group(0);
			}
		} else{
			//数値化できるか
			if (BigIntObfuscator.listDeobfuscate(target) != null){
				result = BigIntObfuscator.listDeobfuscate(target).toString();
			}
		}

		return result;
	}

	private String getClientTypeId(final String target) {
		String of_client = "JB00";//一般クライアントの募集案件
		String of_production = "PJ00";//プロダクションの募集案件
		String of_agent = "AJ00";//エージェントの募集案件
		String of_OF00 = "OF00";
		String of_PO00 = "PO00";
		String of_AO00 = "AO00";

		if (target.startsWith(of_client)) {
			return "1";
		} else if (target.startsWith(of_production)) {
			return "3";
		} else if (target.startsWith(of_agent)) {
			return "8";
		} else if (target.startsWith(of_OF00)) {
			return "1";
		} else if (target.startsWith(of_PO00)) {
			return "3";
		} else if (target.startsWith(of_AO00)) {
			return "8";
		}

		return null;
	}

	public ClientDto editClient(long id, EditClientForm form, boolean deleteIcon) {
        Client entity = getClient(id);
	    if(!form.getEmail().equals(entity.getUser().getEmail())){
            Optional<User> mailcheck = userRepository.mailCheck(form.getEmail(), (byte)1);
            if (mailcheck.isPresent()) throw new BCCOverlapException("OverlapRequest : " + form.getEmail());
        }
        EntityUtil.checkVersion(entity.getUser(), form.getVersion());

		if(form.getEmail() != entity.getUser().getEmail() || form.getNewsletterReceiptFlg() != entity.getNewsletterReceiptFlg()){
			entity.getUser().setEmail(form.getEmail());
			entity.setNewsletterReceiptFlg(form.getNewsletterReceiptFlg());
			userRepository.save(entity.getUser());
		}

        //TODO:すでにある画像を削除する
		if (deleteIcon){
            String filePath = "uploaded/client/" + entity.getUserId() + "/" + entity.getUser().getToken() + "/" + entity.getIcon();
            fileService.deleteFileInS3(awsBucketName, filePath);
        }

		return form.saveEntity(entity, clientRepository, id);
	}

	public List<Long> selectCastIdForCsv(int limitStart,int limitEnd,int type){
	    if(type == 1){
	        return modelRepository.selectCastIdForCsv1(limitStart,limitEnd);
	    }else if(type == 2){
            return modelRepository.selectCastIdForCsv2(limitStart,limitEnd);
	    }else{
            return modelRepository.selectCastIdForCsv3(limitStart,limitEnd);
	    }
	}

    /*
     * モデル: 明細書一覧
     */
    public Page<PaymentDetailDto> getPaymentListPage(final long userId, String profileCode, final int pageNumber, final int pageSize, final String sortColumn, String order) {
        PageRequest pageRequest = new PageRequest(pageNumber, pageSize);
        List<Subscriber> subscriberList = subscriberRepository.findSettledSubscribersByProfileCode(profileCode);
        List<Offer> offerList = offerRepository.findSettledOffersByUserId(userId);
        List<Long> settlementOrderIds = new ArrayList<>();
        for(Subscriber subscriber : subscriberList){
            if(subscriber.getSubscriberStatus() == (byte)2){
                settlementOrderIds.add(subscriber.getSettlementOrderId());
                for(IncreaseRemuneration increaseRemuneration : subscriber.getIncreaseRemunerations()){
                    if(increaseRemuneration.getUpdateOrderId() != null){
                        settlementOrderIds.add(increaseRemuneration.getUpdateOrderId());
                    }
                }
            }
        }
        for(Offer offer : offerList){
            if(offer.getStatus() == (byte)10){
                settlementOrderIds.add(offer.getSettlementOrderId());
                for(IncreaseRemuneration increaseRemuneration : offer.getIncreaseRemunerations()){
                    if(increaseRemuneration.getUpdateOrderId() != null){
                        settlementOrderIds.add(increaseRemuneration.getUpdateOrderId());
                    }
                }
            }
        }
        List<PaymentDetailDto> dtoList = new ArrayList<>();
        if(order.equals("desc")){
            dtoList = settlementOrderRepository.findSettlementOrderPageByOrderIdsOrderDesc(settlementOrderIds).stream().map(dto -> new PaymentDetailDto(dto,userId)).collect(Collectors.toList());
        }else if(order.equals("asc")){
            dtoList = settlementOrderRepository.findSettlementOrderPageByOrderIdsOrderAsc(settlementOrderIds).stream().map(dto -> new PaymentDetailDto(dto,userId)).collect(Collectors.toList());
        }else{
            dtoList = settlementOrderRepository.findSettlementOrderPageByOrderIdsOrderDesc(settlementOrderIds).stream().map(dto -> new PaymentDetailDto(dto,userId)).collect(Collectors.toList());
        }
        return new PageImpl<PaymentDetailDto>(dtoList, pageRequest, dtoList.size());

    }

	public List<UpdateWorkEndDatetimeDto> getUpdateWorkEndDatetimeDto(final long userId, String profileCode){
	    List<Subscriber> subscriberList = subscriberRepository.findWorkEndDatetimeUpdate(profileCode);
        List<Offer> offerList = offerRepository.findWorkEndDatetimeUpdate(userId);
        List<UpdateWorkEndDatetimeDto> list = new ArrayList<>();
        for(Subscriber subscriber : subscriberList){
            list.add(new UpdateWorkEndDatetimeDto(subscriber));
        }
        for(Offer offer : offerList){
            list.add(new UpdateWorkEndDatetimeDto(offer));
        }
        return list;
	}

	/**
	 * 案件削除（削除フラグを立てる）
	 */
	public boolean deleteJob(final long jobId){
		Job entity = getJob(jobId);
		Byte value = 1;
		entity.setDeleteFlg(value);
		jobRepository.saveAndFlush(entity);
		return true;
	}

    public boolean updateInstagram(List<String> userData) throws IOException{
        //1行目の項目名が記入されている行を削除
        userData.remove(0);
        //nullのデータを削除
        userData.removeAll(Collections.singleton(null));
        List<Model> modelList = new ArrayList<>();
        for(String str : userData){
            String[] spStr = str.split(",");
            Optional<Model> entity = modelRepository.findActiveModel(spStr[0]);
            if(entity.isPresent()){
                Model model = entity.get();

                model.setInstagramFollowerCount(Integer.parseInt(spStr[3]));
                if(model.getSns() != null){
                    model.getSns().setVersion(model.getSns().getVersion()+1);
                    model.getSns().setInstagramAccountName(spStr[1]);
                    model.getSns().setInstagramUserId(spStr[2]);
                }
                modelList.add(model);
            }
        }
        for(Model model : modelList){
            modelRepository.save(model);
        }
        return true;
    }

    public List<String> validateInstagram(List<String> userData) throws IOException{
        //1行目の項目名が記入されている行を削除
        userData.remove(0);
        //nullのデータを削除
        userData.removeAll(Collections.singleton(null));
        return CsvReaderUtil.validateCsvData(userData);
    }

	/**
	 * Check the CSV file format for class registration for cast
	 *
	 * @param csvDataList data of csv file
	 * @return validated csv file
	 */
	public List<String> validateCastRank(List<String> csvDataList) {
		csvDataList.remove(0);
		csvDataList.removeAll(Collections.singleton(null));
		return CsvReaderUtil.validateCsvCastRank(csvDataList);
	}


	/**
	 * Update priority for cast
	 *
	 * @param csvDataList data of csv file
	 * @return true if cast rank update successfully, otherwise return false
	 */
	public void updateCastRank(List<String> csvDataList) {
		csvDataList.remove(0);
		csvDataList.removeAll(Collections.singleton(null));
		for (String csvDataRow : csvDataList) {
			String[] columns = csvDataRow.split(",");

			String profileCode = columns[0].trim();
			String castRank = columns[1].trim();

			boolean isModelExist = modelRepository.existsByProfileCode(profileCode);
			if (isModelExist) {
				if (Objects.isNull(castRank) || CastRank.getRankNumber(castRank) == null) {
					String currentRankOfCast = modelRepository.getPriorityByProfileCode(profileCode);
					modelRepository.updatePriorityForCast(Byte.parseByte(currentRankOfCast), profileCode);
				} else {
					modelRepository.updatePriorityForCast(CastRank.getRankNumber(castRank), profileCode);
				}
			}
		}
	}

	/**
	 * 著名人実績報酬更新
	 * @param userData
	 * @return
	 * @throws IOException
	 */
	public boolean updateReward(List<String> userData) throws IOException{
		//1行目の項目名が記入されている行を削除
		userData.remove(0);
		//nullのデータを削除
		userData.removeAll(Collections.singleton(null));
		List<Model> modelList = new ArrayList<>();
		for(String str : userData){
			String[] spStr = str.split(",");
			Model model = modelRepository.findOneByProfileCode(spStr[0]);
			if(model!=null){
				model.setPerformanceReward(spStr[1]);
				modelList.add(model);
			}
		}
		for(Model model : modelList){
			modelRepository.save(model);
		}
		return true;
	}

	public List<String> validateReward(List<String> userData) throws IOException{
		//1行目の項目名が記入されている行を削除
		userData.remove(0);
		//nullのデータを削除
		userData.removeAll(Collections.singleton(null));
		return CsvReaderUtil.validateCsvRewardData(userData);
	}

	/**
	 * CSVファイルの重複しているメールアドレスを取得する
	 * @param csvRow
	 * @return
	 */
	public String getDuplicateMailRegister(List<String> csvRow){
		List<String> duplicateMail = new ArrayList<>();
		HashSet mail = new HashSet();
		for (String str : csvRow){
			String[] spStr = CsvReaderUtil.splitLineWithComma(str);
			if(!spStr[5].isEmpty() && !mail.add(spStr[5]) && !duplicateMail.contains(spStr[5])){
				duplicateMail.add(spStr[5]);
			}
		}
		return (duplicateMail.size() > 0) ? String.join(Constants.View.BREAK_LINE_TAG_HTML, duplicateMail) : null ;
	}

	/**
     * 事務局: キャスト一括登録
     * @throws ParseException
     */
    public ImportCastCsvDto addCastList(List<String> csvRow) throws ParseException {

        HashMap<String, String> hashmap = new HashMap<String, String>();
        List<String> keyList = new ArrayList<>();
        List<String> existMailList = new ArrayList<>();
        String duplicateMailInFile = getDuplicateMailRegister(csvRow);
        if (duplicateMailInFile != null) {
            String message = "一括登録でエラーが発生しました。" + Constants.View.BREAK_LINE_TAG_HTML +"下記のメールアドレスはCSVに複数存在します。" + Constants.View.BREAK_LINE_TAG_HTML + duplicateMailInFile;
            throw new BCCEntityConflictException(message);
        }

        for(String str : csvRow){
            String[] spStr = CsvReaderUtil.splitLineWithComma(str);
            // AO列が「有効」のデータが登録対象
            if(spStr[39].equals("有効")){
            	//必須項目が未設定の場合はエラーとする
            	if (spStr[0].isEmpty() || spStr[4].isEmpty() || spStr[7].isEmpty() || spStr[30].isEmpty() || spStr[33].isEmpty() || spStr[34].isEmpty() || spStr[37].isEmpty() || spStr[38].isEmpty()) {
            		throw new BCCBadRequestException("必須項目が入力されていません");
            	}
            	// メールアドレスがすでに登録されている場合は、エラーとする。
                if(!spStr[5].isEmpty()){
                    Optional<User> mailcheck = userRepository.mailCheck(spStr[5], (byte)2);
                    if (mailcheck.isPresent()){
                    	existMailList.add(spStr[5]);
                    	continue;
                    }
                }

                String salt = RandomStringUtils.randomAlphanumeric(40);
                User user = new User(
                        spStr[4],
                        null,
                        messagePasswordEncoderConfig.encodePassword(spStr[6],salt),
                        !spStr[5].isEmpty() ? spStr[5] : null,
                        (byte)2,
                        (byte) 1,
                        new BigInteger(130, random).toString(32)
                );
                user = userRepository.save(user);

                String profileCode = ProfileCodeCreator.create(user, modelRepository.getModelCount());

                java.sql.Date d2 = null;
                if(!spStr[12].isEmpty()){
                    String formatStr = "yyyy/MM/dd";
                    if(spStr[12].matches(".*-.*")){
                        formatStr = "yyyy-MM-dd";
                    }
                    SimpleDateFormat sdFormat = new SimpleDateFormat(formatStr);

                    java.util.Date d = sdFormat.parse(spStr[12]);
                    Calendar cal = Calendar.getInstance();
                    cal.setTime(d);
                    cal.set(Calendar.HOUR_OF_DAY, 0);
                    cal.set(Calendar.MINUTE, 0);
                    cal.set(Calendar.SECOND, 0);
                    cal.set(Calendar.MILLISECOND, 0);
                    d2 = new java.sql.Date(cal.getTimeInMillis());
                }
                String agencyCode = null;
                Long organizerId = null;
                if(!spStr[36].isEmpty()){
                    Optional<Agency> agency = getAgencyByCode(spStr[36]);
                    if(agency.isPresent()){
                        agencyCode = agency.get().getAgencyCode();
                    }
                }
                if(!spStr[36].isEmpty()){
                    Optional<Client> client = getOrganizerByCode(spStr[36]);
                    if(client.isPresent()){
                        organizerId = client.get().getUserId();
                        if(client.get().getAgencyCode() != null){
                            agencyCode = client.get().getAgencyCode();
                        }
                    }
                }

                //お仕事希望エリア変換
                String[] wishWorkPrefectureIdAry = {"0","0","0","0","0","0","0","0","0","0","0","0","0","0","0","0","0","0","0","0","0","0","0","0","0","0","0","0","0","0","0","0","0","0","0","0","0","0","0","0","0","0","0","0","0","0","0"};
                String[] wishWorkPrefectureIdStr = spStr[37].split("/", 0);
                for (int i = 0; i < wishWorkPrefectureIdStr.length; i++) {
            		int code = new Byte(Constants.Model.PREFECTURES.get(wishWorkPrefectureIdStr[i])).intValue();
            		wishWorkPrefectureIdAry[code - 1] = "1";
            	}
                String wishWorkPrefectureId = String.join(",", wishWorkPrefectureIdAry);

                Model talent = new Model(
                        user.getId(),
                        user,
                        profileCode != null ? profileCode : "talent" + user.getId(),//object
                        "/uploaded/model/" + user.getId() + "/" + spStr[0],
                        !spStr[1].isEmpty() ? "/uploaded/model/" + user.getId() + "/" + spStr[1] : null,
                        !spStr[2].isEmpty() ? "/uploaded/model/" + user.getId() + "/" + spStr[2] : null,
                        !spStr[3].isEmpty() ? "/uploaded/model/" + user.getId() + "/" + spStr[3] : null,
                        !spStr[20].isEmpty() ? spStr[20] : null,
                        d2,//birthdate
                        Constants.Model.PREFECTURES.get(spStr[15]) == null ? 0 : Constants.Model.PREFECTURES.get(spStr[15]),
                        spStr[24].isEmpty() ? 0 : Short.parseShort(spStr[24]),
                        spStr[26].isEmpty() ? 0 : Byte.parseByte(spStr[26]),
                        spStr[27].isEmpty() ? 0 : Byte.parseByte(spStr[27]),
                        spStr[28].isEmpty() ? 0 : Byte.parseByte(spStr[28]),
                        spStr[29].isEmpty() ? null : spStr[29],
                        "",//form.getSpecialSkill()
                        spStr[30],
                        spStr[33],
                        spStr[8].isEmpty() ? null : spStr[8],
                        spStr[9].isEmpty() ? null : spStr[9],
                        spStr[10].isEmpty() ? null : spStr[10],
                        spStr[11].isEmpty() ? null : spStr[11],
                        spStr[18].isEmpty() ? null : "海外".equals(spStr[18]) ? (byte)99 : Constants.Model.PREFECTURES.get(spStr[18]),
                        spStr[14].isEmpty() ? null : spStr[14],
                        spStr[16].isEmpty() ? null : spStr[16],
                        spStr[17].isEmpty() ? null : spStr[17],
                        spStr[19].isEmpty() ? null : spStr[19],
                        Constants.Model.RADIO_ITEMS2.get(spStr[13]),
                        spStr[34].equals("あり"),
                        spStr[35].isEmpty() ? null : spStr[35],
                        spStr[21].isEmpty() ? null : spStr[21],
                        spStr[25].isEmpty() ? null : Short.parseShort(spStr[25]),
                        spStr[22].equals("既婚"),
                        spStr[23].equals("あり"),
                        spStr[31].isEmpty() ? null : spStr[31].replaceAll("、", ","),
                        salt,
                        organizerId,
                        agencyCode,
                        spStr[32].isEmpty() ? null : spStr[32],
                        wishWorkPrefectureId,
                        (byte)2// 表示優先度。デフォルト2(B)で登録
                );
                talent = modelRepository.save(talent);

                hashmap.put(spStr[38], Long.toString(talent.getUserId()));
                keyList.add(spStr[38]);

                //キャストジャンルの登録
                String[] castGenreStr = spStr[7].split("/", 0);
                List<Long> castGenreList = new ArrayList<Long>();
                for (int i = 0; i < castGenreStr.length; i++) {
                	CastGenre castGenre = castGenreRepository.findOneByName(castGenreStr[i]);
                	castGenreList.add(new Long(castGenre.getId()));
                }

                updateCastGenreList(castGenreList, talent);
            }
        }

        if (existMailList.size() > 0) {
        	String message = "一括登録でエラーが発生しました。" + Constants.View.BREAK_LINE_TAG_HTML + "下記のメールアドレスはすでに登録済です。"+ Constants.View.BREAK_LINE_TAG_HTML + String.join(Constants.View.BREAK_LINE_TAG_HTML, existMailList);
        	throw new BCCEntityConflictException(message);
        }

        ImportCastCsvDto dto = new ImportCastCsvDto(hashmap,keyList);

        return dto;
    }


    public List<String> validateRegister(List<String> userData) throws IOException {
        return CsvReaderUtil.validateCsvDataForRegister(userData);
    }

    public boolean updateFee(final long id,AddFeeForm form,final long createAccountId, String message,byte accountType) {
        if(form.getJobType() == 0){
            Subscriber subscriber = getSubscriber(id);
            boolean increaseFlag = true;
            if(0 > form.getAddFee()){
                form.setAddFee(form.getAddFee() * -1);
                increaseFlag = false;
            }
            User user = userRepository.findById(createAccountId).orElse(null);

            Date now = new Date();
            Message messageEntity = new Message(
                    subscriber,
                    createAccountId,
                    user.getTypeId(),
                    now,
                    subscriber.getId(),
                    Constants.Common.AccountType.SUBSCRIBER_ACCOUNT_ID,
                    message,
                    Constants.Message.ReadFlg.NOT_READ,
                    null,
                    (byte)0,
                    "remuneration",
                    null
            );

            messageEntity = messageRepository.save(messageEntity);

            IncreaseRemuneration entity = new IncreaseRemuneration(
                        messageEntity.getId(),
                        messageEntity,
                        subscriber,
                        null,
                        form.getIncreaseType(),
                        form.getAddFee(),
                        form.getIncreaseCondition(),
                        increaseFlag,
                        (byte)accountType,
                        subscriber.getSettlementOrderId() != null ? (byte)1 : (byte)0,
                        (byte)0,
                        accountType == (byte)0 ? (byte)1 : (byte)0,    // adminからの増額申請は承認済で登録
                        (byte)0
                    );
            entity = increaseRemunerationRepository.save(entity);

            //採番した報酬増額IDを設定
            messageEntity.setIncreaseRemunerationId(entity.getId());
            messageEntity = messageRepository.save(messageEntity);

        }else{
            Offer offer = getOffer(id);
            boolean increaseFlag = true;

            if(0 > form.getAddFee()){
                form.setAddFee(form.getAddFee() * -1);
                increaseFlag = false;
            }

            User user = userRepository.findById(createAccountId).orElse(null);

            Date now = new Date();
            Message messageEntity = new Message(
                    offer,
                    createAccountId,
                    user.getTypeId(),
                    now,
                    offer.getUserByReceiverId().getId(),
                    offer.getUserByReceiverId().getTypeId(),
                    message,
                    Constants.Message.ReadFlg.NOT_READ,
                    null,
                    (byte)0,
                    "remuneration",
                    null
            );

            messageEntity = messageRepository.save(messageEntity);

            IncreaseRemuneration entity = new IncreaseRemuneration(
                        messageEntity.getId(),
                        messageEntity,
                        null,
                        offer,
                        form.getIncreaseType(),
                        form.getAddFee(),
                        form.getIncreaseCondition(),
                        increaseFlag,
                        (byte)accountType,
                        offer.getSettlementOrderId() != null ? (byte)1 : (byte)0,
                        (byte)0,
                        accountType == (byte)0 ? (byte)1 : (byte)0,    // adminからの増額申請は承認済で登録
                        (byte)0
                    );
            entity = increaseRemunerationRepository.save(entity);

            //採番した報酬増額IDを設定
            messageEntity.setIncreaseRemunerationId(entity.getId());
            messageRepository.save(messageEntity);
        }

        return true;

    }

    public boolean editUpdateFee(IncreaseRemuneration entity, AddFeeForm form, Client client, final long createAccountId, String message) {
        Message messageEntity = null;
        Date now = new Date();
        User user = userRepository.findById(createAccountId).orElse(null);
        boolean increaseFlag = true;

        if(0 > form.getAddFee()){
            form.setAddFee(form.getAddFee() * -1);
            increaseFlag = false;
        }

        if (entity.getSubscriber() != null) {
            messageEntity = new Message(
                    entity.getSubscriber(),
                    createAccountId,
                    user.getTypeId(),
                    now,
                    client.getUserId(),
                    Constants.Common.AccountType.CLIENT_ACCOUNT_ID,
                    message,
                    Constants.Message.ReadFlg.NOT_READ,
                    null,
                    (byte)1,
                    null,
                    entity.getId()
            );
            messageEntity = messageRepository.save(messageEntity);
        } else if (entity.getOffer() != null) {
            messageEntity = new Message(
                    entity.getOffer(),
                    createAccountId,
                    user.getTypeId(),
                    now,
                    client.getUserId(),
                    Constants.Common.AccountType.CLIENT_ACCOUNT_ID,
                    message,
                    Constants.Message.ReadFlg.NOT_READ,
                    null,
                    (byte)1,
                    null,
                    entity.getId()
            );
            messageEntity = messageRepository.save(messageEntity);
        }

        entity.setMessageId(messageEntity.getId());
        entity.setMessage(messageEntity);
        entity.setAddFee(form.getAddFee());
        entity.setIncreaseCondition(form.getIncreaseCondition());
        entity.setIncreaseFlag(increaseFlag);
        entity.setIncreaseType(form.getIncreaseType());
        entity = increaseRemunerationRepository.save(entity);

        return true;
    }

    //報酬増額を申請
    public IncreaseRemuneration updateFee(final long id,AddFeeForm form,byte accountType,final long createAccountId) {

        NumberFormat numFormat = NumberFormat.getNumberInstance();
        //増額申請用の通知メッセージを設定
		String moneyNote = IncreaseRemunerationType.getTextBehind(form.getIncreaseType());
        String message = "[事務局からのお知らせ]\n増額申請中です。\nしばらくお待ちください。\n\n[増額報酬]\n"+ numFormat.format(form.getAddFee()) + "円" + moneyNote + "\n\n" + "[増額条件]\n" + form.getIncreaseCondition() + "\n\n[ステータス]\n申請中";

        if(form.getJobType() == 0){
            Subscriber subscriber = getSubscriber(id);
            boolean increaseFlag = true;

            if(0 > form.getAddFee()){
                form.setAddFee(form.getAddFee() * -1);
                increaseFlag = false;
            }

            Date now = new Date();
            //通知メッセージを作成
            Message messageEntity = new Message(
                    subscriber,
                    1,
                    AccountType.ADMIN_ACCOUNT_ID,
                    now,
                    createAccountId,
                    Constants.Common.AccountType.CLIENT_ACCOUNT_ID,
                    message,
                    Constants.Message.ReadFlg.READ,
                    null,
                    (byte)1,
                    null,
                    null
            );
            //キャストに非表示のためのフラグを設定
            messageEntity.setDisplayFlag((byte)1);

            messageEntity = messageRepository.save(messageEntity);

            IncreaseRemuneration entity = new IncreaseRemuneration(
                        null,
                        null,
                        subscriber,
                        null,
                        form.getIncreaseType(),
                        form.getAddFee(),
                        form.getIncreaseCondition(),
                        increaseFlag,
                        (byte)accountType,
                        subscriber.getSettlementOrderId() != null ? (byte)1 : (byte)0,
                        (byte)0,
                        (byte)0,
                        (byte)0
                    );

            entity = increaseRemunerationRepository.save(entity);

            return entity;
        }else{
            Offer offer = getOffer(id);
            boolean increaseFlag = true;
            if(0 > form.getAddFee()){
                form.setAddFee(form.getAddFee() * -1);
                increaseFlag = false;
            }

            Date now = new Date();
            //通知メッセージを作成
            Message messageEntity = new Message(
                    offer,
                    1,
                    AccountType.ADMIN_ACCOUNT_ID,
                    now,
                    createAccountId,
                    Constants.Common.AccountType.CLIENT_ACCOUNT_ID,
                    message,
                    Constants.Message.ReadFlg.READ,
                    null,
                    (byte)1,
                    null,
                    null
            );
            //キャストに非表示のためのフラグを設定
            messageEntity.setDisplayFlag((byte)1);

            messageEntity = messageRepository.save(messageEntity);

            IncreaseRemuneration entity = new IncreaseRemuneration(
                        null,
                        null,
                        null,
                        offer,
                        form.getIncreaseType(),
                        form.getAddFee(),
                        form.getIncreaseCondition(),
                        increaseFlag,
                        (byte)accountType,
                        offer.getSettlementOrderId() != null ? (byte)1 : (byte)0,
                        (byte)0,
                        (byte)0,
                        (byte)0
                    );

            entity = increaseRemunerationRepository.save(entity);

            return entity;
        }

    }

    //事務局から報酬増額の申請ステータスを更新
    public Boolean updateCreditFee(final long id,final long remunerationId,final long createAccountId, String message, String messageToClient, byte status) {
        IncreaseRemuneration entity = increaseRemunerationRepository.findById(remunerationId).orElse(null);
        if(entity.getSubscriber() != null){ //募集案件の場合
            Subscriber subscriber = getSubscriber(id);

            Date now = new Date();
            //通知用のメッセージを作成
            Message messageEntity = new Message(
                    subscriber,
                    1,
                    AccountType.ADMIN_ACCOUNT_ID,
                    now,
                    subscriber.getId(),
                    Constants.Common.AccountType.SUBSCRIBER_ACCOUNT_ID,
                    message,
                    Constants.Message.ReadFlg.NOT_READ,
                    null,
                    (byte)2,
                    "remuneration",
                    entity.getId()
            );

            //事務局承認ステータスによって通知メッセージの表示非表示を変更
            if(status == 1){
                messageEntity.setDisplayFlag((byte)2);
				updateSubscriberPaymentSendMessageToClient(subscriber, now, messageToClient);
            }else{
                messageEntity.setReceiverId(subscriber.getJob().getClientId());
                messageEntity.setReceiverType(Constants.Common.AccountType.CLIENT_ACCOUNT_ID);
                messageEntity.setDisplayFlag((byte)1);
            }

            messageEntity = messageRepository.save(messageEntity);
            entity.setMessageId(messageEntity.getId());
            entity.setMessage(messageEntity);
            entity.setAdminApprovalFlag(status);
            entity = increaseRemunerationRepository.save(entity);
        }else{
            Offer offer = getOffer(id);

            Date now = new Date();
            //通知用のメッセージを作成
            Message messageEntity = new Message(
                    offer,
                    1,
                    AccountType.ADMIN_ACCOUNT_ID,
                    now,
                    offer.getUserByReceiverId().getId(),
                    offer.getUserByReceiverId().getTypeId(),
                    message,
                    Constants.Message.ReadFlg.NOT_READ,
                    null,
                    (byte)0,
                    "remuneration",
                    entity.getId()
            );

            //事務局承認ステータスによって通知メッセージの表示非表示を変更
            if(status == 1){
                messageEntity.setDisplayFlag((byte)2);
				updateOfferPaymentSendMessageToClient(offer, now, messageToClient);
            }else{
                messageEntity.setReceiverId(offer.getUserBySubmitterId().getId());
                messageEntity.setReceiverType(Constants.Common.AccountType.CLIENT_ACCOUNT_ID);
                messageEntity.setDisplayFlag((byte)1);
            }

            messageEntity = messageRepository.save(messageEntity);
            entity.setMessageId(messageEntity.getId());
            entity.setMessage(messageEntity);
            entity.setAdminApprovalFlag(status);
            entity = increaseRemunerationRepository.save(entity);
        }

        return true;

    }

	/**
	 * Create message for client
	 * @param subscriber
	 * @param now
	 * @param message
	 */
	public void updateSubscriberPaymentSendMessageToClient(Subscriber subscriber, Date now, String message) {
		Message messageEntity = new Message(
                subscriber,
                1,
                AccountType.ADMIN_ACCOUNT_ID,
                now,
                subscriber.getJob().getRegisterAccountId(),
                Constants.Common.AccountType.CLIENT_ACCOUNT_ID,
                message,
                Constants.Message.ReadFlg.NOT_READ,
                null,
                (byte)1,
                null,
                null,
                null
		);
		messageRepository.save(messageEntity);
	}

	/**
	 * Create message for client
	 * @param offer
	 * @param now
	 * @param message
	 * @return
	 */
    public void updateOfferPaymentSendMessageToClient(Offer offer, Date now, String message) {
        Message messageEntity = new Message(
                offer,
                1,
                AccountType.ADMIN_ACCOUNT_ID,
                now,
                offer.getUserBySubmitterId().getId(),
                Constants.Common.AccountType.CLIENT_ACCOUNT_ID,
                message,
                Constants.Message.ReadFlg.NOT_READ,
                null,
                (byte)1,
                null,
                null,
                null
		);
		messageRepository.save(messageEntity);
    }

    //応募者決済時の決済方法を取得
    public Integer getSubscriberPaymentType(long id){
        Subscriber subscriber = getSubscriber(id);
        if(subscriber.getSettlementOrderId() != null){
            SettlementOrder settlementOrder = settlementOrderRepository.findById(subscriber.getSettlementOrderId()).orElse(null);
            if(settlementOrder.getAccountType() == 1 && settlementOrder.getPaymentType() == 1){
                return 1;
            }else{
                return 2;
            }
        }else {
            return null;
        }
    }

    //指名決済時の決済方法を取得
    public Integer getOfferPaymentType(long id){
        Offer offer = getOffer(id);
        if(offer.getSettlementOrderId() != null){
            SettlementOrder settlementOrder = settlementOrderRepository.findById(offer.getSettlementOrderId()).orElse(null);
            if(settlementOrder.getAccountType() == 1 && settlementOrder.getPaymentType() == 1){
                return 1;
            }else{
                return 2;
            }
        }else {
            return null;
        }
    }

    public List<SubscriberLimitDto> getOrderSubscriberList(long id){
        List<SubscriberLimitDto> list = new ArrayList<>();
        SettlementOrder order = settlementOrderRepository.findById(id).orElse(null);
        if(order.getAddSettlementFlag()){
            IncreaseRemuneration entity = increaseRemunerationRepository.findByOrderId(id);
            if (entity.getSubscriber() != null) {
                list.add(new SubscriberLimitDto(entity.getSubscriber(), null, null, null, null));
            } else {
                list.add(new SubscriberLimitDto(entity.getOffer(), null, null, null, null));
            }
        }else{
            if(order.getJob().getJobType() == 0){
                list = subscriberRepository.findBySettlementOrderId(id).stream().map(SubscriberLimitDto::new).collect(Collectors.toList());
            }else{
                list = offerRepository.findBySettlementOrderId(id).stream().map(SubscriberLimitDto::new).collect(Collectors.toList());
            }
        }

		return list;
    }

	public List<SettlementOrderCsvDto> getSettlementCsvListAddCast(Byte periodColumn, int periodStartDate, int periodEndDate, int limit, int offset) {
		return settlementOderCsvDtoRepository.getSettlementOrderCsvListAddCast(periodColumn, periodStartDate, periodEndDate, limit, offset);
	}

	public Integer getSizeSettlementOrderCsvListAddCast(Byte periodColumn, int periodStartDate, int periodEndDate) {
		return settlementOderCsvDtoRepository.getSizeSettlementOrderCsvListAddCast(periodColumn, periodStartDate, periodEndDate);
	}

	public List<SettlementOrderCsvDto> getSettlementOrderCsvMfList(Byte periodColumn, int periodStartDate, int periodEndDate) {
        return settlementOderCsvDtoRepository.getSettlementOrderCsvMfList(periodColumn, periodStartDate, periodEndDate);
    }

	public boolean updatePopupFlag(long id,boolean flag){
        Model model = modelRepository.findById(id).orElse(null);
        model.setPopupDisplayFlag(flag);
        modelRepository.save(model);
        return true;
    }

    public void initBestRecommend(){
    	jobRepository.initBestRecommend();
    }

    public void initOldestRecommends(){
    	jobRepository.initOldestRecommends();
    }

    // おすすめ案件設定されている案件数を取得
    public int countRecommends(){
    	return jobRepository.countRecommends();
    }

	public List<JobsForCastDto> getNewArrivalJobsByClient(long clientId, boolean hasTaxCode, int castFeeRatio, boolean inProduction) {
		return jobRepository.getNewArrivalJobsByClient(clientId) != null ? jobRepository.getNewArrivalJobsByClient(clientId).stream().map(job -> new JobsForCastDto(job, hasTaxCode, cciProperties.isStartCCInvoice(job.getWorkStartDatetime()), castFeeRatio, inProduction)).collect(Collectors.toList()) : null;
	}

    public List<UpdateFeeDto> getUpdateFeeDtoList(long id,int jobType){
        List<UpdateFeeDto> dtoList = new ArrayList<>();
        if(jobType == 0){
            Subscriber subscriber = subscriberRepository.findById(id).orElse(null);
            if(subscriber.getAddFee() != null){
                dtoList.add(new UpdateFeeDto(subscriber));
            }
        }else{
            Offer offer = offerRepository.findById(id).orElse(null);
            if(offer.getAddFee() != null){
                dtoList.add(new UpdateFeeDto(offer));
            }
        }

        return dtoList;
    }

    //案件詳細画面に表示する追加報酬の情報を一覧で取得
    public List<UpdateFeeDto> getUpdateFeeDtoListByJobDetail(long id,int jobType){
        List<UpdateFeeDto> dtoList = new ArrayList<>();
        if(jobType == 0){
            List<IncreaseRemuneration> remuneration = increaseRemunerationRepository.findBySubscriberId(id);
            for(IncreaseRemuneration entity : remuneration){
                dtoList.add(new UpdateFeeDto(entity));
            }
        }else{
            List<IncreaseRemuneration> remuneration = increaseRemunerationRepository.findByOfferId(id);
            for(IncreaseRemuneration entity : remuneration){
                dtoList.add(new UpdateFeeDto(entity));
            }
        }

        return dtoList;
    }

	//追加報酬画面に表示する追加報酬の情報を一覧で取得
	public List<UpdateFeeDto> getUpdateFeeDtoListByAddFee(long id,int jobType){
		List<UpdateFeeDto> dtoList = new ArrayList<>();
		if(jobType == 0){
			List<IncreaseRemuneration> remuneration = increaseRemunerationRepository.findCompletedAddFeeBySubscriberId(id);
			for(IncreaseRemuneration entity : remuneration){
				dtoList.add(new UpdateFeeDto(entity));
			}
		}else{
			List<IncreaseRemuneration> remuneration = increaseRemunerationRepository.findCompletedAddFeeByOfferId(id);
			for(IncreaseRemuneration entity : remuneration){
				dtoList.add(new UpdateFeeDto(entity));
			}
		}

		return dtoList;
	}

	public boolean updateAcknowledgmentFlag(long id, byte status) throws MessagingException {
        Message message = messageRepository.findById(id).orElse(null);
        IncreaseRemuneration entity = increaseRemunerationRepository.findById(message.getIncreaseRemuneration().getId()).orElse(null);
        Date now = new Date();
        NumberFormat numFormat = NumberFormat.getNumberInstance();

        String messageStr = "";
        //ステータスに合わせて通知の内容を設定
        if(status == (byte)1){
        	messageStr = "承諾します";
        }else{
        	messageStr = "否認します";
        }
        if(entity.getSubscriber() != null && status == (byte)1){ //募集オファーかつキャストが承認
            Subscriber subscriber = getSubscriber(entity.getSubscriber().getId());
            String messageStr2 = "[事務局からのお知らせ]\n\n増額報酬の決済を行ってください。";
            //応募者テーブルに追加決済情報を設定
            if(subscriber.getSettlementOrderId() == null){
                subscriber.setIncreaseFlag(entity.isIncreaseFlag());
                subscriber.setAddFee(entity.getAddFee());
                subscriber.setIncreaseCondition(entity.getIncreaseCondition());
                //報酬増額後のCCサービス手数料を再計算
                subscriber.setCastServiceCommission(calcCastServiceCommission(subscriber.getJob().getAppearanceFee(), subscriber.getAddFee(), subscriber.isIncreaseFlag(), subscriber.getJob().getRegisterDatetime()));
                subscriberRepository.save(subscriber);
                messageStr2 = "[事務局からのお知らせ]\n\n増額条件をキャストが了承しました。\n判定ボタンから合否判定の上、決済へ進んでください。";
            }

            Message messageEntity = new Message(
                    subscriber,
                    subscriber.getModel().getUserId(),
                    AccountType.SUBSCRIBER_ACCOUNT_ID,
                    now,
                    subscriber.getJob().getClientId(),
                    Constants.Common.AccountType.CLIENT_ACCOUNT_ID,
                    messageStr,
                    Constants.Message.ReadFlg.NOT_READ,
                    null,
                    (byte)0,
                    null,
                    null
            );

            Message messageSettlementEntity = new Message(
                    subscriber,
                    1,
                    AccountType.ADMIN_ACCOUNT_ID,
                    now,
                    subscriber.getJob().getClientId(),
                    Constants.Common.AccountType.CLIENT_ACCOUNT_ID,
                    messageStr2,
                    Constants.Message.ReadFlg.NOT_READ,
                    null,
                    (byte)1,
                    null,
                    null
            );

            messageEntity = messageRepository.save(messageEntity);
            messageSettlementEntity = messageRepository.save(messageSettlementEntity);
            entity.setMessageId(messageSettlementEntity.getId());
            entity.setMessage(messageSettlementEntity);

        }else if(entity.getOffer() != null && status == (byte)1){ //指名オファーかつキャストが承認
            Offer offer = getOffer(entity.getOffer().getId());
            String messageStr2 = "[事務局からのお知らせ]\n\n増額報酬の決済を行ってください。";
            if(offer.getSettlementOrderId() == null){
                offer.setStatus((byte)8); // 増額を承認したことで、指名オファーを受ける
                offer.setIncreaseFlag(entity.isIncreaseFlag());
                offer.setAddFee(entity.getAddFee());
                offer.setIncreaseCondition(entity.getIncreaseCondition());
                offerRepository.save(offer);
                messageStr2 = "[事務局からのお知らせ]\n\n増額条件をキャストが了承しました。\n判定ボタンから合否判定の上、決済へ進んでください。";
            }

            Message messageEntity = new Message(
                    offer,
                    offer.getTalent().getUserId(),
                    AccountType.SUBSCRIBER_ACCOUNT_ID,
                    now,
                    offer.getUserBySubmitterId().getId(),
                    Constants.Common.AccountType.CLIENT_ACCOUNT_ID,
                    messageStr,
                    Constants.Message.ReadFlg.NOT_READ,
                    null,
                    (byte)0,
                    null,
                    null
            );

            Message messageSettlementEntity = new Message(
                    offer,
                    1,
                    AccountType.ADMIN_ACCOUNT_ID,
                    now,
                    offer.getUserBySubmitterId().getId(),
                    Constants.Common.AccountType.CLIENT_ACCOUNT_ID,
                    messageStr2,
                    Constants.Message.ReadFlg.NOT_READ,
                    null,
                    (byte)1,
                    null,
                    null
            );

            messageEntity = messageRepository.save(messageEntity);
            messageSettlementEntity = messageRepository.save(messageSettlementEntity);
            entity.setMessageId(messageSettlementEntity.getId());
            entity.setMessage(messageSettlementEntity);

        }else if(entity.getSubscriber() != null && status == (byte)2){ //募集オファーかつキャストが拒否
            Subscriber subscriber = getSubscriber(entity.getSubscriber().getId());
            Message messageEntity = new Message(
                    subscriber,
                    subscriber.getModel().getUserId(),
                    AccountType.SUBSCRIBER_ACCOUNT_ID,
                    now,
                    subscriber.getJob().getClientId(),
                    Constants.Common.AccountType.CLIENT_ACCOUNT_ID,
                    messageStr,
                    Constants.Message.ReadFlg.NOT_READ,
                    null,
                    (byte)0,
                    null,
                    null
            );
            messageEntity = messageRepository.save(messageEntity);

        }else if(entity.getOffer() != null && status == (byte)2){ //指名オファーかつキャストが拒否
            Offer offer = getOffer(entity.getOffer().getId());
            Message messageEntity = new Message(
                    offer,
                    offer.getTalent().getUserId(),
                    AccountType.SUBSCRIBER_ACCOUNT_ID,
                    now,
                    offer.getUserBySubmitterId().getId(),
                    Constants.Common.AccountType.CLIENT_ACCOUNT_ID,
                    messageStr,
                    Constants.Message.ReadFlg.NOT_READ,
                    null,
                    (byte)0,
                    null,
                    null
            );
            messageEntity = messageRepository.save(messageEntity);

        }
        entity.setCastAcknowledgmentFlag(status);
        increaseRemunerationRepository.save(entity);

        return true;
    }

    public boolean updateSubscriberWorkEndDatetime(long subscriberId,int jobType,Date workEndDatetime,String remarks){
        if(jobType == 0){
            Subscriber subscriber = subscriberRepository.findById(subscriberId).orElse(null);
            subscriber.setWorkEndDatetime(workEndDatetime);
            subscriber.setRemarks(remarks);
            subscriberRepository.save(subscriber);
        }else if(jobType == 1){
            Offer offer = offerRepository.findById(subscriberId).orElse(null);
            offer.setWorkEndDatetime(workEndDatetime);
            offer.setRemarks(remarks);
            offerRepository.save(offer);
        }
        return true;
    }

    public boolean updateSettlementOrderRemarks(long id, String remarks) {
    	SettlementOrder order = settlementOrderRepository.findById(id).orElse(null);
    	order.setRemarks(remarks);
    	settlementOrderRepository.save(order);
    	return true;
    }

    public Integer calcCastServiceCommission(Integer appearanceFee, Integer addFee, Boolean increaseFlag, Date jobRegisterDatetime) {
        SettlementConfig config = settlementConfigRepository.limitOneByJobRegisterDatetimeOrderByStartDatetimeAndIdDesc(Constants.SettlementConfig.Status.ADMIN.get(), jobRegisterDatetime);
        double ratio = Double.parseDouble(config.getCastServiceCommissionRatio() != null ? config.getCastServiceCommissionRatio() : "0.0");
        if (increaseFlag) {
            return (int)((appearanceFee + addFee) * ratio);
        } else {
            return (int)((appearanceFee - addFee) * ratio);
        }
    }

    public boolean adaptedServiceCommissionCheck(SubscriberDto subscriberDto, byte jobType, Date jobRegisterDatetime) {
    	//応募者情報がある場合（応募済）
        if (Objects.nonNull(subscriberDto)) {
            //CCサービス利用料が発生する場合は、true
            if (subscriberDto.getCastServiceCommission() != null && subscriberDto.getCastServiceCommission() > 0) {
                return true;
            } else {
            	return false;
            }
        //応募者情報がない場合（応募未）
        } else {
            SettlementConfig config = settlementConfigRepository.limitOneByJobRegisterDatetimeOrderByStartDatetimeAndIdDesc(Constants.SettlementConfig.Status.ADMIN.get(), jobRegisterDatetime);
            Double ratio = new Double(config.getCastServiceCommissionRatio() != null ? config.getCastServiceCommissionRatio() : "0.0");
            //募集オファーで、かつCCサービス手数料割合が0より大きい場合は、true
            if (jobType == 0 && ratio.compareTo(new Double(0.0d)) == 1) {
                return true;
            } else {
                return false;
            }
        }
    }

	/**
	 * 事務局: 支払調書用リスト
	 *
	 * @param pageNumber      ページ番号 (0開始)
	 * @param pageSize        ページあたりのアイテム数
	 * @param companyName     検索対象カラム-社名
	 * @param kanaCompanyName 検索対象カラム‐社名（カナ）
	 * @param companyAddress  検索対象カラム‐アドレス
	 * @param agentCode　　　　　   検索対象カラム‐所属
	 * @param searchValue     検索キーワード
	 * @param sortColumn      ソート列
	 * @param order           ソート順
	 * @return クライアントリスト
	 */
	public Page<AdminPaymentRecordDto> getPaymentRecordPage(int pageNumber, int pageSize, String profileCode, String sort, String order) {

		Pageable pageRequest = new PageRequest(pageNumber, pageSize);
		Page<AdminPaymentRecordDto> result = adminPaymentRecordPagingRepository.findRecord(pageRequest, profileCode, sort, order);

		return result;
	}

	public void addAdminPaymentRecord(List<String> csvRow) throws ParseException {

		for (String row : csvRow){
            String[] columns = CsvReaderUtil.splitLineWithComma(row);

            String name = columns[1];
            if (name != null && !name.equals("")) {

				// check to update
				String profileCode = columns[0];
				String paymentYear = columns[36];
				String eraName = columns[35];
				AdminPaymentRecord record = adminPaymentRecordRepository.findOneByProfileCodeAndEraNameAndPaymentYear(profileCode, eraName, paymentYear);


				if (record == null) {
//					AdminPaymentRecord record = new AdminPaymentRecord(
					record = new AdminPaymentRecord(
							columns[0],
							columns[1],
							columns[2],
							columns[3],
							columns[4],
							columns[5],
							columns[6],
							columns[7],
							columns[8],
							columns[9],
							columns[10],
							columns[11],
							columns[12],
							columns[13],
							columns[14],
							columns[15],
							columns[16],
							columns[17],
							columns[18],
							columns[19],
							columns[20],
							columns[21],
							columns[22],
							columns[23],
							columns[24],
							columns[25],
							columns[26],
							columns[27],
							columns[28],
							columns[29],
							columns[30],
							columns[31],
							columns[32],
							columns[33],
							columns[34],
							columns[35],
							columns[36],
							columns[37],
							columns[38],
							columns[39],
							columns[40],
							columns[41],
							columns[42],
							columns[43],
							(byte)1,	// 有効
							new Timestamp(System.currentTimeMillis()),
							new Timestamp(System.currentTimeMillis())
					);


				} else {
					// update
					record.setName(columns[1]);
					record.setAddress(columns[2]);
					record.setPart1(columns[3]);
					record.setPart2(columns[4]);
					record.setPart3(columns[5]);
					record.setPart4(columns[6]);
					record.setPart5(columns[7]);
					record.setDetail1(columns[8]);
					record.setDetail2(columns[9]);
					record.setDetail3(columns[10]);
					record.setDetail4(columns[11]);
					record.setDetail5(columns[12]);
					record.setPayment1(columns[13]);
					record.setPayment2(columns[14]);
					record.setPayment3(columns[15]);
					record.setPayment4(columns[16]);
					record.setPayment5(columns[17]);
					record.setPayment6(columns[18]);
					record.setPayment7(columns[19]);
					record.setPayment8(columns[20]);
					record.setPayment9(columns[21]);
					record.setPayment10(columns[22]);
					record.setSource1(columns[23]);
					record.setSource2(columns[24]);
					record.setSource3(columns[25]);
					record.setSource4(columns[26]);
					record.setSource5(columns[27]);
					record.setSource6(columns[28]);
					record.setSource7(columns[29]);
					record.setSource8(columns[30]);
					record.setSource9(columns[31]);
					record.setSource10(columns[32]);
					record.setSummary(columns[33]);
					record.setMyNumber(columns[34]);
					record.setEraName(columns[35]);
					record.setPaymentYear(columns[36]);
					record.setAdminName(columns[37]);
					record.setAdminAddress(columns[38]);
					record.setAdminTel(columns[39]);
					record.setAdminCorporateNumber(columns[40]);
					record.setTaxOfficeNumber(columns[41]);
					record.setReferenceNumber(columns[42]);
					record.setDocumentType(columns[43]);
					record.setUpdated(new Timestamp(System.currentTimeMillis()));
				}

				adminPaymentRecordRepository.save(record);
            }
		}
	}

	private Boolean validatePaymentStatement(String[] rowData) {
		boolean validateProfileCode = ValidateCSVData.isProfileCodeFormat(rowData[0]);
		boolean validatePaymentDate = ValidateCSVData.isDate(rowData[1]);
		boolean validateSettlementId = ValidateCSVData.isNumber(rowData[2]) && ValidateCSVData.isHalfWidthCharacters(rowData[2]);
		boolean validatePaymentAmount = ValidateCSVData.isNumber(rowData[3]) && ValidateCSVData.isHalfWidthCharacters(rowData[3]);
		boolean validateTaxAmount = ValidateCSVData.isNumber(rowData[4]) && ValidateCSVData.isHalfWidthCharacters(rowData[4]);
		boolean validateCCUsageFee = ValidateCSVData.isNumber(rowData[5]) && ValidateCSVData.isHalfWidthCharacters(rowData[5]);

		return validateProfileCode && validatePaymentDate && validateSettlementId && validateTaxAmount && validateCCUsageFee && validatePaymentAmount;
	}

	public Integer addAdminPaymentStatement(List<String> csvRow) throws ParseException {

		//Payment data start from row 2
		Integer rowNum = 2;
		for (String row : csvRow) {
			String[] columns = CsvReaderUtil.splitLineWithComma(row);
			if (columns.length != 6) {
				return  rowNum;
			}

			Boolean checkProfileCode = checkRequiredField(columns[0]);
			Boolean checkPaymentDate = checkRequiredField(columns[1]);
			Boolean checkSettlementId = checkRequiredField(columns[2]);
			Boolean validateData = validatePaymentStatement(columns);

			if (checkProfileCode && checkPaymentDate && checkSettlementId && validateData) {
				Date paymentDate = DateUtils.parseDate(columns[1],"yyyy/M/dd");
				Long settlementId = Long.parseLong(columns[2]);
				CastPaymentStatement oldRecord = castPaymentStatementRepository.findPaymentDetailByProfileCodeAndPaymentDateAndVersion(columns[0], paymentDate, settlementId, (byte) 1);
				if (oldRecord != null) {
					oldRecord.setPaymentAmount((columns[3] == null || columns[3].isEmpty() || columns[3].trim().isEmpty()) ? 0 : Long.parseLong(columns[3]));
					oldRecord.setWithholdingTaxAmount((columns[4] == null || columns[4].isEmpty() || columns[4].trim().isEmpty()) ? 0 : Long.parseLong(columns[4]));
					oldRecord.setCcServiceUsageFee((columns[5] == null || columns[5].isEmpty() || columns[5].trim().isEmpty()) ? 0 : Long.parseLong(columns[5]));
					oldRecord.setVersion((byte) 1);
					castPaymentStatementRepository.save(oldRecord);
				} else {
					CastPaymentStatement record = new CastPaymentStatement(
							columns[0],
							DateUtils.parseDate(columns[1], "yyyy/M/dd"),
							Long.parseLong(columns[2]),
							(columns[3] == null || columns[3].isEmpty() || columns[3].trim().isEmpty()) ? 0 : Long.parseLong(columns[3]),
							(columns[4] == null || columns[4].isEmpty() || columns[4].trim().isEmpty()) ? 0 : Long.parseLong(columns[4]),
							(columns[5] == null || columns[5].isEmpty() || columns[5].trim().isEmpty()) ? 0 : Long.parseLong(columns[5]),
							new Date(),
							(byte) 1
					);

					castPaymentStatementRepository.save(record);
				}
			} else {
				return rowNum;
			}
			rowNum ++;
		}

		return 0;
	}

	private Boolean checkRequiredField(String field) {
		return field != null && !field.isEmpty() && !field.trim().isEmpty();
	}

	private Boolean validatePaymentMonthRowData(String[] rowData) {
		boolean validateProfileCode = ValidateCSVData.isProfileCodeFormat(rowData[0]);
		boolean validatePaymentDate = ValidateCSVData.isDate(rowData[1]);
		boolean validatePaymentAmount = ValidateCSVData.isNumber(rowData[2]) && ValidateCSVData.isHalfWidthCharacters(rowData[2]);
		boolean validateTaxAmount = ValidateCSVData.isNumber(rowData[3]) && ValidateCSVData.isHalfWidthCharacters(rowData[3]);
		boolean validateCCUsageFee = ValidateCSVData.isNumber(rowData[4]) && ValidateCSVData.isHalfWidthCharacters(rowData[4]);
		boolean validateTransferFee = ValidateCSVData.isNumber(rowData[5]) && ValidateCSVData.isHalfWidthCharacters(rowData[5]);
		boolean validateAccountNumber = ValidateCSVData.isNumber(rowData[9]) && ValidateCSVData.isHalfWidthCharacters(rowData[9]);
		boolean validateAccountName = ValidateCSVData.isHalfWidthCharacters(rowData[10]);

		return validateProfileCode && validatePaymentDate && validatePaymentAmount && validateTaxAmount && validateCCUsageFee && validateTransferFee && validateAccountNumber && validateAccountName;
	}

	public Integer addAdminPaymentStatementMonth(List<String> csvRow) throws ParseException {

		//Payment data start from row 2
		Integer rowNum = 2;
		for (String row : csvRow){
			String[] columns = CsvReaderUtil.splitLineWithComma(row);
			if (columns.length != 11) {
				return  rowNum;
			}

				Boolean checkProfileCode = checkRequiredField(columns[0]);
				Boolean checkPaymentDate = checkRequiredField(columns[1]);
				Boolean checkBankName = checkRequiredField(columns[6]);
				Boolean checkBranchName = checkRequiredField(columns[7]);
				Boolean checkDepositItem = checkRequiredField(columns[8]);
				Boolean checkAccountNumber = checkRequiredField(columns[9]);
				Boolean checkAccountHolderNameKana = checkRequiredField(columns[10]);
				Boolean validateData = validatePaymentMonthRowData(columns);
				CastPaymentStatementMonth record = null;

				if (checkProfileCode && checkPaymentDate && checkBankName && checkBranchName && checkDepositItem && checkAccountNumber && checkAccountHolderNameKana && validateData) {
					Date paymentDate = DateUtils.parseDate(columns[1],"yyyy/M/dd");
					//Use calendar class instead of date.getMonth and date.getYear
					Calendar cal = Calendar.getInstance();
					cal.setTime(paymentDate);
					CastPaymentStatementMonth oldRecord = castPaymentStatementMonthRepository.findPaymentMonthDetailByProfileCodeAndPaymentMonthAndVersion(columns[0], paymentDate, (byte) 1);
					if (oldRecord != null) {
						//Update record
						oldRecord.setPaymentDate(DateUtils.parseDate(columns[1],"yyyy/M/dd"));
						oldRecord.setSumPaymentAmount((columns[2] == null || columns[2].isEmpty() || columns[2].trim().isEmpty()) ? 0 : Long.parseLong(columns[2]));
						oldRecord.setSumWithholdingTaxAmount((columns[3] == null || columns[3].isEmpty() || columns[3].trim().isEmpty()) ? 0 : Long.parseLong(columns[3]));
						oldRecord.setSumCCServiceUsageFee((columns[4] == null || columns[4].isEmpty() || columns[4].trim().isEmpty()) ? 0 : Long.parseLong(columns[4]));
						oldRecord.setTransferFee((columns[5] == null || columns[5].isEmpty() || columns[5].trim().isEmpty()) ? 0 : Long.parseLong(columns[5]));
						oldRecord.setBankName(columns[6]);
						oldRecord.setBranchName(columns[7]);
						oldRecord.setDepositItem(columns[8]);
						oldRecord.setAccountNumber(columns[9]);
						oldRecord.setAccountHolderNameKana(columns[10]);
						oldRecord.setRegisterDatetime(new Date());
						oldRecord.setVersion((byte) 1);
						castPaymentStatementMonthRepository.save(oldRecord);
					} else {
						record = new CastPaymentStatementMonth(
								columns[0],
								paymentDate,
								(columns[2] == null || columns[2].isEmpty() || columns[2].trim().isEmpty()) ? 0 : Long.parseLong(columns[2]),
								(columns[3] == null || columns[3].isEmpty() || columns[3].trim().isEmpty()) ? 0 : Long.parseLong(columns[3]),
								(columns[4] == null || columns[4].isEmpty() || columns[4].trim().isEmpty()) ? 0 : Long.parseLong(columns[4]),
								(columns[5] == null || columns[5].isEmpty() || columns[5].trim().isEmpty()) ? 0 : Long.parseLong(columns[5]),
								columns[6],
								columns[7],
								columns[8],
								columns[9],
								columns[10],
								new Date(),
								(byte) 1
						);

						castPaymentStatementMonthRepository.save(record);

					}
				} else {
					return rowNum;
				}
				rowNum ++;
		}
		return 0;
	}

	public Page<CastPaymentStatementMonthDto> getPaymentStatementMonthPage(int pageNumber, int pageSize, String profileCode, String sort, String order) {

		Pageable pageRequest = new PageRequest(pageNumber, pageSize);

		if (profileCode == "") {
			profileCode = null;
		}

		return adminPaymentStatementMonthPagingRepository.findRecord(pageRequest, profileCode, sort, order);
	}

	public Page<OrganizerPaymentStatementMonthDto> getOrganizationPaymentStatementMonthPage(int pageNumber, int pageSize, String keyword, boolean searchName, boolean searchAgencyCode, String sort, String order) {

		Pageable pageRequest = new PageRequest(pageNumber, pageSize);

		return adminOrganizerPaymentStatementMonthPagingRepository.findRecord(pageRequest, keyword, searchName, searchAgencyCode, sort, order);
	}

    public boolean settlmentUpdateFee(long id,CreditCardForm credit) throws MessagingException {
        IncreaseRemuneration entity = increaseRemunerationRepository.findByMessageId(id);
        SettlementOrder settlementOrder;
        SettlementOrderDto dto;
        if (entity.getSubscriber() != null) {
            settlementOrder = settlementOrderRepository.findById(entity.getSubscriber().getSettlementOrderId()).orElse(null);
            //決済金額を計算
            dto = settlementOrderService.updateCalculateJob(entity.getSubscriber().getId(), entity, id);
            dto.setJobType(0);
            dto.setJob(new JobDto(entity.getSubscriber().getJob()));
        } else {
            settlementOrder = settlementOrderRepository.findById(entity.getOffer().getSettlementOrderId()).orElse(null);
            //決済金額を計算
            dto = settlementOrderService.updateCalculateOffer(entity.getOffer().getId(), entity, id);
            dto.setJobType(1);
            dto.setJob(new JobDto(entity.getOffer().getJob()));
        }
        SettlementOrderDto updateDto = dto;
        updateDto.setTransactionDatetime(new Date());
        updateDto.setIncreaseType(entity.getIncreaseType());

		if (settlementOrder.getJob().getClient().getUser().getTypeId() == Constants.Common.AccountType.ORGANIZER_ACCOUNT_ID) {
			updateDto.setStatus((byte) 2);
		}

        if (credit.getCreditCompanyName().equals("INVOICE")) { //請求書決済の場合
            updateDto.setPaymentType((byte) 2);
            updateDto.setAccountType((byte) 0);
            addSettlementOrder(updateDto, true);
            dto.setId(updateDto.getId());
            entity.setUpdateOrderId(updateDto.getId());
        } else { //カード決済の場合
            updateDto.setPaymentType((byte) 1);
            updateDto.setAccountType((byte) 1);
            updateDto.setCreditCompanyName(credit.getCreditCompanyName());
            addSettlementOrder(updateDto, true);
            dto.setId(updateDto.getId());
            entity.setUpdateOrderId(updateDto.getId());
            //決済処理を行う
            SettlementOrderDto dto2 = settlementOrderService.updateOrder(entity, dto, credit);
        }
		// 増額決済完了通知メール送信
		settlementOrderService.sendSettlementNotification(dto);

        //報酬増額量の合計と報酬増額を含めた合計金額をDBに保存
        if (settlementOrder.getAddSettlementFeeTotal() != null) {
            settlementOrder.setAddSettlementFeeTotal(settlementOrder.getAddSettlementFeeTotal() + entity.getAddFee());
        } else {
            settlementOrder.setAddSettlementFeeTotal((long) entity.getAddFee());
        }
        if (settlementOrder.getAddSettlementInvoiceTotal() != null) {
            settlementOrder.setAddSettlementInvoiceTotal(settlementOrder.getAddSettlementInvoiceTotal() + dto.getInvoiceAmount());
        } else {
            settlementOrder.setAddSettlementInvoiceTotal((long) dto.getInvoiceAmount());
        }
        settlementOrderRepository.save(settlementOrder);

        entity.setCompleteSettlementFlag((byte)1);
        increaseRemunerationRepository.save(entity);
        return true;
    }

    /**
     * 事務局: 増額一覧取得
     */
    public Page<IncreaseRemunerationListDto> getSettlementOrdersPage(
            final int pageNumber,
            final int pageSize,
            Byte paymentTiming,
            String sortColumn,
            String sortOrder,
            Byte approvalStatus) {

        PageRequest pageRequest =  new PageRequest(pageNumber, pageSize);
        if(sortOrder == null){
            sortOrder = "desc";
        }

        List<Byte> paymentTimingList = new ArrayList<>();
        if(paymentTiming == null)paymentTiming = 2;
        if(paymentTiming == 0 || paymentTiming == 1){
            paymentTimingList.add(paymentTiming);
        }else {
            paymentTimingList.add((byte)0);
            paymentTimingList.add((byte)1);
        }

        Page<IncreaseRemunerationListDto> findByList = increaseRemunerationPagingRepository.findByList(paymentTimingList, sortColumn, sortOrder, approvalStatus, pageRequest);
        return findByList;
    }

    public boolean isOpenIncreaseRemuneration(long id, int jobType) {
        // 報酬増額申請可否のフラグ
        boolean value = false;
        // 案件が決済済かどうか
        boolean isSelled = false;

        if (jobType == 0) {
            // 募集オファーの応募者
            Subscriber subscriber = subscriberRepository.findById(id).orElse(null);
            // 決済済（決済IDがnullでない）ときは、決済後増額申請ができる
            if (subscriber.getSettlementOrderId() != null) {
                value = true;
                isSelled = true;
            }
        } else {
            Offer offer = offerRepository.findById(id).orElse(null);
            if (offer != null && offer.getStatus() != null) {
                //offerは、オファーステータスが「10:成立（決済済）」は、決済後増額申請ができる
                if (offer.getStatus() == (byte)10) {
                    value = true;
                    isSelled = true;
                }
            }
        }

        //上記処理で増額申請が可能であった場合、現在進行中の報酬増額申請の有無を判定する
        if (value == true) {
            List<IncreaseRemuneration> irList = null;
            if (jobType == 0) {
                irList = increaseRemunerationRepository.findByListBySubscriberId(id);
            } else {
                irList = increaseRemunerationRepository.findByListByOfferId(id);
            }
            if (irList != null && irList.size() > 0) {
                for (IncreaseRemuneration ir : irList) {
                    // 進行中の報酬増額申請がある場合は、増額申請できない
                    if (ir.getAdminApprovalFlag() == (byte)0 || (ir.getAdminApprovalFlag() == (byte)1 && ir.getCastAcknowledgmentFlag() == (byte)0)) {
                        return false;
                    // 案件が決済前で、キャスト了承済の報酬増額がある場合は、増額申請できない
                    } else if (isSelled == false && ir.getCastAcknowledgmentFlag() == (byte)1) {
                        return false;
                    }
                }
            }
        }

        return value;
    }

    public boolean isNegotiationFlag(long offerId) {
        List<IncreaseRemuneration> irList = increaseRemunerationRepository.findByListByOfferId(offerId);
        if (irList != null && irList.size() > 0) {
            for (IncreaseRemuneration ir : irList) {
                // 指名オファーで、adminが「1:了承済」で、castが「0:未承認」の増額申請がある場合は、増額交渉中と判定
                if (ir.getAdminApprovalFlag() == (byte)1 && ir.getCastAcknowledgmentFlag() == (byte)0) {
                    return true;
                }
            }
        }
        return false;
    }

    public boolean cancelIncreaseRemuneration(long id) {
        IncreaseRemuneration entity = increaseRemunerationRepository.findById(id).orElse(null);
        // 決済前増額でキャスト了承済みの場合は、subscriberまたはofferのincreaseCondition、increaseFlag、addFeeをnullに更新
        if (entity.getPaymentTiming() == (byte)0 && entity.getCastAcknowledgmentFlag() == (byte)1) {
            if (entity.getSubscriber() != null) {
                Subscriber subscriber = entity.getSubscriber();
                subscriber.setIncreaseCondition(null);
                subscriber.setIncreaseFlag(null);
                subscriber.setAddFee(null);
                entity.setSubscriber(subscriberRepository.save(subscriber));
            } else if (entity.getOffer() != null) {
                Offer offer = entity.getOffer();
                offer.setIncreaseCondition(null);
                offer.setIncreaseFlag(null);
                offer.setAddFee(null);
                entity.setOffer(offerRepository.save(offer));
            }
        }

        // メッセージを登録
        String message = "[事務局からのお知らせ]\n増額を取り下げました。\n内容についてご連絡する場合がございます。";
        if (entity.getSubscriber() != null) {
            Long clientId = entity.getSubscriber().getJob().getClient().getUserId();
            Message messageEntity = new Message(entity.getSubscriber(),1,AccountType.ADMIN_ACCOUNT_ID,new Date(),clientId,Constants.Common.AccountType.CLIENT_ACCOUNT_ID,message,Constants.Message.ReadFlg.NOT_READ,null,(byte)0,null,null);
            messageRepository.save(messageEntity);
        } else if (entity.getOffer() != null) {
            Long clientId = entity.getOffer().getUserBySubmitterId().getId();
            Message messageEntity = new Message(entity.getOffer(),1,AccountType.ADMIN_ACCOUNT_ID,new Date(),clientId,Constants.Common.AccountType.CLIENT_ACCOUNT_ID,message,Constants.Message.ReadFlg.NOT_READ,null,(byte)0,null,null);
            messageRepository.save(messageEntity);
        }

        // 事務局承認フラグを「3:取下げ」に更新
        entity.setAdminApprovalFlag((byte)3);
        entity = increaseRemunerationRepository.save(entity);
        return true;
    }

    public Page<IncreaseRemunerationListDto> getIncreaseRemunerationListPage(int pageNumber, int pageSize, long jobId) {
        PageRequest pageRequest =  new PageRequest(pageNumber, pageSize);

        List<IncreaseRemunerationListDto> dtoList = new ArrayList<>();

        dtoList = increaseRemunerationRepository.findByListByJobId(jobId).stream().map(dto -> new IncreaseRemunerationListDto(dto)).collect(Collectors.toList());

        int start = (int) pageRequest.getOffset();
        int end = (start + pageRequest.getPageSize()) > dtoList.size() ? dtoList.size() : (start + pageRequest.getPageSize());
        return new PageImpl<IncreaseRemunerationListDto>(dtoList.subList(start, end), pageRequest, dtoList.size());
    }

    public Message saveMessage(Message messageEntity) {
        return messageRepository.save(messageEntity);
    }

	public MessageLight saveMessageLight(MessageLight messageEntity) {
		return messageLightRepository.save(messageEntity);
	}

	/**
	 *
	 * @return
	 */
	public List<Genre> getAllGenres() {
		return genreRepository.findAllByOrderByOrderAsc();
	}

	public OfferItem getOfferItem(Long jobId) {
		return offerItemRepository.findOfferItemByJobId(jobId);
	}

	public List<JobsForModelDto> searchCastRecommendJobs(Long userId, String profileCode, int listSize) {
		Model model = modelRepository.findActiveModel(profileCode).get();
		Long organizerId = model.getOrganizerId() == null ? 0 : model.getOrganizerId();
		List<String> castGenreList = new ArrayList<String>();
		for (CastGenreRelation entity : model.getCastGenreList()) {
			castGenreList.add(new Long(entity.getGenreId()).toString());
		}
		List<Integer> offerTypeList = GenreMappingUtil.getOfferTypeListFromCastGenreRelationList(castGenreList);

		List<Integer> regionList = PrefectureHandler.getRegionListByPrefectureIds(model.getWishWorkPrefectureId());
		List<Integer> prefectureIdList = new ArrayList<Integer>();
		if (Objects.nonNull(regionList)) {
			for (Integer regionValue : regionList) {
				int[] array = Constants.Job.getPrefectureIdList(regionValue);
				for (int i = 0; i < array.length; i++) {
					prefectureIdList.add(array[i]);
				}
			}
		}

		Long age = null;
		if (model.getBirthdate() != null) {
			LocalDate birthday = model.getBirthdate().toLocalDate();
            age = ChronoUnit.YEARS.between(birthday, LocalDate.now());
            if (age<0) age = null;
        }
		Byte genderNum = null;
		String gender = model.getGender();
		if("female".equals(gender))genderNum = (byte)1;
		if("male".equals(gender))genderNum = (byte)2;

        return searchCastRecommendJobsRepository.getCastRecommendJobs(profileCode, model.getAgencyCode(), offerTypeList, prefectureIdList, listSize, genderNum, age, organizerId, userId);
	}

	public void updateCastGenreList(List<Long> newList, Model model) {
		Timestamp timestamp = new Timestamp(new Date().getTime());
		List<CastGenreRelation> oldList = model.getCastGenreList();
		List<Long> deleteList = new ArrayList<Long>();
		List<CastGenreRelation> addList = new ArrayList<CastGenreRelation>();

		//削除リスト作成
		for (CastGenreRelation old : oldList) {
			boolean isExist = false;
			for (Long id : newList) {
				if (id != null && id.equals(new Long(old.getGenreId()))) {
					isExist = true;
				}
			}
			if (!isExist) {
				deleteList.add(new Long(old.getId()));
			}
		}
		//新規登録リスト作成
		for (Long id : newList) {
			boolean isExist = false;
			for (CastGenreRelation old : oldList) {
				if (id != null && id.equals(new Long(old.getGenreId()))) {
					isExist = true;
				}
			}
			if (!isExist) {
				addList.add(new CastGenreRelation(model.getUserId(), id, timestamp));
			}
		}

		//削除
		for (Long id : deleteList) {
			castGenreRelationRepository.deleteById(id);
		}
		//新規登録
		for (CastGenreRelation entity : addList) {
			castGenreRelationRepository.save(entity);
		}
	}

	public void updateCastProfile01(long id, List<Long> newList) {
		Model model = getModel(id);
		updateCastGenreList(newList, model);
		//deleteを有効にするため、親テーブルのmodelも空更新
		model.setCastGenreList(null);
		modelRepository.save(model);
	}

	public int numReportSubscriberForJobId(long jobId) {
		return reportRepository.numReportSubscriberForJobId(jobId);
	}

	public int numReportOffer(long offerId) {
		return reportRepository.numReportOffer(offerId);
	}

	public List<JobMail> getJobByRecruitmentStartTimeZones (String startPointDate, String endPointDate) {
        return jobMailRepository.getJobByRecruitmentStartTimeZone(startPointDate, endPointDate);
    }

	/**
	 * production経由のclient用おすすめキャスト取得
	 * @param clientId
	 * @param pageNumber
	 * @param pageSize
	 * @return Page<RecommendCastDto>
	 */
	public Page<RecommendCastDto> getRecommendCasts(long clientId, int pageNumber, int pageSize) {
		Pageable pageRequest = new PageRequest(pageNumber, pageSize);
		Client entity = clientRepository.findById(clientId).orElse(null);
		String agencyCode = null;
		if (entity != null) {
			Agency agency = entity.getAgency();
			if (agency != null) {
				agencyCode = agency.getAgencyCode();
			}
		}
		return productionRecommendCastsRepository.findProductionRecommendCasts(pageRequest, agencyCode);
	}

	/**
	 * production経由のclient判定
	 * @return boolean
	 */
	public boolean isProductionRecommendCast(Client client) {
		boolean result = false;
		if (client != null) {
			Agency agency = client.getAgency();
	        if (agency != null && agency.getLinkedProductionCode() != null) {
	        	result = true;
	        }
		}
		return result;
	}

	/**
	 * 指名オファーの評価
	 * @param userId
	 * @param evaluation
	 * @param limit
	 * @return
	 */
	public List<OfferProfile> getOfferAtProfile(long userId, byte evaluation, byte limit) {
		return offerProfileRepository.findOfferProfile(userId, evaluation, limit);
	}

	public List<OfferProfile> getSubscriberAtProfile(long userId, byte evaluation, byte limit) {
		return offerProfileRepository.findSubscriberProfile(userId, evaluation, limit);
	}

	public MyNumber registerMyNumber(MyNumberForm form) {

		MyNumber entity = new MyNumber();
		entity.setName(form.getName());
		entity.setProfileCode(form.getProfileCode());
		entity.setImage1(form.getImage1());
		entity.setImage2(form.getImage2());
		entity.setImage3(form.getImage3());
		entity.setImage4(form.getImage4());

		MyNumber registered = myNumberRepository.save(entity);

		return registered;
	}

	public List<JobAlertDto> getJobAlerList(String profileCode, long userId) {
		List<JobAlertDto> dtoList = jobAlertRepository.getJobAlertList(profileCode, userId);
		return dtoList;
	}

	public List<TodoForCastDto> getTodoList(String profileCode,long userId){

		List<TodoForCastDto> todoDtoList = new ArrayList<TodoForCastDto>();

		// プロフィール未完成アラート
		if(this.isProfileTodoEnabled(userId)){
			todoDtoList.add(new TodoForCastDto((
				byte)1,
				"プロフィールを完成させよう",
				"プロフィールを充実させましょう",
				"/cast/profile/profile",
				"/images/model/todo/todo_image01.png",
				null,
	            "",
	            ""
			));
		}

		// 初回応募催促アラート
		long subscribCount = subscriberLightRepository.countByProfileCode(profileCode);
		if(subscribCount == 0){
			todoDtoList.add(new TodoForCastDto((
				byte)1,
				"まずは応募してみよう",
				"気になるオファーがあれば条件を確認して応募してみましょう",
				"/cast/job/search\\?genre=&region=",
				"/images/model/todo/todo_image01.png",
				null,
	            "",
	            ""
			));
		}

		// SNS情報未登録アラート
		if(this.isSnsTodoEnabled(userId)){
			todoDtoList.add(new TodoForCastDto((
				byte)1,
				"SNSを登録しよう",
				"フォロワー数などSNS情報を登録すると合格率アップ！",
				"/cast/profile/profile#setting-sns",
				"/images/model/todo/todo_image01.png",
				null,
	            "",
	            ""
			));
		}

		// 案件開始前アラート（お仕事の日が近づいています）ソート：稼働日降順
		List<JobAlertDto> jobAlertsList = this.getJobAlerList(profileCode, userId);
		List<TodoForCastDto> jobAlerts = (jobAlertsList.size() > 0) ? jobAlertsList.stream().map(TodoForCastDto::new).collect(Collectors.toList()) : null;
		if(jobAlerts != null) todoDtoList.addAll(jobAlerts);

		// 下記３種アラート　
		List<TodoForCastDto> jobTodoList = new ArrayList<TodoForCastDto>();
		// ●新着メッセージ取得(募集案件)
		List<JobForTodo> jobTodoOfMessage = jobForTodoRepository.getJobOfMessage(profileCode, userId);
		List<TodoForCastDto> jobTodoOfMessageDto = jobTodoOfMessage.stream().map(e -> new TodoForCastDto((byte)1,e)).collect(Collectors.toList());
		if(jobTodoOfMessageDto != null) jobTodoList.addAll(jobTodoOfMessageDto);
		// ●新着メッセージ取得(指名案件)
		List<JobForTodo> offerTodoOfMessage = jobForTodoRepository.getOfferOfMessage(userId);
		List<TodoForCastDto> offerTodoOfMessageDto = offerTodoOfMessage.stream().map(e -> new TodoForCastDto((byte)1,e)).collect(Collectors.toList());
		if(offerTodoOfMessageDto != null) jobTodoList.addAll(offerTodoOfMessageDto);
		// ●未完了案件取得(募集案件)
		List<JobForTodo> jobTodoOfReport = jobForTodoRepository.getJobOfReport(profileCode);
		List<TodoForCastDto> jobTodoOfReportDto = jobTodoOfReport.stream().map(e -> new TodoForCastDto((byte)2,e)).collect(Collectors.toList());
		if(jobTodoOfReportDto != null) jobTodoList.addAll(jobTodoOfReportDto);
		// ●未完了案件取得(指名案件)
		List<JobForTodo> offerTodoOfReport= jobForTodoRepository.getOfferOfReport(userId);
		List<TodoForCastDto> offerTodoOfReportDto = offerTodoOfReport.stream().map(e -> new TodoForCastDto((byte)2,e)).collect(Collectors.toList());
		if(offerTodoOfReportDto != null) jobTodoList.addAll(offerTodoOfReportDto);
		// ●新着指名案件取得
		List<JobForTodo> newOfferTodo = jobForTodoRepository.getNewOffer(userId);
		List<TodoForCastDto> newOfferTodoDto = newOfferTodo.stream().map(e -> new TodoForCastDto((byte)3,e)).collect(Collectors.toList());
		if(newOfferTodoDto != null) jobTodoList.addAll(newOfferTodoDto);
		// ソート：日付昇順
		Comparator<TodoForCastDto> jobTodoListComparator = Comparator.comparing(TodoForCastDto::getCreated, Comparator.reverseOrder());
		jobTodoList.sort(jobTodoListComparator);

		if(jobTodoList != null) todoDtoList.addAll(jobTodoList);


		return todoDtoList;
	}

	public boolean isProfileTodoEnabled(long userId) {
		boolean result = false;
		// 必須項目がModelTable上から未入力ではないか確認
		ModelLight model = modelLightRepository.findNotInputModelByUserId(userId);
		// 「お仕事希望ジャンル」が未入力ではないか確認
		Long count = castGenreRelationLightRepository.countByModelId(userId);
		if(model != null && (count != null && count > 0)){
			result = true;
		}
		return result;
	}

	public boolean isSnsTodoEnabled(long userId) {
		boolean result = false;

		Long hasEnteredOneSns = snsLightRepository.hasEnteredOneSns(userId);
		if(hasEnteredOneSns == null || hasEnteredOneSns == (long)0){
			result = true;
		}
		return result;
	}


	/**
	 * userIdからModelを取得
	 * @param usersId
	 * @return
	 */
	public Model getModelByUserId(long usersId) {
		return modelRepository.findOneByUserId(usersId);
	}


	public List<ProductionForCastListDto> getProductionForCastList(final String q) {
		return productionForCastListRepository.getProductionForCastList(q);
	}

	public List<ClientSimple> findProductionListForTag(long id) {
		return clientSimpleRepository.findProductionListForTag(id);
	}

	public Genretag findTagById(long id) {
		return genretagRepository.findTagById(id);
	}

	public Page<JobTemplateLightDto> getJobTemplatesPage(final int pageNumber, final int pageSize) {
		Pageable pageRequest = new PageRequest(pageNumber, pageSize);
		return jobTemplatePagingRepository.getJobTemplatesPage(pageRequest);
	}

	public JobTemplateDto addJobTemplate(final AdminCreateJobTemplateForm form) {
        JobTemplateDto template = form.saveEntity(jobTemplateRepository);
		return template;
	}

	public JobTemplateDto editJobTemplate(final Long id, final AdminCreateJobTemplateForm form) {
		JobTemplate entity = jobTemplateRepository.findById(id).orElse(null);
		return form.saveEntity(entity, jobTemplateRepository);
	}

	public void deleteJobTemplate(final Long id) {
		jobTemplateRepository.deleteById(id);
	}

	public JobTemplate getJobTemplate(final long id) {
		return jobTemplateRepository.findById(id).orElse(null);
	}

	//HBLAB 20210311 Get editing jobTemplate
    public JobTemplate getEditingJobTemplate(final long id) {
        return jobTemplateRepository.findEditingJobTemplate(id);
    }

	public List<JobTemplateLight> getJobTemplates(String f) {
		if (f != null && f != "") {
			return jobTemplateLightRepository.findJobTemplatesByOfferType(f);
		} else {
			return jobTemplateLightRepository.findJobTemplates();
		}
	}

	//HBLAB 20210311 Get alliance jobTemplate
    public List<JobTemplateLight> getAllianceJobTemplates(String f, Long allianceId) {
        if (f != null && f != "") {
            return jobTemplateLightRepository.findAllianceJobTemplatesByOfferType(f, allianceId);
        } else {
            return jobTemplateLightRepository.findAllianceJobTemplates(allianceId);
        }
    }

	public CastRegisterProduction getCastRegisterProduction(final Long id) {
		return castRegisterProductionRepository.findById(id).orElse(null);
	}

	public List<Genretag> getAcctiveTags() {
		return genretagRepository.acctiveTags();
	}

	public Page<AllianceListDto> getAlliancePage(final int pageNumber, final int
	pageSize) {
		Pageable pageRequest = new PageRequest(pageNumber, pageSize);
		return alliancePagingRepository.getAlliancePage(pageRequest);
	}

	public AllianceDto addAlliance(final AdminCreateAllianceForm form) {
		AllianceDto alliance = form.saveEntity(allianceRepository);
		return alliance;
	}

	public List<Alliance> getAlliances(String f) {
		return allianceLightRepository.findAlliances();
	}

	public AllianceCustom getAlliance(Long alliance_id) {
		AllianceCustom entity = allianceCustomRepository.findById(alliance_id).orElse(null);
		if (entity == null)
			entity = new AllianceCustom(alliance_id);
		return entity;
	}

	public boolean checkAdminEditAllianceCustomForm(AdminEditAllianceCustomForm form) {
		return Constants.Alliance.SHOW_CAST_FLG.containsValue(form.getShowCastFlg());
	}

	// アライアンスカスタム新規登録/編集
	public boolean adminEditAllianceCustom(final Long allianceId,final AdminEditAllianceCustomForm form) {
		Alliance entity = allianceRepository.findById(allianceId).orElse(null);
		 if (entity == null) throw new BCCEntityNotFoundException("Alliance not found. id : " + allianceId);

		if (!this.checkAdminEditAllianceCustomForm(form)) {
			throw new BCCException("AdminEditAllianceCustomForm is faulty");
		}

		AllianceCustom allianceCustomEntity = allianceCustomRepository.findById(allianceId).orElse(null);
		if (allianceCustomEntity == null) {
			allianceCustomEntity = new AllianceCustom(
				allianceId,
				form.getLogoImg(),
				form.getLoginHeaderBackgroundImg(),
				form.getLoginHeaderImg(),
				form.getLoginHeaderUrl1(),
				form.getLoginHeaderUrl2(),
				form.getLinkText1(),
				form.getLinkUrl1(),
				form.getLinkText2(),
				form.getLinkUrl2(),
				form.getLinkText3(),
				form.getLinkUrl3(),
				form.getLinkText4(),
				form.getLinkUrl4(),
				form.getLinkText5(),
				form.getLinkUrl5(),
				form.getLink2Text1(),
				form.getLink2Url1(),
				form.getLink2Text2(),
				form.getLink2Url2(),
				form.getLink2Text3(),
				form.getLink2Url3(),
				form.getLink2Text4(),
				form.getLink2Url4(),
				form.getLink2Text5(),
				form.getLink2Url5(),
				form.getHelpUrl(),
				form.getContactUrl(),
				form.getRecommendTag(),
				form.getBillingType(),
				form.getBillingName(),
				form.getBillingDisplayText(),
				form.getIdentificationCodeFlg(),
				form.getIdentificationCodeDisplayText(),
				form.getUrlInputDescription(),
				new Date(),
				form.getAgreementLinkUrl(),
				form.getAgreementLinkText(),
				form.getContactDestinationName(),
				form.getContactDestinationEmail(),
				form.getMvLink(),
				form.getShowCastFlg(),
				form.getTitle(),
				form.getDescription(),
				form.getOgTitle(),
				form.getOgDescription(),
				form.getOgImage(),
				form.getFavicon()
			);
		}else{
			allianceCustomEntity.setVersion(allianceCustomEntity.getVersion() + 1);
			EntityUtil.checkVersion(allianceCustomEntity, allianceCustomEntity.getVersion());
			if(form.getLogoImg() != null)allianceCustomEntity.setLogoImg(form.getLogoImg());
			if(form.getLoginHeaderBackgroundImg() != null)allianceCustomEntity.setLoginHeaderBackgroundImg(form.getLoginHeaderBackgroundImg());
			if(form.getLoginHeaderImg() != null)allianceCustomEntity.setLoginHeaderImg(form.getLoginHeaderImg());
			allianceCustomEntity.setLoginHeaderUrl1(form.getLoginHeaderUrl1());
			allianceCustomEntity.setLoginHeaderUrl2(form.getLoginHeaderUrl2());
			allianceCustomEntity.setLinkText1(form.getLinkText1());
			allianceCustomEntity.setLinkUrl1(form.getLinkUrl1());
			allianceCustomEntity.setLinkText2(form.getLinkText2());
			allianceCustomEntity.setLinkUrl2(form.getLinkUrl2());
			allianceCustomEntity.setLinkText3(form.getLinkText3());
			allianceCustomEntity.setLinkUrl3(form.getLinkUrl3());
			allianceCustomEntity.setLinkText4(form.getLinkText4());
			allianceCustomEntity.setLinkUrl4(form.getLinkUrl4());
			allianceCustomEntity.setLinkText5(form.getLinkText5());
			allianceCustomEntity.setLinkUrl5(form.getLinkUrl5());
			allianceCustomEntity.setLink2Text1(form.getLink2Text1());
			allianceCustomEntity.setLink2Url1(form.getLink2Url1());
			allianceCustomEntity.setLink2Text2(form.getLink2Text2());
			allianceCustomEntity.setLink2Url2(form.getLink2Url2());
			allianceCustomEntity.setLink2Text3(form.getLink2Text3());
			allianceCustomEntity.setLink2Url3(form.getLink2Url3());
			allianceCustomEntity.setLink2Text4(form.getLink2Text4());
			allianceCustomEntity.setLink2Url4(form.getLink2Url4());
			allianceCustomEntity.setLink2Text5(form.getLink2Text5());
			allianceCustomEntity.setLink2Url5(form.getLink2Url5());
			allianceCustomEntity.setHelpUrl(form.getHelpUrl());
			allianceCustomEntity.setContactUrl(form.getContactUrl());
			allianceCustomEntity.setRecommendTag(form.getRecommendTag());
			allianceCustomEntity.setBillingType(form.getBillingType());
			allianceCustomEntity.setBillingName(form.getBillingName());
			allianceCustomEntity.setBillingDisplayText(form.getBillingDisplayText());
			allianceCustomEntity.setIdentificationCodeFlg(form.getIdentificationCodeFlg());
			allianceCustomEntity.setIdentificationCodeDisplayText(form.getIdentificationCodeDisplayText());
			allianceCustomEntity.setUrlInputDescription(form.getUrlInputDescription());
			allianceCustomEntity.setAgreementLinkUrl(form.getAgreementLinkUrl());
			allianceCustomEntity.setAgreementLinkText(form.getAgreementLinkText());
			allianceCustomEntity.setContactDestinationName(form.getContactDestinationName());
			allianceCustomEntity.setContactDestinationEmail(form.getContactDestinationEmail());
			allianceCustomEntity.setMvLink(form.getMvLink());
			allianceCustomEntity.setShowCastFlg(form.getShowCastFlg());
			allianceCustomEntity.setTitle(form.getTitle());
			allianceCustomEntity.setDescription(form.getDescription());
			allianceCustomEntity.setOgTitle(form.getOgTitle());
			allianceCustomEntity.setOgDescription(form.getOgDescription());
			if(form.getOgImage() != null) allianceCustomEntity.setOgImage(form.getOgImage());
			if(form.getFavicon() != null) allianceCustomEntity.setFavicon(form.getFavicon());
		}
		if ("delete".equals(form.getLogoImg())) {
			form.setLogoImg(null);
			allianceCustomEntity.setLogoImg(null);
		}
		if ("delete".equals(form.getLoginHeaderBackgroundImg())) {
			form.setLoginHeaderBackgroundImg(null);
			allianceCustomEntity.setLoginHeaderBackgroundImg(null);
		}
		if ("delete".equals(form.getLoginHeaderImg())) {
			form.setLoginHeaderImg(null);
			allianceCustomEntity.setLoginHeaderImg(null);
		}
		if ("delete".equals(form.getOgImage())) {
			form.setOgImage(null);
			allianceCustomEntity.setOgImage(null);
		}
		if ("delete".equals(form.getFavicon())) {
			form.setFavicon(null);
			allianceCustomEntity.setFavicon(null);
		}
		allianceCustomRepository.saveAndFlush(allianceCustomEntity);


		//関連タグの更新
		if(form.getGenreTag() == "" || form.getGenreTag() == null ){
			this.adminDeleteRecommendTag(allianceId);
		}else{
			this.adminInsertRecommendTag(allianceId,form);
		}

		return true;
	}

	//アライアンス登録済み関連タグの削除
	public void adminDeleteRecommendTag(final Long entityId) {
		allianceCustomRepository.deleteAllianceGenreTag(entityId);
	}

	public AllianceProfileLimited getAllianceProfileLimited(final Long id) {
		Optional<AllianceProfileLimited> allianceProfileLimited = allianceProfileLimitedRepository.findById(id);
		return allianceProfileLimited.orElse(null);
	}

	public boolean adminAllianceEditProfileLimited(final Long entityId, final AdminEditProfileLimitedForm alliance) {
		Optional<AllianceProfileLimited> allianceProfileLimited = allianceProfileLimitedRepository.findById(entityId);
		if (allianceProfileLimited.isPresent()) {
			AllianceProfileLimited entity = allianceProfileLimited.get();
			entity.setBasicInfo(alliance.getBasicInfo());
			entity.setExclusiveInfo(alliance.getExclusiveInfo());
			allianceProfileLimitedRepository.save(entity);
		} else {
			AllianceProfileLimited entity = new AllianceProfileLimited(alliance.getAllianceId(), alliance.getBasicInfo(), alliance.getExclusiveInfo());
			allianceProfileLimitedRepository.save(entity);
		}
		return true;
	}

	//アライアンス関連タグの追加
	public void adminInsertRecommendTag(final Long entityId,final AdminEditAllianceCustomForm form) {
		AllianceGenreTagDto allianceGenreTag = new AllianceGenreTagDto();
		String[] genreTagArray = form.getGenreTag().split(",");
		// //重複したGenreTagの削除
		List<String> genreTagList = new ArrayList<String>(new HashSet<>(Arrays.asList(genreTagArray)));

		//登録済みジャンルの削除
		this.adminDeleteRecommendTag(entityId);

		//ジャンルの登録
		for (String genre_tag : genreTagList) {
			allianceCustomRepository.registerAllianceGenreTag(entityId, Long.parseLong(genre_tag));
		}
	}

	//登録済みのジャンルタグかの検証
	public boolean existsTagId(String genreTag){
		if(StringUtils.isEmpty(genreTag)) return true;
		String[] genreTagArray = genreTag.split(",");
		// //重複したGenreTagの削除
		List<String> genreTagList = new ArrayList<String>(new HashSet<>(Arrays.asList(genreTagArray)));

		//ジャンルの登録
		for(String tagId : genreTagList){
			Genretag tag = genretagRepository.findById(Long.parseLong(tagId)).orElse(null);
			if(tag == null)return false;
		}

		return true;
	}

	//アライアンス関連タグの取得
	public List<Long> getAllianceGenreTagList(final long allianceId){
		return allianceGenreTagRepository.getGenreTagListByAllianceId(allianceId);
	}

	//アライアンス決済CSV
	public List<SettlementOrderCsvDto> getSettlementOrderCsvAlliance(int alliance_id) {
		return settlementOderCsvDtoRepository.getSettlementOrderCsvAlliance(alliance_id);
	}

	//アライアンスのおすすめタグのユーザーID取得
	public List<Usergenretag> getAllianceEntityList(Long genretagId) {
		List<Usergenretag> usergenretagEntityList = usergenretagRepository.findByTagIdOnlyEnable(genretagId);
		return usergenretagEntityList;
	}

	//アライアンス関連タグの名前取得
	public List<GenreTagForListDto> getTagnameList(List<Long> genreList) {
		List<GenreTagForListDto> genretagNameList =  allianceGenreTagListRepository.findTagnameById(genreList);
		return genretagNameList;
	}

	public ProductionLogoDto findProductionLogoByOrganizerId(long organizerId) {
		return productionLogoRepository.findProductionLogoByOrganizerId(organizerId);
	}

	// プロダクションアイコン取得
	public ProductionLogoDto getProductionIcon(Long organizerId) {
		if(organizerId == null) {
			return null;
		}
		return productionLogoRepository.findProductionLogoByOrganizerId(organizerId);
	}

	// HBLAB 20210125 get description subcriber
	public List<MailInfoDto> findMailInfoByJobIdsAndUserStatus(long jobId, byte subscriberStatus, long jobType){
		return mailInfoRepository.getMailInfo(jobId,subscriberStatus,jobType);
	}

	//HBLAB 20210311 Get all alliance domains
    public List<Alliance> getAllAllianceDomains() {
	    return allianceRepository.findAllAllianceDomains();
    }

    //HBLAB 20210311 Get all alliance template status
    public List<AllianceJobTemplate> getAllAllianceTemplateStatus(Long jobTemplateId) {
        return allianceJobTemplateRepository.findAllAllianceOfJobTemplate(jobTemplateId);
    }

    //HBLAB 20210311 Get cc job template status
    public CCJobTemplate getCCCheckedJobTemplateStatus(Long jobTemplateId) {
		return ccJobTemplateRepository.findCCJobTemplate(jobTemplateId);
	}

	// HBLAB add 17/03/2021 get offer type
	public Page<OfferTypeDto> getOfferTypePage(final int pageNumber, final int pageSize) {
		Pageable pageRequest = PageRequest.of(pageNumber, pageSize);
		return offerTypeRepository.getOfferTypePage(pageRequest);
	}

	public OfferTypeDto addOfferType(final AdminCreateOfferTypeFrom form) {
		OfferTypeDto offerTypeDto = form.saveEntity(offerTypeRepositoryEX);
		return offerTypeDto;
	}

	public OfferType getOfferType(final long id) {
		OfferType offerType = offerTypeRepositoryEX.findById(id).orElse(null);
		if (offerType == null) throw new BCCEntityNotFoundException("offerType not found. id : " + id);
		return offerType;
	}

	public OfferTypeDto adminEditOfferType(final Long offerTypeId,final AdminCreateOfferTypeFrom form){
		OfferType entity = offerTypeRepositoryEX.findById(offerTypeId).orElse(null);
		if (entity == null) throw new BCCEntityNotFoundException("Alliance not found. id : " + offerTypeId);
		return form.saveEntity(entity, offerTypeRepositoryEX);

	}

	//HBLAB 20210318 Get movie url
	public String uploadMovieUrl(final String domainName, final String directory, final String id, final String movie){
		if(movie != null){
			return "https://" + domainName + "/uploaded/" + directory + "/" + Integer.parseInt(id) + "/" + movie;
		} else {
			return "";
		}
	}

	//HBLAB 20210413 update RecruitmentStartDatetime
	public void updateRecruitmentStartDatetime(long offerId) {
		Calendar calendar = Calendar.getInstance();
		int minutes = calendar.get(Calendar.MINUTE);
		calendar.set(Calendar.MINUTE, minutes/5*5);
		calendar.set(Calendar.SECOND, 0);
		calendar.set(Calendar.MILLISECOND, 0);
		jobRepository.updateRecruitmentStartDateTimeByOfferId(calendar.getTime(), offerId);
	}

	public List<SnsLight> getlistLineAccessToken(String startPointDate, String endPointDate){
		List<SnsLight> snsList = snsLightRepository.getListLineAccessTocken(startPointDate,endPointDate);
		return snsList;
	}

	public List<OfferType> getListOfferTypeByStatus() {
		List<OfferType> offerTypeList = offerTypeRepositoryEX.getListOfferTypeByStatus();
		if (offerTypeList == null) throw new BCCEntityNotFoundException("offerType not found ");
		return offerTypeList;
	}

	public  Map<Byte, String> getListOfferTypeCsv() {
		List<OfferType> offerTypeList = offerTypeRepositoryEX.getListOfferTypeByStatus();
		if (offerTypeList == null) throw new BCCEntityNotFoundException("offerType not found ");
		Map<Byte,String> offerTypeCsv = new HashMap<>();
		for (OfferType ot : offerTypeList) {
			offerTypeCsv.put(ot.getValue().byteValue(),ot.getLabel());
		}
		return offerTypeCsv;
	}


	public Long getIdAlliance(String subdomain){
		Optional<Alliance> alliance = allianceRepository.findActiveAllianceBySubdomain(subdomain);
		if(!alliance.isPresent()) {
			throw new BCCEntityNotFoundException("Alliance not found. subdomain : " + subdomain);
		}else {
			return alliance.get().getId();
		}
	}

	public List<OfferType> getListOfferTypeBySubdomain(long allianceId){
		List<OfferType> offerTypeList = offerTypeRepositoryEX.getListOfferTypeByStatusAndSubdomain(allianceId);
		if (offerTypeList == null) throw new BCCEntityNotFoundException("offerType not found ");
		return offerTypeList;
	}

	public List<OfferType> getListOfferTypeByCC(){
		List<OfferType> offerTypeList = offerTypeRepositoryEX.getListOfferTypeByStatusAndCC();
		if (offerTypeList == null) throw new BCCEntityNotFoundException("offerType not found ");
		return offerTypeList;
	}

    public List<CCOfferType> getCCOfferType(long offerTypeId) {
		List<CCOfferType> ccOfferTypes = ccOfferTypeRepository.getListCCOfferType(offerTypeId);
		if (ccOfferTypes == null) throw new BCCEntityNotFoundException("offerType not found ");
		return ccOfferTypes;
    }

    public CCOfferTypeDto addCCOfferType(AdminCreateCCOfferTypeFrom ccCfferTypeFrom) {
		CCOfferTypeDto ccOfferTypeDto = ccCfferTypeFrom.saveEntity(ccOfferTypeRepository);
		return ccOfferTypeDto;
    }

    public void deleteCCOfferTypeByOfferTypeId(Long offerTypeId){
		if(offerTypeId != null){
			ccOfferTypeRepository.deleteCCOfferTypeByOfferTypeId(offerTypeId);
		}
	}

	public void saveListAllianceOfferType(List<LinkedHashMap<String,Integer>> allianceOfferTypeFroms) {
		for (LinkedHashMap<String, Integer> from: allianceOfferTypeFroms) {
			AdminCreateAllianceOfferTypeFrom typeFrom = new AdminCreateAllianceOfferTypeFrom();
			typeFrom.setAllianceId(from.get("allianceId").longValue());
			typeFrom.setOfferTypeId(from.get("offerTypeId").longValue());
			typeFrom.saveEntity(allianceOfferTypeRepository);
		}
	}

	public void deleteListAllianceOfferType(List<LinkedHashMap<String,Integer>> allianceOfferTypeFroms) {
		for (LinkedHashMap<String, Integer> from : allianceOfferTypeFroms) {
			allianceOfferTypeRepository.deleteAllianceOfferTypeByOfferTypeId(from.get("offerTypeId"), from.get("allianceId"));
		}
	}

	public void checkExistOfferType(final long value) {
		BigInteger offerTypeExist = offerTypeRepositoryEX.checkExistOfferType(value);
	if (offerTypeExist != null) throw new BCCEntityConflictException("入力した「値」は存在しました。");
	}

	//Get offer type label
	public String getOfferTypeLabelByValue(Integer value) {
		return offerTypeRepositoryEX.getOfferTypeLabelByValue(value);
	}

	public void updataMessage(MessageClientDetailDto detailDto){
		detailDto.setReadFlg(Constants.Message.ReadFlg.READ);
		Message message = messageRepository.findById(detailDto.getId()).orElse(null);
		message.setReadFlg(Constants.Message.ReadFlg.READ);
		messageRepository.saveAndFlush(message);
	}

	public boolean checkReceiverTypeMessage(MessageClientDetailDto detailDto, byte receiverType){
		if (detailDto.getReceiverType() == receiverType && !detailDto.isReadFlg()) {
			return true;
		}
		if (!detailDto.isReadFlg()
				&& receiverType == Constants.Common.AccountType.ORGANIZER_ACCOUNT_ID
				&& detailDto.getReceiverType() == Constants.Common.AccountType.SUBSCRIBER_ACCOUNT_ID) {
			return true;
		}
		if (receiverType == Constants.Common.AccountType.CLIENT_ACCOUNT_ID
				&& (detailDto.getReceiverType() == Constants.Common.AccountType.ORGANIZER_ACCOUNT_ID
				|| detailDto.getReceiverType() == Constants.Common.AccountType.AGENCY_ACCOUNT_ID)
				&& detailDto.getSenderType() == Constants.Common.AccountType.SUBSCRIBER_ACCOUNT_ID) {
			return true;
		}
		return false;
	}


	public List<MessageClientDetailDto> getListMessageDetail(Long subscriberId, byte receiverType, Long offerId) {
		List<MessageClientDetailDto> messageClientDetailDto = messageClientDetailDtoRepository.listDetailMessageClient(subscriberId, offerId);
		List<MessageClientDetailDto> detailDtos = new ArrayList<>();

		for (MessageClientDetailDto detailDto : messageClientDetailDto) {
			if(checkReceiverTypeMessage(detailDto, receiverType)){
				updataMessage(detailDto);
			}
			// キャストの場合は、DisplayFlag = 1のとき非表示
			// クライアントの場合は、DisplayFlag = 2のとき非表示
			if ((detailDto.getDisplayFlag() == 1 && (receiverType != Constants.Common.AccountType.CLIENT_ACCOUNT_ID && receiverType != Constants.Common.AccountType.ADMIN_ACCOUNT_ID))
					|| detailDto.getDisplayFlag() == 2 && receiverType == Constants.Common.AccountType.CLIENT_ACCOUNT_ID) {
			} else {
				detailDtos.add(detailDto);
			}
		}

		Collections.reverse(detailDtos);

		return detailDtos;
	}


	/**
	 * 既読更新：クライアント（指名オファー）
	 */
	public boolean isOfferMessageUpdateReadFlgClient(MessageClientDetailDto detailDto){

		// 未読　かつ　表示フラグがクライアント非表示以外の場合
		if (!detailDto.isReadFlg()) {
			// 受信者がクライアントの場合
			if (detailDto.getReceiverType() == Constants.Common.AccountType.CLIENT_ACCOUNT_ID) {
				return true;
			}
		}

		return false;
	}

	public List<MessageClientDetailDto> getListOfferMessageDetailExchange(Long offerId, byte receiverType, Long subscriberId) {
		List<MessageClientDetailDto> messageClientDetailDto = messageClientDetailDtoRepository.listDetailMessageClient(subscriberId, offerId);
		List<MessageClientDetailDto> detailDtos = new ArrayList<>();
		// 既読フラグ更新
		for (MessageClientDetailDto detailDto : messageClientDetailDto) {
			if(isOfferMessageUpdateReadFlgClient(detailDto)){
				updataMessage(detailDto);
			}
			// キャストの場合は、DisplayFlag = 1のとき非表示
			// クライアントの場合は、DisplayFlag = 2のとき非表示
			if ((detailDto.getDisplayFlag() == 1  && (receiverType != Constants.Common.AccountType.CLIENT_ACCOUNT_ID && receiverType != Constants.Common.AccountType.ADMIN_ACCOUNT_ID))
					|| detailDto.getDisplayFlag() == 2 && receiverType == Constants.Common.AccountType.CLIENT_ACCOUNT_ID) {
			} else {
				detailDtos.add(detailDto);
			}
		}

		Collections.reverse(detailDtos);

		return detailDtos;
	}

    public SnsLight getSnsByUserId(Long userId) {
        SnsLight sns = snsLightRepository.getSnsByUserId(userId);
        return sns;
    }

    public void updateSnsLine(long modelId) {
		 snsRepository.updateLineAcessToken(modelId);
    }

	public ModelRecommend getUserRecommend(Long modelId) {
		return modelRecommendReponsitory.findModelRecommend(modelId);
	}

	public ClientForCastRecommend getClientForCastRecommend(Long id) {
		return clientForCastRecommendRepository.findClient(id);
	}

	public JobForCastRecommend getJobForCastRecommend(long jobId) {
		return jobForCastRecommendRepository.findForCastRecommend(jobId);
	}

	//20210302 Hblab
	public List<CastRecommendsDto> getCastRecommendListByJobId(long jobId, Integer status) {
		return castRecommendsDtoRepository.getCastRecommendListByJobIdAndStatus(jobId, status);
	}

	public CastRecommend getCastRecommendByJobId(long jobId, long modelId) {
		return castRecommendRepository.findbyJobIdAndModelId(jobId, modelId);
	}

	public Long getOrganizerIdbyAgencyCodeFromUserId(long modelId) {
		return modelRecommendReponsitory.getOrganizerIdbyAgencyCodeFromUserId(modelId);
	}

	public Page<OfferRecommendListDto> getOfferRecommendList(Pageable pageable) {
		return castRecommendsDtoRepository.getOfferRecommendList(pageable);
	}

	public void updateSeenFlag(long userId, long jobId) {
		modelRecommendReponsitory.setSeenFlag(userId, jobId);
	}

	public Page<OfferRecommendListDto> getRecommendPage(final int pageNumber, final int
			pageSize) {
		Pageable pageRequest = new PageRequest(pageNumber, pageSize);
		return castRecommendsDtoRepository.getOfferRecommendList(pageRequest);
	}


	public Job getJobById(Long jobId) {
		return jobSearchPagingRepository.getJobById(jobId);
	}
	public Byte getOfferStatus(long offerId){
		return offerRepository.getOfferStatus(offerId);
	}

	public MessageFileDownload fileName(Long id) {
		MessageFileDownload fileName = messageFileDownloadRepository.findById(id).orElse(null);
		return fileName;
	}
	//Hblab 20210526 add method for send mail after production recommend cast
	public String findClientEmailById(long userId) {
		return userRepository.findEmailById(userId);
	}

	public String findCastNameById(long userId) {
		return userRepository.findCastNameById(userId);
	}

	public JobForMailDto findJobById(long jobId) {
		return mailRepository.getJobById(jobId);
	}

    public MessageClientDto getMessageClientDto(Long subscriberId) {
        return messageClientDetailDtoRepository.sendMessageClientDetailDto(subscriberId);
    }

    public String findUserNameByUserId(Long userId) {
        return clientRepository.findUserNameByUserId(userId);
    }

    public MessageClientDesignatedOfferDto getMessageClientDesignatedOfferDto(Long offerId) {
        return messageClientDetailDtoRepository.sendMessageClientToAssignCastDetailDto(offerId);
    }

	public Page<CastPaymentStatementMonthLightDto> getPaymentHistoryPages(final long userId, String profileCode, final int pageNumber, final int pageSize
			, String jobType, String searchColumn, String searchValue, String sortColumn, String order, byte searchType) {
		PageRequest pageRequest = new PageRequest(pageNumber, pageSize);
		return modelJobHistoryRepository.getModelPaymentHistory(userId,profileCode,searchType,order,jobType,"10",pageRequest);
	}

	public CastPaymentStatementMonthDetailPageDto getPaymentMonthDetail(Long id) {
	    return castPaymentStatementMonthDetailPageRepository.findPaymentMonthDetail(id);
    }

    public List<CastPaymentStatementDetailPageDto> getPaymentStatementDetail(String profileCode, Date paymentDate, Byte version) {
		return castPaymentStatementDetailRepository.findPaymentDetailByProfileCodeAndPaymentMonth(profileCode, paymentDate, version);
	}

	public void deletePaymentStatementMonth(final long paymentMonthId){
		CastPaymentStatementMonth paymentMonth = castPaymentStatementMonthRepository.findOneById(paymentMonthId);
		Date paymentDate = paymentMonth.getPaymentDate();
		castPaymentStatementRepository.deleteByProfileCodeAndPaymentDate(paymentMonth.getProfileCode(), paymentDate, paymentMonth.getVersion());
		castPaymentStatementMonthRepository.deleteById(paymentMonthId);
	}

    public void updateCandidateFlag(List<LinkedHashMap<String, Integer>> listSubscribers) {
        for (LinkedHashMap<String, Integer> from : listSubscribers) {
            if (from.get("jobType").byteValue() == (byte) 0) {
                subscriberRepository.updateCandidateFlag(from.get("id").longValue(), from.get("candidateFlag").byteValue());
            } else {
                offerRepository.updateCandidateFlag(from.get("id").longValue(), from.get("candidateFlag").byteValue());
            }
        }
    }

    public CandidateMemo getCandidate(long id) {
        return memoRepository.findById(id).orElse(null);
    }

    public CandidateMemoDto addCandidateMemo(CreateMemoFrom createMemoFrom) {
        CandidateMemoDto dto = createMemoFrom.saveEntity(memoRepository);
        return dto;
    }

    public void editCandidateMemo(long id, CreateMemoFrom createMemoFrom) {
        memoRepository.updateCandidateMemo(id, createMemoFrom.getMemo(), new Date());
    }

    public void deleteCandidateMemo(long id) {
        memoRepository.deleteMemo(id);
    }

    public List<CandidateMemo> listCandidateMemosBySubscriberId(Long subscriberId) {
        return memoRepository.getListMemoBySubscriberId(subscriberId);
    }

    public List<CandidateMemo> listCandidateMemosByOfferId(Long offerId) {
        return memoRepository.getListMemoByOfferId(offerId);
    }

    public void saveCandidateDetail(CandidateDetail candidateDetail) {
		CandidateDetail oldCandidateDetail = getCandidateDetailFromDB(candidateDetail);
		if (candidateDetail.getId() == null && oldCandidateDetail != null) {
			oldCandidateDetail.setExternalCheckFlg(candidateDetail.getExternalCheckFlg());
			candidateDetailRepository.save(oldCandidateDetail);
		} else {
			candidateDetailRepository.saveAndFlush(candidateDetail);
		}
    }

	/**
	 * Get candidate detail from DB by subscriberId or offerId
	 * @param candidateDetail
	 * @return
	 */
	private CandidateDetail getCandidateDetailFromDB(CandidateDetail candidateDetail) {
		if (candidateDetail.getSubscriberId() != null) {
			return candidateDetailRepository.getCandidateDetailBySubscriberId(candidateDetail.getSubscriberId());
		} else if (candidateDetail.getOfferId() != null) {
			return candidateDetailRepository.getCandidateDetailByOfferId(candidateDetail.getOfferId());
		}
		return null;
	}

    public void setLogoToSubscriberLimitDto(Long organizerId, SubscriberLimitDto dto) {
        if (organizerId != null && organizerId > 0) {
            ProductionLogoDto logo = findProductionLogoByOrganizerId(organizerId);
            if (logo != null) {
                dto.setLogo(logo);
            }
        }
    }


    /**
     *
     * Set disable message client and cast
     * @param entity
     */
    public void setDisableMessage(Offer entity) {
        Message fromSystemToClientAndCast = new Message(
                entity,
                0,
                (byte)-1,
                new Date(),
                0,
                (byte)-1,
                OfferStatus.getStatusTextMessageAdminCast((byte) 4), // 不成立 (client and cast have the same message)
                Constants.Message.ReadFlg.NOT_READ,
                null,
                (byte)0,
                null,
                null
        );
        saveMessage(fromSystemToClientAndCast);
    }

    /**
     * Send mail and line for cast when client set specified offer status to fail
     * @param offer
     */
    public void sendNotificationOfferStatusToFail(Offer offer, String userName, byte beforeStatus) throws MessagingException {
        //Send line
        User cast = offer.getUserByReceiverId();
        Model model = offer.getTalent();
        if(model.getSns() != null && model.getSns().getLineAccessToken() != null){
			lineNotify.callEvent(model.getSns().getLineAccessToken(), Constants.Offer.OfferStatusMessage.STATUS_FAIL);
        }

        //Send mail
		if (Objects.nonNull(cast.getEmail()) && beforeStatus != Constants.Subscriber.SubscriberStatus.NOT_PASS) {
			String mailBody = mailMessageService.makeOfferFailMessage(cast.getName(), userName, offer.getJob().getJobName());
			mailerService.sendMail(cast.getEmail(), "【CLOUDCASTING】選考結果＜不成立＞のお知らせ", mailBody);
		}
    }

	/**
	 *
	 * @param jobId
	 * @param discountNumber
	 */
	public void updateJobDiscountNumber(Long jobId, Short discountNumber) {
		jobRepository.updatePassLevelByJobId(discountNumber, jobId);
	}

	/**
	 * Get page of job client dto
	 * @param page
	 * @param pageNumber
	 * @param pageSize
	 * @return
	 */
	private Page<OfferClientDto> getPaidJobIdByOfferClient(Page<OfferClientDto> page, Integer pageNumber, Integer pageSize) {
		List<OfferClientDto> processedPage = new ArrayList<>();
		Set<Long> paidJobIds = new HashSet<>();
		Pageable pageable = new PageRequest(pageNumber, pageSize);
		for (OfferClientDto offerClientDto : page.getContent()) {
			Long jobId = offerClientDto.getOffer().getJob().getId();
			if (offerClientDto.getOffer().getStatus() == 10) {
				paidJobIds.add(jobId);
			}
			if (paidJobIds.contains(jobId)) {
				offerClientDto.getOffer().getJob().setAdminJobSettlementStatus(true);
			}
			Byte paidJobNumber = settlementOrderRepository.getPaidStatusByJobId(jobId) == null ? 0 : settlementOrderRepository.getPaidStatusByJobId(jobId);
			offerClientDto.getOffer().getJob().setIsPaidJob(paidJobNumber != 0);
			processedPage.add(offerClientDto);
		}
		return new PageImpl<>(processedPage, pageable, page.getTotalElements());
	}

	/**
	 * Get page of job client dto
	 * @param page
	 * @param pageNumber
	 * @param pageSize
	 * @return
	 */
	private Page<JobClientLightDto> getPaidJobIdByJobClient(Page<JobClientLightDto> page, Integer pageNumber, Integer pageSize) {
		List<Long> pageJobIds = new ArrayList<>();
		List<JobClientLightDto> processedPage = new ArrayList<>();
		Pageable pageable = new PageRequest(pageNumber, pageSize);
		for (JobClientLightDto jobClientDto : page.getContent()) {
			pageJobIds.add(jobClientDto.getJob().getId());
		}
		List<BigInteger> paidJobIds = subscriberRepository.getPaidJobByJobId(pageJobIds);
		for (JobClientLightDto jobClientDto : page.getContent()) {
			if (paidJobIds.contains(BigInteger.valueOf(jobClientDto.getJob().getId()))) {
				jobClientDto.getJob().setAdminJobSettlementStatus(true);
			}
			processedPage.add(jobClientDto);
		}
		return new PageImpl<>(processedPage, pageable, page.getTotalElements());
    }

	/**
	 * Get userId linked with open provider
	 * @param uidHashed
	 * @param systemID
	 * @return
	 */
	public Long getUserIdLinked(String uidHashed, Integer systemID){
		return opRepository.getUserIdLinked(uidHashed, systemID);
	}

	/**
	 * Check if the cast is linked with the open provider
	 * @param userId
	 * @param systemID
	 * @return
	 */
	public boolean hasLinked(Long userId, Integer systemID){
		return (opRepository.countSystemConnect(userId, systemID) > 0) ? true : false;
	}

	/**
	 * unlink with open provider
	 * @param userId
	 * @param systemID
	 */
	public void unlinkOP(Long userId, Integer systemID) {
		SystemConnect systemConnect = opRepository.findSystemConnectByUserIdAndSystemId(userId, systemID);
		if (systemConnect != null) {
			systemConnect.setActiveFlag(false);
			opRepository.save(systemConnect);
		}
	}

	public AuthModelDto getAuthModelDto(Long userId){
		Model model = modelRepository.findOneByUserId(userId);
		if (model != null){
			Client client = null;
			if(model.getAgencyCode() != null){
				client = this.getOrganizerByCode(model.getAgencyCode()).orElse(null);
			}
			return  new AuthModelDto(model, client);
		}
		return null;
	}

	/**
	 * save connect OIDC to database
	 * @param userId
	 * @param uidHashed
	 * @param connSysId
	 */
	public void saveConnectSystem(long userId, String uidHashed, int connSysId) {
		SystemConnect systemConnect = new SystemConnect(userId, uidHashed, connSysId, true, true);
		opRepository.save(systemConnect);
	}

	public Integer findSystemIdConnect(Long userId, int systemId) {
		return opRepository.findSystemIdConnect(userId, systemId);
	}

	public Integer existsSystemIdConnect(Long userId, int systemId) {
		return opRepository.existsSystemIdConnect(userId, systemId);
	}

	/**
	 *
	 * @param subscriberId
	 * @return
	 */
	public SubscriberForMessage getSubscriberVersion(Long subscriberId){
		return subscriberForMessageRepository.findVersionById(subscriberId);
	}

	/**
	 *
	 * @param offerId
	 * @return
	 */
	public OfferForMessage getOfferVersion(Long offerId){
		return offerForMessageRepository.findVersionByOfferId(offerId);
	}

	public int countDoingJob(Long userId) {
		return jobRepository.countDoingJobForCast(userId);
	}

	public int countReportFinishForCast(Long userId){
		return jobRepository.countReportFinishForCast(userId);
	}

	public int countOfferPassedInThePast(Long userId){
		return jobRepository.countOfferPassedInThePast(userId);
	}

	/**
	 * Add new extend website if it is not exist and update it if extend website exist
	 * @param extendWebsites
	 */
	public void updateExtendWebsiteChange(List<ExtendWebsite> extendWebsites, long modelId) {
		for (ExtendWebsite website : extendWebsites) {
			ExtendWebsite websiteEntity = extendWebsiteRepository.findById(website.getId()).orElse(null);
			if (website.getWebsiteTitle() == null || website.getWebsiteTitle().equals("")) {
                if (websiteEntity != null) {
                    extendWebsiteRepository.delete(websiteEntity);
                }
				continue;
			}
			if (websiteEntity != null) {
				websiteEntity.setWebsiteTitle(website.getWebsiteTitle());
				websiteEntity.setUrl(website.getUrl());
				websiteEntity.setFollowerCount(website.getFollowerCount());
				extendWebsiteRepository.save(websiteEntity);
			} else {
				ExtendWebsite extendWebsite = new ExtendWebsite();
				extendWebsite.setModelId(modelId);
				extendWebsite.setWebsiteTitle(website.getWebsiteTitle());
				extendWebsite.setUrl(website.getUrl());
				extendWebsite.setFollowerCount(website.getFollowerCount());
				extendWebsiteRepository.save(extendWebsite);
			}
		}
	}

	/**
	 * Get model like list by client id
	 * @param clientId client id
	 * @param pageNumber page number
	 * @param pageSize page size
	 * @return page of model like for client
	 */
	public Page<ModelLikeInAdmin> getModelLikeListByClientId(final Long clientId,final int pageNumber, final int pageSize) {
		Direction toDirection = PageUtil.toDirection("desc");
		Pageable pageRequest = new PageRequest(pageNumber, pageSize, toDirection, "upd_date");
		return modelLikeInAdminRepository.findActiveModelLikesByClientId(pageRequest, clientId);
	}

	/**
	 * Check if model like is not exist
	 * @param profileCode profile code
	 * @param clientId client id
	 * @return true if model like is not exist
	 */
	public Boolean modelLikeIsNotExist(String profileCode, Long clientId) {
		return Objects.isNull(modelLikeRepository.checkModelLikeExists(profileCode, clientId));
	}

	/**
	 * Get model id by model profile code
	 * @param profileCode profile code
	 * @return model id
	 */
	public Long getModelIdByProfileCode(String profileCode) {
		return modelRepository.findUserIdByProfileCode(profileCode);
	}

	/**
	 * Save a list of model like
	 * @param list model like list
	 */
	public void saveModelLike(List<ModelLike> list) {
		modelLikeRepository.saveAll(list);
	}

	/**
	 * Delete model like by Id
	 * @param id model like id
	 */
	public void deleteModelLike(Long id) {
		modelLikeRepository.deleteById(id);
	}

	/**
	 * Check if model is exist by model profile code
	 * @param profileCode model profile code
	 * @return true if model is exist
	 */
	public Boolean modelIsExist(String profileCode) {
		return Objects.nonNull(modelRepository.findUserIdByProfileCode(profileCode));
	}

	/**
	 * Get country of subscriber
	 * @param subscriberId id of subscriber or id of offer
	 * @param jobType type of job
	 * @return string country
	 */
	public String getSubscriberCountry(Long subscriberId, Integer jobType) {
		if (jobType == Constants.Job.Jobtype.SUBSCRIBE) {
			return subscriberRepository.getSubscriberCountry(subscriberId);
		}
		return offerRepository.getModelCountry(subscriberId);
	}

	/**
	 * Get all genre tag data for csv
	 * @return All genre tag
	 */
	public List<GenreTagListCsv> getAllGenretagListCsv() {
		return genreTagListCsvRepository.findAll();
	}

	/**
	 * Get model profileCode by model Id
	 * @param modelId model id
	 * @return model profile code
	 */
	public String getModelProfileCodeByModelId(Long modelId) {
		return modelRepository.getModelProfileCodeByModelId(modelId);
	}

	/**
	 * Get client register dto by user id
	 * @param id user id
	 * @return client register alert dto
	 */
	public ClientRegisterAlertDto getClientRegisterById(final Long id) {
		ClientRegisterAlertDto clientRegisterAlertDto = clientRegisterAlertRepository.findById(id);

		if (Objects.isNull(clientRegisterAlertDto)) {
			return null;
		}
		return clientRegisterAlertDto;
	}

	public List<Genretag> findByRecommendTag(String subDomain) {
		return genretagRepository.findByRecommendTag(subDomain);
	}

	public List<Genretag> findGenreTagsBySubdomain(String subDomain) {
		if (StringUtils.isBlank(subDomain)) {
			return null;
		}
		return genretagRepository.findBySubdomain(subDomain);
	}

	public List<CastByTag> findRandomCastByRecommendTag(String subDomain) {
		Long recommendTagAlliance;
		Long allianceId = allianceRepository.findBySubdomain(subDomain).map(Alliance::getId).orElse(null);

		if (Objects.nonNull(allianceId)) {
			recommendTagAlliance = allianceCustomRepository.findById(allianceId).map(AllianceCustom::getRecommendTag).orElse(null);
			if (Objects.nonNull(recommendTagAlliance)) {
				return castByTagRepository.findCastByTag(Math.toIntExact(recommendTagAlliance));
			}
		}

		return null;
	}

	public Integer getShowCastOpenProfileFlagBySubdomain(String subdomain) {
		return allianceCustomCommonRepository.getShowCastFlgBySubdomain(subdomain);
	}

	public Map<String, Integer> getShowCastFlgOption() {
		return Constants.Alliance.SHOW_CAST_FLG;
	}

	@Transactional
	public void updateDefaultTag(long tagId){

		industryTypeAndMaterialRepository.updateDefaultTagIndustryTypeAndMaterial(tagId);

		if(genreDefaultTagRepository.count() < 1){
			genreDefaultTagRepository.saveAndFlush(new GenreDefaultTag(tagId));
		}else{
			genreDefaultTagRepository.updateDefaultTag(tagId);
		}
	}

	public Long getDefaultTag(){
		return genreDefaultTagRepository.getDefaultTag();
	}

	public void updatePaymentRecordStatus(Byte status, List<Long> recordIdList) {
		adminPaymentRecordRepository.updateStatus(status, recordIdList);
	}


	public String getProfileCodeByCastName(String castName) {
		return modelRepository.getProfileByCastName(castName);
	}

	public boolean isExistingShopId(Long allianceId, String indificationCode){
		Optional<User> user = userRepository.findByAllianceIdAndAllianceIndificationCode(allianceId, indificationCode);
		return !(user.orElse(null) == null);
	}

	public boolean checkAllianceIndificationCodeExists(Long id, String allianceIndificationcode) {
		User user = userRepository.checkAllianceIndificationCodeExist(id, allianceIndificationcode);
		return Objects.isNull(user) ? false : true;
	}

	public Map<Long, CancelType> getCancelType(Long jobId, List<Long> modelIds) {
		return jobCancelRepository.getCancelType(jobId, modelIds)
				.stream()
				.collect(Collectors.toMap(
						array -> ((BigInteger) array[0]).longValue(),
						array -> CancelType.getEnum((Byte) array[1]))
				);
	}

	public String getEmailSubscriber(Long id) {
		return subscriberRepository.getEmailSubscriber(id).orElse(null);
	}

	public List<CastInfoDto> getEmailSubscriber(List<Long> ids) {
		return subscriberRepository.getEmailSubscriber(ids);
	}


	public String getAllianceSubdomainClientBySubscriberId(Long subscriberId) {
			Long allianceId = userRepository.findAllianceIdBySubscriberId(subscriberId);

			if (allianceId != null) {
				Optional<Alliance> clientAlliance = allianceRepository.findById(allianceId);
				if (clientAlliance.isPresent()) {
					return clientAlliance.get().getSubdomain() + ".";
				}
			}

		return "";
	}

	public String getAllianceSubdomainClientByOfferId(Long offerId) {
		User client = userRepository.findClientByOfferId(offerId);
		if(client != null) {
			Long allianceId = client.getAllianceId();

			if (allianceId != null) {
				Optional<Alliance> clientAlliance = allianceRepository.findById(allianceId);
				if (clientAlliance.isPresent()) {
					return clientAlliance.get().getSubdomain() + ".";
				}
			}
		}

		return "";
	}

	public String getClientAddressSettlementCsvAddCast(String address1, String address2) {
		if (StringUtils.isBlank(address1)) {
			if (StringUtils.isBlank(address2)) {
				return "";
			} else {
				return address2;
			}
		} else {
			if (StringUtils.isBlank(address2)) {
				return address1;
			} else {
				return address1 + address2;
			}
		}
	}

	public String getClientNameSettlementCsvAddCast(Byte usageCorporateAbbreviation, String corporateAbbreviation, String clientName) {
		if (usageCorporateAbbreviation == null || usageCorporateAbbreviation == 0) {
			return clientName;
		}

		if (StringUtils.isBlank(corporateAbbreviation)) {
			return clientName;
		} else {
			if (usageCorporateAbbreviation == 1) {
				return corporateAbbreviation + clientName;
			}
			if (usageCorporateAbbreviation == 2) {
				return clientName + corporateAbbreviation;
			}
		}

		return "";
	}

	public String formatAmountSettlementCsvAdmin(double amount) {
		if (amount <= 100000) {
			return String.valueOf((int) amount);
		} else {
			return NumericUtils.formatRoundNumber(amount, NumericUtils.ROUND_PATTERN);
		}
	}

	public String formatTransactionAmountSettlementCsvAdmin(double amount, double transactionAmount) {
		if (amount <= 100000) {
			return String.valueOf((int) transactionAmount);
		} else {
			return NumericUtils.formatRoundNumber(transactionAmount, NumericUtils.ROUND_PATTERN);
		}
	}

	public CastSnsLabelDto getSnsLabel(String profileCode) throws Exception {
		Sns sns = snsRepository.findSnsByProfileCode(profileCode);
		Model model = modelRepository.findByProfileCode(profileCode);
		String instagramLabel = null;
		String twitterLabel = null;
		String tiktokLabel = null;
		String youtubeLabel = null;
		if(Objects.nonNull(model)) {
			//instagram
			instagramLabel = model.getInstagramAccount();

			//twitter
			twitterLabel = model.getSns().getTwitterAccountName();
		}
		if (Objects.nonNull(sns)) {
			//tiktok
			tiktokLabel = sns.getTiktokUserId();

			//youtube
			String channelId = sns.getYoutubeId();
			if (StringUtils.isNotEmpty(channelId)) {
				String youtubeInfo = wikiCastInformationService.getYoutubeInfo(channelId);

				ObjectMapper mapper = new ObjectMapper();
				JsonNode responseBody = mapper.readTree(youtubeInfo);
				if (Objects.nonNull(responseBody.get("items"))) {
					JsonNode channelSnippet = responseBody.get("items").get(0).get("snippet");
					JsonNode channelStatistics = responseBody.get("items").get(0).get("statistics");
					// Check if the customUrl property exists
					if (channelSnippet.has("customUrl")) {
						String customUrl = channelSnippet.get("customUrl").asText();

						// Check the value of customUrl
						if (!customUrl.isEmpty()) {
							LOGGER.info("Custom URL: {}", customUrl);
							youtubeLabel = customUrl;
						} else {
							LOGGER.info("No custom URL found for this channel.");
						}
					} else {
						LOGGER.info("No custom URL found for this channel.");
					}
				}
			}
		}

		CastSnsLabelDto castSnsLabelDto = new CastSnsLabelDto();
		castSnsLabelDto.setInstagramLabel(instagramLabel);
		castSnsLabelDto.setYoutubeLabel(youtubeLabel);
		castSnsLabelDto.setTiktokLabel(tiktokLabel);
		castSnsLabelDto.setTwitterLabel(twitterLabel);
		return castSnsLabelDto;
	}
	
	public SendRecommendDto getProposal (Long jobId, Long modelId) {
		CastRecommend castRecommend = castRecommendRepository.findbyJobIdAndModelId(jobId, modelId);
		SendRecommendDto sendRecommendDto = new SendRecommendDto();
		if(Objects.nonNull(castRecommend)) {
			sendRecommendDto.setReasonSendingProposal(castRecommend.getReasonSendingProposal());
			sendRecommendDto.setDetailedReason(castRecommend.getDetailedReason());
		} else {
			throw new BCCEntityNotFoundException("Cannot find CastRecommend entity!");
		}
		return sendRecommendDto;
	}

	public void sendProposal(SendRecommendForm sendRecommendForm, Long jobId, Long modelId) throws MessagingException {
		CastRecommend castRecommend = castRecommendRepository.findbyJobIdAndModelId(jobId, modelId);

		if(Objects.nonNull(castRecommend)) {
			castRecommend.setReasonSendingProposal(sendRecommendForm.getReasonSendingProposal());
			castRecommend.setDetailedReason(sendRecommendForm.getDetailedReason());
			//change status into sending-off
			castRecommend.setStatus(2);
		} else {
			throw new BCCEntityNotFoundException("Cannot find CastRecommend entity!");
		}
		castRecommendRepository.save(castRecommend);

		//send mail
		sendMailProposal(sendRecommendForm, jobId, modelId);

	}

	public void sendMailProposal(SendRecommendForm sendRecommendForm, Long jobId, Long modelId) throws MessagingException{
		JobForMailDto job = findJobById(jobId);
		String productionEmail = Crypto.decrypt(findProductionEmail(modelId));

		String corporateAbbreviation = findCorporateAbbreviation(jobId);
		Byte usageCA = findUsageCorporateAbbreviation(jobId);

		String productionName = findProductionName(modelId);
		String castName = findCastNameById(modelId);
		String profileCode = findCastProfileCode(modelId);
		String title = "クラウドキャスティング｜クライアントから提案への見送りが届きました";
		String detailedReason = Objects.nonNull(sendRecommendForm.getDetailedReason()) ? sendRecommendForm.getDetailedReason() : "";
		String mailBody = mailMessageService.getMailForRecommendStatusChange(job, productionName, castName, profileCode, sendRecommendForm.getReasonSendingProposal(), detailedReason, corporateAbbreviation, usageCA);

		mailerService.sendMail(productionEmail, title, mailBody);
	}

	public String findProductionEmail(Long modelId) {
		return userRepository.findProductionEmailByModelId(modelId);
	}

	public String findCastProfileCode(Long modelId) {
		return modelRepository.findProfileCodeById(modelId);
	}

	public String findProductionName(Long modelId) {
		return userRepository.findProductionNameByModelId(modelId);
	}

	public String findSubdomainAlliance(Long jobId) {
		return userRepository.findSubdomainAllianceByJobId(jobId);
	}
	public String findCorporateAbbreviation(Long jobId) {
		return clientRepository.findCorporateAbbreviationByJobId(jobId);
	}
	public Byte findUsageCorporateAbbreviation(Long jobId) {
		return clientRepository.findUsageCorporateAbbreviationByJobId(jobId);
	}

	public Page<CastDetailAdminDto> getCastDetailPage(
			final int pageNumber,
			final int pageSize,
			AdminCastDetailSearchForm form
	) {
		return castDetailAdminDtoRepository.findByList(pageNumber, pageSize, form);
	}

	public boolean validateModelInformation(long modelId) {
		jp.cloudcasting.bijin.common.entity.Model model = modelRepository.findOneByUserId(modelId);

		return StringUtils.isNotBlank(model.getUser().getName())
				&& StringUtils.isNotBlank(model.getFirstName())
				&& StringUtils.isNotBlank(model.getLastName())
				&& StringUtils.isNotBlank(model.getFirstNameKana())
				&& StringUtils.isNotBlank(model.getLastNameKana())
				&& StringUtils.isNotBlank(model.getTel())
				&& StringUtils.isNotBlank(model.getBmsImageHash1())
				&& StringUtils.isNotBlank(model.getMyAppeal())
				&& StringUtils.isNotBlank(model.getExperience());
	}

	public List<Integer> getAllTagId() {
		return usergenretagRepository.getDistinctTagIds();
	}

	public Float getServiceCastFeeByOfferId(Long offerId) {
		return offerRepository.getServiceCastFeeById(offerId);
	}

	public Float getServiceCastFeeByJobId(Long jobId) {
		return jobRepository.getServiceCastFeeById(jobId);
	}

	public Boolean checkEmailIsExists(String email) {
		return agencyRepository.existsAgencyByEmailAndDeleteFlag(email, AGENCY_DELETE_FLAG) ||
				userRepository.existsUserByEmailAndTypeIdAndUserStatus(email, PRODUCTION_TYPE_ID, PRODUCTION_USER_STATUS);
	}

	public String getTagNameById(Long tagId) {
		return genretagRepository.findNameById(tagId);
	}

	public List<String> getProfileCodeByTagId(Long tagId) {
		return modelRepository.findProfileCodesByTagId(tagId);
	}

	public Byte getTestFlgById(Long userId) {
		return clientRepository.findTestFlgById(userId);
	}
}
