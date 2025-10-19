package jp.cloudcasting.bijin.v2.service.impl;

import java.io.IOException;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import javax.mail.MessagingException;
import javax.persistence.EntityManager;
import javax.persistence.Query;
import javax.persistence.Tuple;
import jp.cloudcasting.bijin.common.crypto.Crypto;
import jp.cloudcasting.bijin.common.crypto.CryptoConverter;
import jp.cloudcasting.bijin.common.dto.CreditCardChangeDto;
import jp.cloudcasting.bijin.common.dto.CreditCardDeleteDto;
import jp.cloudcasting.bijin.common.entity.*;
import jp.cloudcasting.bijin.common.exception.BCCEntityNotFoundException;
import jp.cloudcasting.bijin.common.exception.GCSCreditServiceException;
import jp.cloudcasting.bijin.common.exception.GCSEntityNotFoundException;
import jp.cloudcasting.bijin.common.repository.*;
import jp.cloudcasting.bijin.common.service.CreditService;
import jp.cloudcasting.bijin.common.service.SendMailToAddress;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.dto.JobDto;
import jp.cloudcasting.bijin.portal.service.JobNotPublicByTagService;
import jp.cloudcasting.bijin.portal.service.MailMessageService;
import jp.cloudcasting.bijin.portal.service.MailerService;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import jp.cloudcasting.bijin.portal.util.ConvertDateFormatUtil;
import jp.cloudcasting.bijin.v2.client.cci.CciProperties;
import jp.cloudcasting.bijin.v2.entity.JobCancelEntity;
import jp.cloudcasting.bijin.v2.entity.SettlementCancelEntity;
import jp.cloudcasting.bijin.v2.entity.SettlementCancelItemEntity;
import jp.cloudcasting.bijin.v2.error.ErrorCode;
import jp.cloudcasting.bijin.v2.model.command.AdminEditJobCancelCommand;
import jp.cloudcasting.bijin.v2.model.command.AdminSaveJobCancelCommand;
import jp.cloudcasting.bijin.v2.model.command.SaveJobCancelCommand;
import jp.cloudcasting.bijin.v2.model.dto.*;
import jp.cloudcasting.bijin.v2.model.enums.CancelStatus;
import jp.cloudcasting.bijin.v2.model.enums.CancelType;
import jp.cloudcasting.bijin.v2.model.enums.OrderType;
import jp.cloudcasting.bijin.v2.model.query.SearchJobCancelQuery;
import jp.cloudcasting.bijin.v2.repository.JobCancelRepository;
import jp.cloudcasting.bijin.v2.repository.SettlementCancelItemRepository;
import jp.cloudcasting.bijin.v2.repository.SettlementCancelRepository;
import jp.cloudcasting.bijin.v2.service.JobCancelService;
import jp.cloudcasting.bijin.v2.util.MailMessageUtils;
import jp.cloudcasting.bijin.v2.util.MailUtils;
import jp.cloudcasting.bijin.v2.util.PageUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

@Service
@RequiredArgsConstructor
@Slf4j
public class JobCancelServiceImpl implements JobCancelService {

    private final EntityManager entityManager;
    private final JobCancelRepository jobCancelRepository;
    private final MailerService mailerService;
    private final ModelRepository modelRepository;
    private final JobRepository jobRepository;
    private final CreditService creditService;
    private final MessageRepository messageRepository;
    private final SubscriberRepository subscriberRepository;
    private final OfferRepository offerRepository;
    private final SettlementOrderRepository settlementOrderRepository;
    private final SettlementCancelRepository settlementCancelRepository;
    private final SettlementCancelItemRepository settlementCancelItemRepository;
    private final CciProperties cciProperties;
    private final JobNotPublicByTagService jobNotPublicByTagService;

    private static final String SUBJECT_CANCEL = "【CLOUDCASTING】キャンセル申請の確認";
    private static final String CANCEL_MAIL_TEMPLATE = "templates/mail/job_cancel_mail.html";
    private static final String JOB_CANCEL_CLIENT_CONTENT =
        "ステータスを【クライアント都合キャンセル】に変更しました。";
    private static final String JOB_CANCEL_CAST_CONTENT = "ステータスを【キャスト都合キャンセル】に変更しました。";
    private static final String JOB_CANCEL_CLIENT_CONTENT_SYSTEM =
        "ステータスが【クライアント都合キャンセル】に変更されました。";
    private static final String JOB_CANCEL_CAST_CONTENT_SYSTEM =
        "ステータスが【キャスト都合キャンセル】に変更されました。";
    private static final String JOB_CANCEL_ADMIN_APPROVE =
            "承認｜クラウドキャスティング｜キャンセル申請が承認されました";
    private static final String JOB_CANCEL_ADMIN_REJECT =
            "否認｜クラウドキャスティング｜キャンセル申請が否認されました";
    private static final String ADMIN_NOTIFY_CREATE_CANCEL =
            "【CCキャンセル申請】";
    private static final String JOB_CANCEL_CAST_CONTACT =
        System.getProperty("line.separator") +
        System.getProperty("line.separator") +
        "ご不明な点がある場合は、" +
        System.getProperty("line.separator") +
        "事務局までお問い合わせください。";

    private static final String REPLY_TO = "client-support@cloudcasting.jp";
    private  static final String ADMIN_MAIL = "unei@cloudcasting.jp";

    private final String GET_JOB_INFO =
        "SELECT rs.id jobId, rs.job_name jobName, u2.name clientName, u2.type_id as clientTypeId, rs.job_type jobType, rs.modelId, u.name modelName, m.profile_code as profileCode, u2.email, cast(c.usage_corporate_abbreviation as signed) as usageCorporateAbbreviation, c.corporate_abbreviation as corporateAbbreviation " +
        "FROM " +
        "(SELECT j.id, j.job_name, j.client_name, j.job_type, s.model_id modelId, j.client_id " +
        "FROM job j " +
        "JOIN subscriber s ON j.id = s.job_id " +
        "WHERE j.id = :jobId AND j.client_id = :clientId " +
        "UNION " +
        "SELECT j.id, j.job_name, j.client_name, j.job_type, o.receiver_id modelId, j.client_id " +
        "FROM job j " +
        "JOIN offer o ON j.id = o.job_id " +
        "WHERE j.id = :jobId AND j.client_id = :clientId) AS rs " +
        "JOIN model m ON m.user_id = rs.modelId " +
        "JOIN user u ON m.user_id = u.id " +
        "JOIN user u2 ON rs.client_id = u2.id " +
        "JOIN client c ON rs.client_id = c.user_id " +
        "WHERE u.id IN (:modelIds)";

    private final String GET_JOB_CANCEL_FOR_MAIL =
            "SELECT jc.id as jobCancelId," +
                    "u.name as clientName," +
                    "u.email as clientEmail," +
                    "al.subdomain as subdomain," +
                    "jc.jobId as jobId," +
                    "j.jobName as jobName," +
                    "j.jobType as jobType," +
                    "j.jobToken as jobToken," +
                    "jc.type as type," +
                    "u2.name as castName," +
                    "m.profileCode as profileCode," +
                    "jc.orderId as orderId," +
                    "jc.status as status, " +
                    "c.usageCorporateAbbreviation as usageCorporateAbbreviation, " +
                    "c.corporateAbbreviation as corporateAbbreviation " +
                    "FROM JobCancelEntity jc " +
                    "JOIN Job j on j.id = jc.jobId " +
                    "JOIN Client c on j.clientId = c.userId " +
                    "JOIN User u on c.userId = u.id " +
                    "JOIN Model m on jc.modelId = m.userId " +
                    "JOIN User u2 on m.userId = u2.id " +
                    "LEFT JOIN Alliance al on u.allianceId = al.id " +
                    "WHERE jc.id = :jobCancelId";

    private static final String GET_MODEL_IN_JOB =
        "SELECT \n" +
        "\tm.user_id modelId ,m.profile_code profileCode, m.bms_image_hash1 bmsImageHash1, u.name,rs.order_id orderId, rs.add_settlement_flag addSettlementFlag\n" +
        "FROM (\n" +
        "\tSELECT j.id jobId, s.model_id modelId, so.order_id, so.add_settlement_flag\n" +
        "\tFROM job j JOIN subscriber s ON j.id = s.job_id JOIN settlement_order so ON so.order_id = s.settlement_order_id\n" +
        "\tWHERE j.id = :jobId AND j.client_id = :clientId\n" +
        "\tUNION\n" +
        "\tSELECT j.id jobId, o.receiver_id modelId, so.order_id, so.add_settlement_flag \n" +
        "\tFROM job j\n" +
        "\tJOIN offer o on j.id = o.job_id JOIN settlement_order so ON so.order_id = o.settlement_order_id\n" +
        "\tWHERE j.id = :jobId AND j.client_id = :clientId\n" +
        ") AS rs\n" +
        "JOIN model m ON rs.modelId = m.user_id\n" +
        "JOIN user u ON u.id = m.user_id\n" +
        "GROUP BY m.user_id ";

    private static final String SELECT_JOB_CANCEL_PAGE_SQL =
        "select jc.id          as jobCancelId, " +
        "       u2.id          as castId, " +
        "       u2.name        as castName, " +
        "       m.profile_code as profileCode, " +
        "       jc.order_id    as orderId, " +
        "       c.user_id      as clientId, " +
        "       u.name         as clientName, " +
        "       u.type_id      as clientType, " +
        "       jc.job_id      as jobId, " +
        "       j.job_type     as jobType, " +
        "       j.job_name     as jobName, " +
        "       jc.created_at  as createdAt, " +
        "       jc.status      as jobCancelStatus ";

    private static final String FROM_JOB_CANCEL_PAGE_SQL =
        "from job_cancel jc " +
        "         join job j on j.id = jc.job_id " +
        "         join model m on m.user_id = jc.model_id " +
        "         join settlement_order so on so.order_id = jc.order_id " +
        "         join client c on j.client_id = c.user_id " +
        "         join user u on c.user_id = u.id " +
        "         join user u2 on u2.id = m.user_id " +
        "         right join (select jc2.job_id, MIN(jc2.id) " +
        "                     from job_cancel jc2 " +
        "                     group by jc2.job_id " +
        "                     order by jc2.id desc) as rs on jc.job_id = rs.job_id ";


    private static final String SELECT_JOB_CANCEL_ALL_SQL =
            "select distinct jc.job_id      as jobId, " +
                    "       j.job_type     as jobType, " +
                    "       u.type_id      as clientType ";


    private static final String FROM_JOB_CANCEL_ALL_SQL =
            "from job_cancel jc " +
                    "         join job j on j.id = jc.job_id " +
                    "         join model m on m.user_id = jc.model_id " +
                    "         join client c on j.client_id = c.user_id " +
                    "         join user u on c.user_id = u.id " +
                    "         right join (select jc2.job_id, MIN(jc2.id) " +
                    "                     from job_cancel jc2 " +
                    "                     group by jc2.job_id " +
                    "                     order by jc2.id desc) as rs on jc.job_id = rs.job_id ";


    private static final String GET_JOB_CANCEL_PAGE_SQL = SELECT_JOB_CANCEL_PAGE_SQL + FROM_JOB_CANCEL_PAGE_SQL;

    private static final String GET_JOB_CANCEL_ALL_SQL = SELECT_JOB_CANCEL_ALL_SQL + FROM_JOB_CANCEL_ALL_SQL;

    private static final String COUNT_JOB_CANCEL_PAGE_SQL = "select count(1) " + FROM_JOB_CANCEL_PAGE_SQL;

    private static final String GET_JOB_CANCEL_DETAIL_SQL =
        "select jc.id as jobCancelId," +
        "j.clientId as clientId," +
        "u.name as name," +
        "u.typeId as clientType," +
        "c.corporateAbbreviation as corporateAbbreviation," +
        "c.usageCorporateAbbreviation as usageCorporateAbbreviation," +
        "jc.jobId as jobId," +
        "j.jobType as jobType," +
        "j.jobName as jobName," +
        "jc.type as type," +
        "jc.rate as rate," +
        "jc.amount as amount," +
        "jc.modelId as modelId," +
        "u2.name as modelName," +
        "m.profileCode as profileCode," +
        "jc.reason as reason," +
        "jc.orderId as orderId," +
        "so.paymentType as paymentType," +
        "jc.remarks as remarks," +
        "jc.status as status " +
        "from JobCancelEntity jc " +
        "join Job j on j.id = jc.jobId " +
        "join Client c on j.clientId = c.userId " +
        "join User u on c.userId = u.id " +
        "join SettlementOrder so on jc.orderId = so.orderId " +
        "join Model m on jc.modelId = m.userId " +
        "join User u2 on m.userId = u2.id " +
        "where jc.id = :cancelId";

    private static final String GET_JOB_DETAIL_DTO_SQL =
        "SELECT j.id as jobId,\n" +
        "       j.client_id as clientId,\n" +
        "       j.job_name as jobName,\n" +
        "       j.main as main,\n" +
        "       j.url as url,\n" +
        "       j.offer_type as offerType,\n" +
        "       j.work_start_datetime as workStartDatetime,\n" +
        "       j.work_end_datetime as workEndDatetime,\n" +
        "       j.work_meeting_datetime as workMeetingDatetime,\n" +
        "       j.work_details as workDetails,\n" +
        "       cast(j.weather_condition as signed) as weatherCondition,\n" +
        "       j.in_bad_condition as inBadCondition,\n" +
        "       j.work_prefecture_id as workPrefectureId,\n" +
        "       j.work_place as workPlace,\n" +
        "       j.work_address as workAddress,\n" +
        "       j.client_preparation as clientPreparation,\n" +
        "       j.client_preparation_detail as clientPreparationDetail,\n" +
        "       cast(j.cast_preparation as signed) as castPreparation,\n" +
        "       j.cast_preparation_detail as castPreparationDetail,\n" +
        "       cast(oi.sns_usage as signed) as snsUsage,\n" +
        "       oi.sns_post_count as snsPostCount,\n" +
        "       cast(oi.sns_post_condition as signed) as snsPostCondition,\n" +
        "       oi.sns_url as snsUrl,\n" +
        "       oi.sns_post_condition_detail as snsPostConditionDetail,\n" +
        "       cast(j.sns_check_option_before_posting as signed) as snsCheckOptionBeforePosting,\n" +
        "       cast(j.sns_report as signed) as snsReport,\n" +
        "       cast(oi.copyrighted_matterial_limit as signed) as copyrightedMatterialLimit,\n" +
        "       oi.image_usage_start as imageUsageStart,\n" +
        "       oi.image_usage_end as imageUsageEnd,\n" +
        "       oi.image_usage_no_limit as imageUsageNoLimit,\n" +
        "       oi.information_place as informationPlace,\n" +
        "       oi.copyrighted_matterial_place_detail as copyrightedMatterialPlaceDetail,\n" +
        "       oi.accepts_suggestions as acceptsSuggestions,\n" +
        "       oi.contention_scope as contentionScope,\n" +
        "       oi.contention_start as contentionStart,\n" +
        "       oi.contention_end as contentionEnd,\n" +
        "       oi.information_release as informationRelease,\n" +
        "       j.appearance_fee as appearanceFee,\n" +
        "       j.applicant_count as applicantCount,\n" +
        "       cast(j.gender as signed) as gender,\n" +
        "       cast(j.recruitment_age_min as signed) as recruitmentAgeMin,\n" +
        "       cast(j.recruitment_age_max as signed) as recruitmentAgeMax,\n" +
        "       j.recruitment_notes as recruitmentNotes,\n" +
        "       cast(j.job_type as signed) as jobType,\n" +
        "       j.recruitment_start_datetime as recruitmentStartDatetime,\n" +
        "       j.recruitment_end_datetime as recruitmentEndDatetime,\n" +
        "       j.selection_method as selectionMethod,\n" +
        "       j.selection_announcement as selectionAnnouncement,\n" +
        "       j.job_details as jobDetails,\n" +
        "       j.main_img as mainImg,\n" +
        "       j.job_catch_copy as catchCopy,\n" +
        "       j.img1 as img1,\n" +
        "       j.img1_caption as img1Caption,\n" +
        "       j.img2 as img2,\n" +
        "       j.img2_caption as img2Caption,\n" +
        "       j.img3 as img3,\n" +
        "       j.img3_caption as img3Caption,\n" +
        "       j.picture1_caption as picture1Caption,\n" +
        "       j.picture2_caption as picture2Caption,\n" +
        "       j.movie_caption as movieCaption,\n" +
        "       j.free_question1 as freeQuestion1,\n" +
        "       j.free_question2 as freeQuestion2,\n" +
        "       j.free_question3 as freeQuestion3,\n" +
        "       j.free_question4 as freeQuestion4,\n" +
        "       j.free_question5 as freeQuestion5,\n" +
        "       cast(j.open_flag as signed) as openFlag,\n" +
        "       j.pass_level as passLevel,\n" +
        "       cast(j.approval_status as signed) as approvalStatus,\n" +
        "       j.approval_notes as approvalNotes,\n" +
        "       cast(j.report_flag as signed) as reportFlag,\n" +
        "       u.name as clientName,\n" +
        "       j.client_details as clientDetails,\n" +
        "       j.transportation_fee as transportationFee,\n" +
        "       cast(j.transportation_fee_type as signed) as transportationFeeType,\n" +
        "       j.notes as notes,\n" +
        "       cast(j.recommend_level as signed) as recommendLevel,\n" +
        "       j.recommend_img as recommendImg,\n" +
        "       cast(j.set_limit as signed) as setLimit,\n" +
        "       j.show_agencies as showAgencies\n" +
        "FROM job j\n" +
        "         join client c on j.client_id = c.user_id\n" +
        "         join user u on c.user_id = u.id\n" +
        "         join offer_item oi on j.id = oi.job_id\n" +
        "where j.id = :jobId";

    private static final String GET_CAST_MESSAGE_CANCEL_SQL =
            "SELECT jc.job_id as jobId, jc.model_id as modelId, cast(jc.type as signed) as cancelType " +
                    "FROM job_cancel jc " +
                    "         join (select MAX(jc2.id) as id, jc2.status as status " +
                    "               from job_cancel jc2 " +
                    "               group by jc2.job_id, jc2.model_id, jc2.order_type " +
                    "               having jc2.order_type = 0 " +
                    "                  and jc2.job_id in (:jobIds) " +
                    "                  and jc2.model_id = :modelId) as tmp on jc.id = tmp.id " +
                    "WHERE jc.status = 1";

    private static final String GET_CAST_MESSAGE_CANCEL_BY_MAP_SQL =
            "SELECT jc.job_id as jobId, jc.model_id as modelId, " +
                    "       cast(jc.type as signed) as cancelType " +
                    "FROM job_cancel jc " +
                    "         JOIN (SELECT MAX(jc.id) id, order_id " +
                    "               FROM job_cancel jc " +
                    "               GROUP BY jc.job_id, jc.model_id, jc.order_id, jc.order_type " +
                    "               HAVING jc.order_type = 0 " +
                    "                  and (:jobIdAndModelId)) jc2 " +
                    "              ON jc.id = jc2.id " +
                    "where jc.status = 1";

    private static final String ORDER_BY = " ORDER BY jc.id DESC";

    @Override
    @Transactional
    public void createJobCancel(SaveJobCancelCommand query) {
        validateJob(true, query);
        List<JobCancelEntity> entities = toListJobCancelEntities(query);

        if (!CollectionUtils.isEmpty(entities)) {
            // Send mail to client after create cancel (Only client)
            sendMailCancel(query, entities);

            jobCancelRepository.saveAll(entities);
        }
    }

    @Override
    public PageDto<JobCancelDto> getJobCancelPage(SearchJobCancelQuery searchQuery) {
        Pageable pageable = PageUtils.toDataPageable(searchQuery);
        String sql = GET_JOB_CANCEL_PAGE_SQL + createWhereSearchQuery(searchQuery) + ORDER_BY;
        String countSql = COUNT_JOB_CANCEL_PAGE_SQL + createWhereSearchQuery(searchQuery);
        Map<String, Object> params = new HashMap<>();
        if (StringUtils.isNotBlank(searchQuery.getKeyword())) {
            // Check if keyword is a job token
            if (Boolean.TRUE.equals(searchQuery.getChooseJobId()) && !searchQuery.getKeyword().matches("\\d*")) {
                try {
                    Long jobId = BigIntObfuscator.deobfuscate(searchQuery.getKeyword());
                    params.put("keyword", "%" + jobId + "%");
                } catch (Exception e) {
                    String a = searchQuery.getKeyword().replaceAll("[^\\d]", "");
                    Long jobId = Long.parseLong(a);
                    params.put("keyword", "%" + jobId + "%");
                    e.printStackTrace();
                }
            } else {
                params.put("keyword", "%" + searchQuery.getKeyword() + "%");
            }
        }

        Query countQuery = entityManager.createNativeQuery(countSql);
        params.forEach(countQuery::setParameter);
        BigInteger countResult = (BigInteger) countQuery.getSingleResult();

        Query query = entityManager.createNativeQuery(sql, Tuple.class);
        params.forEach(query::setParameter);
        List<Tuple> tuples = query
            .setFirstResult(pageable.getPageSize() * pageable.getPageNumber())
            .setMaxResults(pageable.getPageSize())
            .getResultList();
        List<JobCancelDto> list = tuples
            .stream()
            .map(JobCancelServiceImpl::toJobCancelDto)
            .collect(Collectors.toList());
        Map<Long, List<JobCancelDto>> map = list
            .stream()
            .collect(
                Collectors.groupingBy(
                    JobCancelDto::getJobId,
                    LinkedHashMap::new,
                    Collectors.collectingAndThen(
                        Collectors.toList(),
                        cancelList ->
                            cancelList
                                .stream()
                                .sorted(
                                    Comparator
                                        .comparing(JobCancelDto::getCastId)
                                        .thenComparing(JobCancelDto::getOrderId)
                                )
                                .collect(Collectors.toList())
                    )
                )
            );
//        List<JobCancelDto> allValues = map.values().stream().flatMap(List::stream).collect(Collectors.toList());
        Page<JobCancelDto> page = new PageImpl<>(list, pageable, countResult.intValue());

        return PageUtils.toPageDto(page);
    }

    @Override
    public List<JobCancelLightDto> getJobCancelAll() {
        String queryAll = GET_JOB_CANCEL_ALL_SQL + ORDER_BY;
        Query query = entityManager
                .createNativeQuery(queryAll, Tuple.class);
        List<Tuple> tuples = query.getResultList();
        return tuples.stream()
                .map(this::toJobCancelLightDto)
                .collect(Collectors.toList());
    }

    private JobCancelLightDto toJobCancelLightDto(Tuple tuple) {
        JobCancelLightDto dto = new JobCancelLightDto();
        dto.setJobId(tuple.get("jobId", BigInteger.class).longValue());
        dto.setJobToken(BigIntObfuscator.obfuscateForJobId(tuple.get("jobId", BigInteger.class).longValue(), convertBooleanToByte(tuple.get("jobType", Boolean.class))));
        dto.setJobType(convertBooleanToByte(tuple.get("jobType", Boolean.class)));
        dto.setClientType(tuple.get("clientType", Byte.class));

        return dto;
    }

    @Override
    @Transactional
    public void createJobCancel(AdminSaveJobCancelCommand command) {
        validateJob(false, command);

        List<JobCancelEntity> entities = toListJobCancelEntities(command);

        if (!CollectionUtils.isEmpty(entities)) {
            jobCancelRepository.saveAll(entities);
        }
        for (JobCancelEntity entity: entities) {
            // Send mail cancel to client before save
            try {
                sendMailAdminApproveCancel(entity);
            } catch (MessagingException e) {
                log.error(e.getMessage());
            }
        }
    }

    @Override
    @Transactional
    public void updateJobCancel(AdminEditJobCancelCommand query) {
        JobCancelEntity entity = getJobCancel(query.getId());

        validateJobCancelUpdate(entity);

        entity.setType(query.getType());
        entity.setRemarks(query.getRemarks());
        entity.setAmount(query.getAmount());
        entity.setRate(query.getRate());
        entity.setReason(query.getReason());

        jobCancelRepository.save(entity);
    }

    @Override
    public JobCancelDetailDto getJobCancelDetail(Long cancelId) {
        Tuple tuple = entityManager
            .createQuery(GET_JOB_CANCEL_DETAIL_SQL, Tuple.class)
            .setParameter("cancelId", cancelId)
            .getSingleResult();
        return toJobCancelDetailDto(tuple);
    }

    @Override
    public List<ModelCancelDto> getModelCancelInJob(String jobToken, long clientId) {
        final long jobId = BigIntObfuscator.deobfuscate(jobToken);

        Job job = getJob(jobId);

        if (!cciProperties.isStartCCInvoice(job.getWorkStartDatetime())) {
            throw ErrorCode.JOB_START_DATE_INVALID.asException(
                "キャストの稼動開始日が10月1日以降のオファーに対してのみキャンセル申請を作成することができます。"
            );
        }

        List<Tuple> typedQuery = entityManager
            .createNativeQuery(GET_MODEL_IN_JOB, Tuple.class)
            .setParameter("jobId", jobId)
            .setParameter("clientId", clientId)
            .getResultList();

        List<ModelCancelDto> models = toModelCancelDto(typedQuery);
        List<Long> modelIds = models.stream().map(x -> x.getModelId().longValue()).collect(Collectors.toList());

        Map<Long, List<IJobCancelInfo>> mapJobCancel = getJobCancel(jobId, modelIds);

        if (!CollectionUtils.isEmpty(mapJobCancel)) {
            Map<Long, Boolean> mapCancel = new HashMap<>();
            List<Long> modelIsCancel = new ArrayList<>();

            mapJobCancel.forEach((key, value) -> {
                IJobCancelInfo remuneration = value
                    .stream()
                    .filter(x -> !x.getAddSettlementFlag())
                    .findFirst()
                    .orElse(null);

                if (ObjectUtils.isNotEmpty(remuneration)) {
                    // Check with remuneration order
                    switch (CancelStatus.getEnum(remuneration.getStatus())) {
                        case APPROVE: // Model can not cancel
                            modelIsCancel.add(key);
                            break;
                        case WAIT: // Model inactive
                            mapCancel.put(key, false);
                            break;
                        case REJECT:
                            if (
                                value
                                    .stream()
                                    .anyMatch(y ->
                                        y.getAddSettlementFlag() && y.getStatus() == CancelStatus.WAIT.getValue()
                                    )
                            ) {
                                mapCancel.put(key, false); //Model inactive
                            } else {
                                mapCancel.put(key, true); //Model active
                            }
                            break;
                    }
                }
            });

            // Filter and set is active
            List<ModelCancelDto> result = models
                .stream()
                .filter(x -> !modelIsCancel.contains(x.getModelId()))
                .collect(Collectors.toList());

            if (CollectionUtils.isEmpty(result)) {
                throw ErrorCode.JOB_CAN_NOT_CANCEL.asException();
            }

            result.forEach(x -> {
                if (mapCancel.containsKey(x.getModelId())) {
                    x.setActive(mapCancel.get(x.getModelId()));
                }
            });

            result.sort(Comparator.comparing(ModelCancelDto::getModelId));
            return result;
        }

        models.sort(Comparator.comparing(ModelCancelDto::getModelId));
        return models;
    }

    @Override
    @Transactional
    public void approveJobCancel(Long id) {
        JobCancelEntity entity = getJobCancel(id);

        validateJobCancelApproval(entity);

        payRequestCancel(entity);

        entity.setStatus(CancelStatus.APPROVE.getValue());
        entity.setUpdatedAt(LocalDateTime.now());

        // Send mail cancel to client before save
        try {
            sendMailAdminApproveCancel(entity);
        } catch (MessagingException e) {
            log.error(e.getMessage());
        }

        jobCancelRepository.save(entity);

        // Save message when cancel with job paid remuneration
        if (OrderType.REMUNERATION.getValue() == entity.getOrderType()) {
            createMessage(entity);
        }
    }

    private void sendMailAdminApproveCancel(JobCancelEntity entity) throws MessagingException {
        Tuple tuple = entityManager
                .createQuery(GET_JOB_CANCEL_FOR_MAIL, Tuple.class)
                .setParameter("jobCancelId", entity.getId())
                .getSingleResult();

        JobCancelForMailDto infoDto = toJobCancelForMailDto(tuple);

        // Send to client
        String key = infoDto.getOrderId() + "-" + infoDto.getJobToken();
        String encodedJobId = Base64.getEncoder().encodeToString(key.getBytes());
        String mailMessage = MailMessageUtils.adminApproveJobCancelMessage(encodedJobId, infoDto);
        mailerService.sendMailWithReply(infoDto.getClientEmail(), JOB_CANCEL_ADMIN_APPROVE, mailMessage, REPLY_TO);
    }

    private static JobCancelForMailDto toJobCancelForMailDto(Tuple tuples) {
        JobCancelForMailDto dto = new JobCancelForMailDto();
        dto.setJobCancelId(tuples.get("jobCancelId", Long.class));
        dto.setClientName(tuples.get("clientName", String.class));
        dto.setClientEmail(tuples.get("clientEmail", String.class));
        dto.setSubdomain(tuples.get("subdomain", String.class));
        dto.setJobId(tuples.get("jobId", Long.class));
        dto.setJobName(tuples.get("jobName", String.class));
        dto.setJobToken(BigIntObfuscator.obfuscateForJobId(tuples.get("jobId", Long.class), tuples.get("jobType", Byte.class)));
        dto.setCastName(tuples.get("castName", String.class));
        dto.setProfileCode(tuples.get("profileCode", String.class));
        dto.setOrderId(tuples.get("orderId", Long.class));
        dto.setUsageCorporateAbbreviation(tuples.get("usageCorporateAbbreviation", Byte.class));
        dto.setCorporateAbbreviation(tuples.get("corporateAbbreviation", String.class));
        return dto;
    }

    public void validateJobCancelUpdate(JobCancelEntity entity) {
        if (entity.getStatus() != CancelStatus.WAIT.getValue()) {
            throw ErrorCode.REQUEST_CANCEL_CANNOT_UPDATE.asException();
        }
    }

    private void validateJobCancelApproval(JobCancelEntity entity) {
        if (
            (entity.getType() == 0 && Objects.isNull(entity.getAmount())) ||
            (
                entity.getType() == 1 &&
                (Objects.isNull(entity.getRate()) || entity.getRate() < 0 || entity.getRate() > 100)
            )
        ) {
            throw ErrorCode.JOB_CAN_NOT_APPROVE.asException(
                String.format("JobCancel can't approve. id %s", entity.getId())
            );
        }

        if (entity.getStatus() != CancelStatus.WAIT.getValue()) {
            throw ErrorCode.REQUEST_CANCEL_APPROVED.asException();
        }
    }

    private void payRequestCancel(JobCancelEntity jobCancel) {
        try {
            LocalDateTime now = LocalDateTime.now();
            ClientSettlement clientSettlement = findClientSettlementByJobId(jobCancel.getJobId());
            boolean isClientUseCardPaymentType =
                clientSettlement.getPaymentType() == Constants.ClientSettlement.PaymentType.CARD.get();
            long orderId = jobCancel.getOrderId();
            SettlementCancelEntity settlementCancelEntity = settlementCancelRepository.findByOrderId(orderId);
            long currentInvoiceAmount = calcCurrentInvoiceAmount(settlementCancelEntity, orderId);
            long remainInvoiceAmount = Math.max(currentInvoiceAmount - jobCancel.getAmount(), 0);

            if (isClientUseCardPaymentType && jobCancel.getAmount() > 0) {
                if (remainInvoiceAmount == 0) {
                    creditService.deleteCCI(new CreditCardDeleteDto(orderId));
                } else {
                    creditService.change(new CreditCardChangeDto(remainInvoiceAmount, orderId));
                }
            }
            saveSettlementCancel(settlementCancelEntity, orderId, remainInvoiceAmount, now);
            saveSettlementCancelItem(orderId, jobCancel.getId(), clientSettlement.getPaymentType(), now);
        } catch (GCSCreditServiceException | GCSEntityNotFoundException e) {
            throw ErrorCode.SONY_PAYMENT_ERROR.asException();
        }
    }

    private long calcCurrentInvoiceAmount(SettlementCancelEntity settlementCancelEntity, long orderId) {
        if (Objects.nonNull(settlementCancelEntity)) {
            return settlementCancelEntity.getRemainInvoiceAmount();
        } else {
            SettlementOrder settlementOrder = settlementOrderRepository
                .findById(orderId)
                .orElseThrow(() -> new BCCEntityNotFoundException("SettlementOrder not found by orderId: " + orderId));
            return settlementOrder.getInvoiceAmount();
        }
    }

    private void saveSettlementCancel(
        SettlementCancelEntity entity,
        long orderId,
        long remainInvoiceAmount,
        LocalDateTime now
    ) {
        if (Objects.nonNull(entity)) {
            entity.setUpdatedAt(now);
        } else {
            entity = new SettlementCancelEntity();
            entity.setOrderId(orderId);
            entity.setCreatedAt(now);
        }
        entity.setRemainInvoiceAmount(remainInvoiceAmount);
        settlementCancelRepository.save(entity);
    }

    private void saveSettlementCancelItem(long orderId, long jobCancelId, byte paymentType, LocalDateTime now) {
        SettlementCancelItemEntity entity = new SettlementCancelItemEntity();
        entity.setJobCancelId(jobCancelId);
        entity.setOrderId(orderId);
        entity.setPaymentType(paymentType);
        entity.setCreatedAt(now);
        settlementCancelItemRepository.save(entity);
    }

    private ClientSettlement findClientSettlementByJobId(Long jobId) {
        return jobCancelRepository
            .findByJobId(jobId)
            .orElseThrow(() -> new BCCEntityNotFoundException("ClientSettlement not found by jobId: " + jobId));
    }

    @Override
    @Transactional
    public void rejectJobCancel(Long jobCancelId) {
        JobCancelEntity entity = getJobCancel(jobCancelId);

        if (entity.getStatus() != CancelStatus.WAIT.getValue()) {
            throw ErrorCode.REQUEST_CANCEL_REJECTED.asException();
        }

        entity.setStatus(CancelStatus.REJECT.getValue());
        entity.setUpdatedAt(LocalDateTime.now());

        jobCancelRepository.save(entity);

        // Send mail cancel to client after save
        try {
            sendMailAdminRejectCancel(entity);
        } catch (MessagingException e) {
            log.error(e.getMessage());
        }
    }

    private void sendMailAdminRejectCancel(JobCancelEntity entity) throws MessagingException {
        Tuple tuple = entityManager
                .createQuery(GET_JOB_CANCEL_FOR_MAIL, Tuple.class)
                .setParameter("jobCancelId", entity.getId())
                .getSingleResult();

        JobCancelForMailDto infoDto = toJobCancelForMailDto(tuple);

        // Send to client
        String key = infoDto.getOrderId() + "-" + infoDto.getJobToken();
        String encodedJobId = Base64.getEncoder().encodeToString(key.getBytes());
        String mailMessage = MailMessageUtils.adminRejectJobCancelMessage(encodedJobId, infoDto);
        mailerService.sendMailWithReply(infoDto.getClientEmail(), JOB_CANCEL_ADMIN_REJECT, mailMessage, REPLY_TO);
    }

    @Override
    public boolean checkJobCancel(Long jobId, Long modelId, Byte type, Boolean isCheckReportComplete) {
        ArrayList<Byte> statuses = new ArrayList<Byte>() {
            {
                add((byte) 1);
            }
        };

        if (isCheckReportComplete) {
            statuses.add((byte) 0);
        }

        boolean isJobCancel = jobCancelRepository.checkJobCancel(jobId, modelId, statuses);
        if (isJobCancel && ObjectUtils.isNotEmpty(type)) {
            switch (type) {
                case 0: // Send message
                    throw ErrorCode.CAN_NOT_SEND_MESSAGE_WHEN_JOB_CANCEL.asException();
                case 1: // Increase remuneration
                    throw ErrorCode.CAN_NOT_INCREASE_REMUNERATION_WHEN_JOB_CANCEL.asException();
                case 2: // Report complete
                    throw ErrorCode.CAN_NOT_REPORT_COMPLETE_WHEN_JOB_CANCEL.asException();
            }
        }

        return isJobCancel;
    }

    @Override
    public List<JobCancelResponseDto> findJobCancelByStatusAndOrderId(Byte status, Long orderId) {
        List<JobCancelResponseDto> jobCancelResponseDtos = jobCancelRepository.findJobCancelByStatusAndOrderId(
            status,
            orderId
        );

        return jobCancelResponseDtos;
    }

    @Override
    public List<CastPaymentCancelDto> getCancelByCast(List<JobCancelResponseDto> jobCancelResponseDtos) {
        List<CastPaymentCancelDto> cancelByCast = new ArrayList<>();
        for (JobCancelResponseDto jc : jobCancelResponseDtos) {
            if (jc.getType() == 0) {
                cancelByCast.add(new CastPaymentCancelDto(jc.getModelName(), jc.getProfileCode()));
            }
        }
        return cancelByCast;
    }

    @Override
    public List<CastPaymentCancelDto> getCancelByClient(List<JobCancelResponseDto> jobCancelResponseDtos) {
        List<CastPaymentCancelDto> cancelByClient = new ArrayList<>();
        for (JobCancelResponseDto jc : jobCancelResponseDtos) {
            if (jc.getType() == 1) {
                cancelByClient.add(new CastPaymentCancelDto(jc.getModelName(), jc.getProfileCode()));
            }
        }
        return cancelByClient;
    }

    private static String createWhereSearchQuery(SearchJobCancelQuery query) {
        String whereQuery = "where 1 = 1 ";

        if (query.getIsSearch()) {
            if (StringUtils.isNotBlank(query.getKeyword())) {
                if (query.getChooseOrderId()) {
                    whereQuery += " and " + "(jc.order_id like :keyword)";
                }
                if (query.getChooseProfileCode()) {
                    whereQuery += " and " + "(m.profile_code like :keyword)";
                }
                if (query.getChooseJobId()) {
                    whereQuery += " and " + "(jc.job_id like :keyword)";
                }
            }
        }

        if(query.getJobCancelStatus() !=3 ) {
            whereQuery += " and " + "jc.status = " + query.getJobCancelStatus();
        }

        return whereQuery;
    }

    private static JobCancelDto toJobCancelDto(Tuple tuple) {
        JobCancelDto dto = new JobCancelDto();
        dto.setJobCancelId(tuple.get("jobCancelId", BigInteger.class).longValue());
        dto.setCastId(tuple.get("castId", BigInteger.class).longValue());
        dto.setCastName(tuple.get("castName", String.class));
        dto.setProfileCode(tuple.get("profileCode", String.class));
        dto.setOrderId(tuple.get("orderId", BigInteger.class).longValue());
        dto.setClientId(tuple.get("clientId", BigInteger.class).longValue());
        dto.setClientName(tuple.get("clientName", String.class));
        dto.setClientType(tuple.get("clientType", Byte.class));
        dto.setJobId(tuple.get("jobId", BigInteger.class).longValue());
        dto.setJobType(convertBooleanToByte(tuple.get("jobType", Boolean.class)));
        dto.setJobName(tuple.get("jobName", String.class));
        dto.setCreatedAt(tuple.get("createdAt", Timestamp.class));
        dto.setJobCancelStatus(tuple.get("jobCancelStatus", Byte.class));
        return dto;
    }

    private static List<ModelCancelDto> toModelCancelDto(List<Tuple> tuples) {
        if (CollectionUtils.isEmpty(tuples)) {
            throw ErrorCode.NON_CAST_IN_JOB.asException();
        }
        return tuples.stream().map(JobCancelServiceImpl::toModelCancelDto).collect(Collectors.toList());
    }

    private static ModelCancelDto toModelCancelDto(Tuple tuple) {
        ModelCancelDto dto = new ModelCancelDto();
        dto.setModelId(tuple.get("modelId", BigInteger.class).longValue());
        dto.setName(tuple.get("name", String.class));
        dto.setBmsImageHash1(tuple.get("bmsImageHash1", String.class));
        dto.setProfileCode(tuple.get("profileCode", String.class));
        dto.setActive(true);

        return dto;
    }

    private void validateJob(boolean isClient, SaveJobCancelCommand dto) {
        try {
            dto.setJobId(BigIntObfuscator.deobfuscate(dto.getJobToken()));
        } catch (IllegalArgumentException e) {
            throw ErrorCode.JOB_NOT_FOUND.asException("対象のオファーIDが無効です。 再度確認してください。");
        }

        Job job = jobRepository.findById(dto.getJobId()).orElse(null);

        if (ObjectUtils.isEmpty(job) || job.getDeleteFlg() == 1) {
            throw ErrorCode.JOB_NOT_FOUND.asException("対象のオファーIDが無効です。 再度確認してください。");
        }

        if (!cciProperties.isStartCCInvoice(job.getWorkStartDatetime())) {
            throw ErrorCode.JOB_START_DATE_INVALID.asException(
                "キャストの稼動開始日が10月1日以降のオファーに対してのみキャンセル申請を作成することができます。"
            );
        }

        if (CollectionUtils.isEmpty(modelRepository.findAllByProfileCodeIn(dto.getProfilesCode()))) {
            throw ErrorCode.PROFILE_CODE_NOT_EXIST.asException();
        }

        if (!jobCancelRepository.profileCodeExitInJob(dto.getJobId(), dto.getProfilesCode())) {
            throw ErrorCode.PROFILE_CODE_NOT_EXIST_IN_JOB.asException(
                "キャストは対象のオファーIDに関連付けられていません。 再度確認してください。"
            );
        }

        getModelIdByProfileCode(dto);

        if (!jobCancelRepository.jobIsPaid(dto.getJobId(), dto.getModelIds())) {
            throw ErrorCode.JOB_NOT_PAID.asException(
                "クライアントがこのオファーをCloud Castingに決済しないため、キャンセル申請ができません。"
            );
        }

        if (isClient) {
            if (!Objects.equals(job.getClientId(), dto.getClientId())) {
                throw ErrorCode.CLIENT_NOT_EXIST_IN_JOB.asException(
                    "対象のオファーIDはクライアントに関連付けられていません。 再度確認してください。"
                );
            }
            clientValidateJob(dto);
        }
    }

    private void clientValidateJob(SaveJobCancelCommand dto) {
        Map<Long, List<IJobCancelInfo>> mapJobCancel = getJobCancel(dto.getJobId(), dto.getModelIds());
        if (!CollectionUtils.isEmpty(mapJobCancel)) {
            mapJobCancel.forEach((key, value) ->
                value.forEach(y -> {
                    CancelStatus status = CancelStatus.getEnum(y.getStatus());

                    if (!y.getAddSettlementFlag() && CancelStatus.APPROVE.equals(status)) {
                        throw ErrorCode.PROFILE_CODE_IS_APPROVE.asException(
                            "一覧にこのオファーをキャンセルしたキャストが存在するため、キャンセル申請が続行できません。"
                        );
                    } else if (CancelStatus.WAIT.equals(status)) {
                        throw ErrorCode.PROFILE_CODE_IS_WAIT.asException(
                            "キャストは一覧にオファーの未処理のキャンセル申請が存在するため、キャンセル申請が続行できません。"
                        );
                    }
                })
            );
        }
    }

    private List<JobCancelEntity> toListJobCancelEntities(SaveJobCancelCommand dto) {
        List<CancelStatus> cancelStatuses = Arrays.asList(CancelStatus.WAIT, CancelStatus.APPROVE);
        List<JobCancelEntity> entities = jobCancelRepository
            .getJobInfo(dto.getJobId(), dto.getModelIds())
            .stream()
            .map(x -> toJobCancelEntity(x, dto))
            .collect(Collectors.toList());

        Map<String, String> mapEntity = new HashMap<>();

        Map<Long, List<IJobCancelInfo>> mapJobCancel = getJobCancel(dto.getJobId(), dto.getModelIds());

        if (!CollectionUtils.isEmpty(mapJobCancel)) {
            mapJobCancel.forEach((key, value) ->
                value.forEach(y -> {
                    String keyStr = y.getOrderId() + "_" + y.getModelId();
                    CancelStatus status = CancelStatus.getEnum(y.getStatus());

                    if (y.getAddSettlementFlag() && cancelStatuses.contains(status)) {
                        mapEntity.put(keyStr, keyStr);
                    } else if (!y.getAddSettlementFlag() && cancelStatuses.contains(status)) {
                        mapEntity.put(keyStr, keyStr);
                    }
                })
            );

            entities =
                entities
                    .stream()
                    .filter(x -> {
                        String key = x.getOrderId() + "_" + x.getModelId();
                        return !mapEntity.containsKey(key);
                    })
                    .collect(Collectors.toList());
        }

        return entities;
    }

    private Map<Long, List<IJobCancelInfo>> getJobCancel(Long jobId, List<Long> modelIds) {
        // Get record cancel latest by job_id, model_id, order_type
        return jobCancelRepository
            .getJobCancelInfo(jobId, modelIds)
            .stream()
            .collect(
                Collectors.groupingBy(IJobCancelInfo::getModelId, HashMap::new, Collectors.toCollection(ArrayList::new))
            );
    }

    private void getModelIdByProfileCode(SaveJobCancelCommand dto) {
        List<Long> modelIds = modelRepository.findAllByProfileCodeIn(dto.getProfilesCode());

        if (CollectionUtils.isEmpty(modelIds)) {
            throw ErrorCode.PROFILE_CODE_NOT_EXIST.asException();
        }

        dto.setModelIds(modelIds);
    }

    private void sendMailCancel(SaveJobCancelCommand dto, List<JobCancelEntity> entities) {
        List typedQuery = entityManager
            .createNativeQuery(GET_JOB_INFO, Tuple.class)
            .setParameter("jobId", dto.getJobId())
            .setParameter("clientId", dto.getClientId())
            .setParameter("modelIds", dto.getModelIds())
            .getResultList();

        JobInfoDto infoDto = toJobInfo(dto.getJobId(), typedQuery);

        try {
            sendMailCancelForAdmin(infoDto, dto, entities);
        } catch (MessagingException e) {
            log.error(e.getMessage());
        }

        try {
            String mailContent = MailUtils
                .getMailContent(CANCEL_MAIL_TEMPLATE)
                .replace("%%jobToken%%", BigIntObfuscator.obfuscateForJobId(dto.getJobId(), infoDto.getJobType()))
                .replace("%%jobName%%", infoDto.getJobName())
                .replace("%%clientName%%", infoDto.getClientName())
                .replace(
                    "%%models%%",
                    infoDto
                        .getCasts()
                        .stream()
                        .map(JobInfoDto.CastInfoDto::getModelName)
                        .collect(Collectors.joining(", "))
                )
                .replace("%%type%%", CancelType.getEnum(dto.getCancelType().getValue()).getName())
                .replace("%%reason%%", dto.getReason());

            Runnable myRunnable = () -> {
                try {
                    mailerService.sendHtmlMail(infoDto.getEmail(), SUBJECT_CANCEL, mailContent);
                } catch (MessagingException e) {
                    log.error(e.getMessage());
                }
            };

            Thread thread = new Thread(myRunnable);
            thread.start();
        } catch (IOException e) {
            log.error(e.getMessage());
        }
    }

    private void sendMailCancelForAdmin(JobInfoDto infoDto, SaveJobCancelCommand dto, List<JobCancelEntity> entities) throws MessagingException {
        List<String> orderIds = new ArrayList<>();
        for (JobCancelEntity entity: entities) {
            orderIds.add(entity.getOrderId().toString());
        }
        String strOrderIds = String.join(", ", orderIds);
        String jobToken = BigIntObfuscator.obfuscateForJobId(infoDto.getJobId(), infoDto.getJobType());
        String mailMessage = MailMessageUtils.adminNotifyJobCancelMessage(infoDto, strOrderIds, jobToken);
        mailerService.sendMail(ADMIN_MAIL, ADMIN_NOTIFY_CREATE_CANCEL, mailMessage);
    }

    private static JobInfoDto toJobInfo(long jobId, List<Tuple> tuples) {
        if (CollectionUtils.isEmpty(tuples)) {
            throw new BCCEntityNotFoundException(String.format("Job info not found . jobId %s ", jobId));
        }

        JobInfoDto infoDto = new JobInfoDto();

        infoDto.setJobId(tuples.get(0).get("jobId", BigInteger.class).longValue());
        infoDto.setJobName(tuples.get(0).get("jobName", String.class));
        infoDto.setClientName(tuples.get(0).get("clientName", String.class));
        infoDto.setClientTypeId(tuples.get(0).get("clientTypeId", Byte.class));
        infoDto.setEmail(Crypto.decrypt(tuples.get(0).get("email", String.class)));
        infoDto.setJobType(tuples.get(0).get("jobType", Byte.class));
        // Set list cast
        infoDto.setCasts(
            tuples
                .stream()
                .map(x -> {
                    JobInfoDto.CastInfoDto cast = new JobInfoDto.CastInfoDto();
                    cast.setModelId(x.get("modelId", BigInteger.class).longValue());
                    cast.setModelName(x.get("modelName", String.class));
                    cast.setProfileCode(x.get("profileCode", String.class));
                    return cast;
                })
                .collect(Collectors.toList())
        );
        infoDto.setUsageCorporateAbbreviation(tuples.get(0).get("usageCorporateAbbreviation", BigInteger.class).byteValueExact());
        infoDto.setCorporateAbbreviation(tuples.get(0).get("corporateAbbreviation", String.class));

        return infoDto;
    }

    private void createMessage(JobCancelEntity entity) {
        String message;
        List<Message> messages = new ArrayList<>();
        switch (CancelType.getEnum(entity.getType())) {
            case CLIENT:
                message = JOB_CANCEL_CLIENT_CONTENT_SYSTEM + JOB_CANCEL_CAST_CONTACT;
                messages.addAll(createMessage(entity, JOB_CANCEL_CLIENT_CONTENT, message));
                break;
            case CAST:
                message = JOB_CANCEL_CAST_CONTENT_SYSTEM + JOB_CANCEL_CAST_CONTACT;
                messages.addAll(createMessage(entity, JOB_CANCEL_CAST_CONTENT, message));
                break;
        }

        messageRepository.saveAll(messages);
    }

    private List<Message> createMessage(JobCancelEntity jobCancel, String messageClient, String messageSystem) {
        Job job = getJob(jobCancel.getJobId());
        Subscriber subscriber = null;
        Offer offer = null;

        if (Constants.Job.Jobtype.OFFER == job.getJobType()) {
            offer = offerRepository.findOfferByJobIdAndModelId(job.getId(), jobCancel.getModelId());
        } else {
            subscriber = subscriberRepository.findSubscriberByJobIdAndModelId(job.getId(), jobCancel.getModelId());
        }

        List<Message> messages = new ArrayList<>();
        Map<Long, Byte> receivers = new HashMap<>();
        byte userType = job.getClient().getUser().getTypeId();
        boolean isEnterprise = Constants.Common.AccountType.ORGANIZER_ACCOUNT_ID == userType;

        if (isEnterprise) {
            receivers.put(job.getClientId(), Constants.Common.AccountType.ORGANIZER_ACCOUNT_ID);
        } else {
            receivers.put(job.getClientId(), Constants.Common.AccountType.CLIENT_ACCOUNT_ID);
        }

        // Create message cancel for client, enterprise, cast
        for (Map.Entry<Long, Byte> map : receivers.entrySet()) {
            messages.add(createMessage(map.getKey(), map.getValue(), messageClient, subscriber, offer)); // Message from client or ep
            messages.add(createMessage(0L, (byte) -1, messageSystem, subscriber, offer)); // Message from system
        }

        return messages;
    }

    private Message createMessage(Long senderId, Byte senderType, String message, Subscriber subscriber, Offer offer) {
        return new Message(
            ObjectUtils.isNotEmpty(subscriber) ? subscriber : offer,
            senderId, // ClientId or EpId
            senderType,
            new Date(),
            senderId,
            (byte) -1,
            message,
            Constants.Message.ReadFlg.NOT_READ,
            null,
            (byte) 0,
            null,
            null
        );
    }

    private static JobCancelDetailDto toJobCancelDetailDto(Tuple tuple) {
        JobCancelDetailDto dto = new JobCancelDetailDto();
        String clientName = "";
        String userName = tuple.get("name", String.class);
        String corporateAbbreviation = tuple.get("corporateAbbreviation", String.class);
        Byte usageCorporateAbbreviation = tuple.get("usageCorporateAbbreviation", Byte.class);

        if (Objects.isNull(usageCorporateAbbreviation) || usageCorporateAbbreviation == 0) {
            clientName = userName;
        } else if (usageCorporateAbbreviation == 1) {
            clientName = corporateAbbreviation + userName;
        } else if (usageCorporateAbbreviation == 2) {
            clientName = userName + corporateAbbreviation;
        }

        dto.setJobCancelId(tuple.get("jobCancelId", Long.class));
        dto.setClientId(tuple.get("clientId", Long.class));
        dto.setClientName(clientName);
        dto.setClientType(tuple.get("clientType", Byte.class));
        dto.setJobId(tuple.get("jobId", Long.class));
        dto.setJobType(tuple.get("jobType", Byte.class));
        dto.setJobName(tuple.get("jobName", String.class));
        dto.setType(tuple.get("type", Byte.class));
        dto.setRate(tuple.get("rate", Integer.class));
        dto.setAmount(tuple.get("amount", Long.class));
        dto.setModelId(tuple.get("modelId", Long.class));
        dto.setModelName(tuple.get("modelName", String.class));
        dto.setProfileCode(tuple.get("profileCode", String.class));
        dto.setReason(tuple.get("reason", String.class));
        dto.setOrderId(tuple.get("orderId", Long.class));
        dto.setPaymentType(tuple.get("paymentType", Byte.class));
        dto.setRemarks(tuple.get("remarks", String.class));
        dto.setStatus(tuple.get("status", Byte.class));
        return dto;
    }

    private static JobCancelEntity toJobCancelEntity(IJobCancelInfo jobCancelInfo, SaveJobCancelCommand dto) {
        JobCancelEntity entity = new JobCancelEntity();
        byte orderType = (byte) (jobCancelInfo.getAddSettlementFlag() ? 1 : 0);
        entity.setOrderType(orderType);
        entity.setJobId(dto.getJobId());
        entity.setModelId(jobCancelInfo.getModelId());
        entity.setOrderId(jobCancelInfo.getOrderId());
        entity.setReason(dto.getReason());
        entity.setType(dto.getCancelType().getValue());

        if (dto instanceof AdminSaveJobCancelCommand) {
            entity.setRemarks(((AdminSaveJobCancelCommand) dto).getRemarks());
            entity.setAmount(((AdminSaveJobCancelCommand) dto).getAmount());
            if (dto.getCancelType() == CancelType.CLIENT) {
                entity.setRate(((AdminSaveJobCancelCommand) dto).getRate());
            }
        }

        return entity;
    }

    private Job getJob(long jobId) {
        return jobRepository
            .findById(jobId)
            .orElseThrow(() -> new BCCEntityNotFoundException(String.format("Job not found. jobId %s", jobId)));
    }

    private JobCancelEntity getJobCancel(long jobCancelId) {
        return jobCancelRepository
            .findById(jobCancelId)
            .orElseThrow(() ->
                new BCCEntityNotFoundException(String.format("Job cancel not found . jobCancelId %s ", jobCancelId))
            );
    }

    private static Byte convertBooleanToByte(Boolean value) {
        return value ? (byte) 1 : (byte) 0;
    }

    @Override
    public JobDetailDto getJobDetailDto(Long jobId) {
        Query query = entityManager.createNativeQuery(GET_JOB_DETAIL_DTO_SQL, Tuple.class).setParameter("jobId", jobId);
        Tuple tuple = (Tuple) query.getSingleResult();
        return toJobDetailDto(tuple);
    }

    private JobDetailDto toJobDetailDto(Tuple tuple) {
        JobDetailDto dto = new JobDetailDto();
        long jobId = tuple.get("jobId", BigInteger.class).longValue();
        byte jobType = tuple.get("jobType", BigInteger.class).byteValueExact();
        String showAgencies = tuple.get("showAgencies", String.class);
        List<Subscriber> subscribers = new ArrayList<>();
        List<Offer> offers = new ArrayList<>();

        if (jobType == 0) {
            subscribers = subscriberRepository.findByJobId(jobId);
        } else if (jobType == 1) {
            offers = offerRepository.findByJobId(jobId);
        }

        dto.setJobId(jobId);
        dto.setClientId(tuple.get("clientId", BigInteger.class).longValue());
        dto.setJobName(tuple.get("jobName", String.class));
        dto.setMain(tuple.get("main", String.class));
        dto.setUrl(tuple.get("url", String.class));
        dto.setOfferType(tuple.get("offerType", Integer.class));
        dto.setWorkStartDatetime(tuple.get("workStartDatetime", Date.class));
        dto.setWorkEndDatetime(tuple.get("workEndDatetime", Date.class));
        dto.setWorkMeetingDatetime(tuple.get("workMeetingDatetime", Date.class));
        dto.setWorkDetails(tuple.get("workDetails", String.class));
        dto.setWeatherCondition(
            tuple.get("weatherCondition", BigInteger.class) == null
                ? null
                : tuple.get("weatherCondition", BigInteger.class).byteValueExact()
        );
        dto.setInBadCondition(tuple.get("inBadCondition", String.class));
        dto.setWorkPrefectureId(tuple.get("workPrefectureId", String.class));
        dto.setWorkPlace(tuple.get("workPlace", String.class));
        dto.setWorkAddress(tuple.get("workAddress", String.class));
        dto.setClientPreparation(tuple.get("clientPreparation", String.class));
        dto.setClientPreparationDetail(tuple.get("clientPreparationDetail", String.class));
        dto.setCastPreparation(
            tuple.get("castPreparation", BigInteger.class) == null
                ? null
                : tuple.get("castPreparation", BigInteger.class).byteValueExact()
        );
        dto.setCastPreparationDetail(tuple.get("castPreparationDetail", String.class));
        dto.setSnsUsage(
            tuple.get("snsUsage", BigInteger.class) == null
                ? null
                : tuple.get("snsUsage", BigInteger.class).byteValueExact()
        );
        dto.setSnsPostCount(tuple.get("snsPostCount", Integer.class));
        dto.setSnsPostCondition(
            tuple.get("snsPostCondition", BigInteger.class) == null
                ? null
                : tuple.get("snsPostCondition", BigInteger.class).byteValueExact()
        );
        dto.setSnsUrl(tuple.get("snsUrl", String.class));
        dto.setSnsPostConditionDetail(tuple.get("snsPostConditionDetail", String.class));
        dto.setSnsCheckOptionBeforePosting(
            tuple.get("snsCheckOptionBeforePosting", BigInteger.class) == null
                ? null
                : tuple.get("snsCheckOptionBeforePosting", BigInteger.class).byteValueExact()
        );
        dto.setSnsReport(
            tuple.get("snsReport", BigInteger.class) == null
                ? null
                : tuple.get("snsReport", BigInteger.class).byteValueExact()
        );
        dto.setCopyrightedMatterialLimit(
            tuple.get("copyrightedMatterialLimit", BigInteger.class) == null
                ? null
                : tuple.get("copyrightedMatterialLimit", BigInteger.class).byteValueExact()
        );
        dto.setImageUsageStart(tuple.get("imageUsageStart", Date.class));
        dto.setImageUsageEnd(tuple.get("imageUsageEnd", Date.class));
        dto.setImageUsageNoLimit(tuple.get("imageUsageNoLimit", Byte.class));
        dto.setInformationPlace(tuple.get("informationPlace", String.class));
        dto.setCopyrightedMatterialPlaceDetail(tuple.get("copyrightedMatterialPlaceDetail", String.class));
        dto.setAcceptsSuggestions(tuple.get("acceptsSuggestions", Boolean.class));
        dto.setContentionScope(tuple.get("contentionScope", String.class));
        dto.setContentionStart(tuple.get("contentionStart", Date.class));
        dto.setContentionEnd(tuple.get("contentionEnd", Date.class));
        dto.setInformationRelease(tuple.get("informationRelease", Date.class));
        dto.setAppearanceFee(tuple.get("appearanceFee", Integer.class));
        dto.setApplicantCount(tuple.get("applicantCount", Integer.class));
        dto.setGender(
            tuple.get("gender", BigInteger.class) == null
                ? null
                : tuple.get("gender", BigInteger.class).byteValueExact()
        );
        dto.setRecruitmentAgeMin(
            tuple.get("recruitmentAgeMin", BigInteger.class) == null
                ? null
                : tuple.get("recruitmentAgeMin", BigInteger.class).byteValueExact()
        );
        dto.setRecruitmentAgeMax(
            tuple.get("recruitmentAgeMax", BigInteger.class) == null
                ? null
                : tuple.get("recruitmentAgeMax", BigInteger.class).byteValueExact()
        );
        dto.setRecruitmentNotes(tuple.get("recruitmentNotes", String.class));
        dto.setJobType(jobType);
        dto.setRecruitmentStartDatetime(tuple.get("recruitmentStartDatetime", Date.class));
        dto.setRecruitmentEndDatetime(tuple.get("recruitmentEndDatetime", Date.class));
        dto.setSelectionMethod(tuple.get("selectionMethod", String.class));
        dto.setSelectionAnnouncement(tuple.get("selectionAnnouncement", Date.class));
        dto.setJobDetails(tuple.get("jobDetails", String.class));
        dto.setMainImg(tuple.get("mainImg", String.class));
        dto.setCatchCopy(tuple.get("catchCopy", String.class));
        dto.setJobToken(BigIntObfuscator.obfuscateForJobId(jobId, jobType));
        dto.setImg1(tuple.get("img1", String.class));
        dto.setImg1Caption(tuple.get("img1Caption", String.class));
        dto.setImg2(tuple.get("img2", String.class));
        dto.setImg2Caption(tuple.get("img2Caption", String.class));
        dto.setImg3(tuple.get("img3", String.class));
        dto.setImg3Caption(tuple.get("img3Caption", String.class));
        dto.setPicture1Caption(tuple.get("picture1Caption", String.class));
        dto.setPicture2Caption(tuple.get("picture2Caption", String.class));
        dto.setMovieCaption(tuple.get("movieCaption", String.class));
        dto.setFreeQuestion1(tuple.get("freeQuestion1", String.class));
        dto.setFreeQuestion2(tuple.get("freeQuestion2", String.class));
        dto.setFreeQuestion3(tuple.get("freeQuestion3", String.class));
        dto.setFreeQuestion5(tuple.get("freeQuestion4", String.class));
        dto.setFreeQuestion1(tuple.get("freeQuestion5", String.class));
        dto.setOpenFlag(
            tuple.get("openFlag", BigInteger.class) == null
                ? null
                : tuple.get("openFlag", BigInteger.class).byteValueExact()
        );
        dto.setPassLevel(tuple.get("passLevel", Short.class));
        dto.setApprovalStatus(tuple.get("approvalStatus", BigInteger.class).byteValueExact());
        dto.setApprovalNotes(tuple.get("approvalNotes", String.class));
        dto.setReportFlag(tuple.get("reportFlag", BigInteger.class).byteValueExact());
        dto.setClientName(tuple.get("clientName", String.class));
        dto.setClientDetails(tuple.get("clientDetails", String.class));
        dto.setTransportationFee(tuple.get("transportationFee", Integer.class));
        dto.setTransportationFeeType(
            tuple.get("transportationFeeType", BigInteger.class) == null
                ? null
                : tuple.get("transportationFeeType", BigInteger.class).byteValueExact()
        );
        dto.setNotes(tuple.get("notes", String.class));
        dto.setRecommendLevel(
            tuple.get("recommendLevel", BigInteger.class) == null
                ? null
                : tuple.get("recommendLevel", BigInteger.class).byteValueExact()
        );
        dto.setRecommendImg(tuple.get("recommendImg", String.class));
        dto.setSetLimit(
            tuple.get("setLimit", BigInteger.class) == null
                ? null
                : tuple.get("setLimit", BigInteger.class).byteValueExact()
        );

        if (jobType == 0) {
            dto.setUnratedFlag(JobDto.unratedSubscriber(subscribers));
            dto.setTotalSubscriber(subscribers.size());
        } else if (jobType == 1) {
            dto.setUnratedFlag(JobDto.unratedOffer(offers));
            dto.setTotalSubscriber(offers.size());
        }
        dto.setShowAgencyList(StringUtils.isEmpty(showAgencies) ? null : Arrays.asList(showAgencies.split(",")));
        dto.setTagNotPublicList(jobNotPublicByTagService.findTagsByJobId(jobId));

        return dto;
    }

    @Override
    public List<CastMessageCancelDto> getCastMessageCancel(List<Long> jobIdList, Long modelId) {
        Query query = entityManager
                .createNativeQuery(GET_CAST_MESSAGE_CANCEL_SQL, Tuple.class)
                .setParameter("jobIds", jobIdList)
                .setParameter("modelId", modelId);
        List<Tuple> tuples = query.getResultList();
        List<CastMessageCancelDto> list = tuples.stream()
                .map(this::toCastMessageCancelDto)
                .collect(Collectors.toList());
        return list;
    }

    private CastMessageCancelDto toCastMessageCancelDto(Tuple tuple) {
        return CastMessageCancelDto
                .builder()
                .jobId(tuple.get("jobId", BigInteger.class).longValue())
                .modelId(tuple.get("modelId", BigInteger.class).longValue())
                .cancelType(tuple.get("cancelType", BigInteger.class).intValue())
                .build();
    }

    @Override
    public List<CastMessageCancelDto> getCastMessageCancel(Map<Long, List<Long>> jobIdAndModelIdMap) {
        StringBuilder input = new StringBuilder();
        if (!jobIdAndModelIdMap.isEmpty()) {
            input.append("(");

            List<Long> keys = new ArrayList<>(jobIdAndModelIdMap.keySet());
            for (int i = 0; i < keys.size(); i++) {
                Long jobIdKey = keys.get(i);
                List<Long> modelIdValues = jobIdAndModelIdMap.get(jobIdKey);
                if (i > 0) {
                    input.append(" or ");
                }
                input.append(" (jc.job_id = ")
                     .append(jobIdKey)
                     .append(" and jc.model_id in (")
                     .append(modelIdValues.stream().map(Object::toString).collect(Collectors.joining(", ")))
                     .append(")) ");
            }

            input.append(")");
        } else {
            input.append(false);
        }
        String sql = GET_CAST_MESSAGE_CANCEL_BY_MAP_SQL.replace(":jobIdAndModelId", input);
        Query query = entityManager.createNativeQuery(sql, Tuple.class);
        List<Tuple> tuples = query.getResultList();
        List<CastMessageCancelDto> list = tuples.stream()
                .map(this::toCastMessageCancelDto)
                .collect(Collectors.toList());
        return list;
    }

    @Override
    public String handleUpdatedAtCancel(Integer status, Byte type, LocalDateTime updatedAt, Byte ignoreType, Byte acceptType) {
        if (Objects.isNull(type)) {
            return null;
        } else {
            if (status != CancelStatus.APPROVE.getValue() || type.equals(ignoreType)) {
                return null;
            } else {
                return type.equals(acceptType)
                        ? updatedAt.getYear() + "/" + updatedAt.getMonthValue() + "/" + updatedAt.getDayOfMonth()
                        : null;
            }
        }
    }

    @Override
    public List<JobCancelEntity> getByOrderIdAndApproved(Long orderId) {
        if (orderId == null) {
            return Collections.emptyList();
        }

        return jobCancelRepository.getByOrderIdAndApproved(orderId);
    }

    @Override
    public int countCancelAllByCast(Long modelId, Long jobId) {
        return jobCancelRepository.countCancelAllByCast(modelId, jobId);
    }
}
