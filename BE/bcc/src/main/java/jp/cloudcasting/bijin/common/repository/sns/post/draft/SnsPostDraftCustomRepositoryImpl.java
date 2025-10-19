package jp.cloudcasting.bijin.common.repository.sns.post.draft;

import com.google.common.collect.ImmutableMap;
import com.mysql.jdbc.StringUtils;
import jp.cloudcasting.bijin.common.service.sns.post.SnsPostService;
import jp.cloudcasting.bijin.portal.dto.sns.post.draft.DraftResponseDetailDto;
import jp.cloudcasting.bijin.portal.model.sns.post.draft.request.SnsPostDraftSearchRequest;
import jp.cloudcasting.bijin.portal.model.sns.post.draft.response.SnsPostDraftCsv;
import jp.cloudcasting.bijin.portal.model.sns.post.draft.response.SnsPostDraftSearchResponse;
import jp.cloudcasting.bijin.portal.model.sns.post.insight.request.SnsPostSearchRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Repository
public class SnsPostDraftCustomRepositoryImpl implements SnsPostDraftCustomRepository {

    @Autowired
    NamedParameterJdbcTemplate jdbcTemplate;

    @PersistenceContext
    private EntityManager entityManager;

    @Autowired
    SnsPostService snsPostService;

    @Value("${server.name}")
    private String serverName;

    private DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.S");

    private String SQL_GET_SNS_POST_DRAFT_FOR_SEARCH = "SELECT\n " +
            "d.id,\n " +
            "j.id as offerId,\n " +
            "j.job_name as offerName,\n " +
            "u.name as userName,\n " +
            " CASE \n" +
            "        WHEN c.corporate_abbreviation IS NULL \n" +
            "            THEN client_name \n" +
            "        WHEN c.usage_corporate_abbreviation = 1 \n" +
            "            THEN CONCAT(c.corporate_abbreviation, '', j.client_name) \n" +
            "        WHEN c.usage_corporate_abbreviation = 2 \n" +
            "            THEN CONCAT(j.client_name, '', c.corporate_abbreviation) \n" +
            "        ELSE j.client_name \n" +
            "        END AS client_name, \n" +
            "j.job_type, \n" +
            "d.submitted_at,\n " +
            "d.replied_at,\n " +
            "d.status,\n " +
            "c.user_id\n as clientId, " +
            "m.profile_code\n as profileCode ," +
            "u2.type_id,\n " +
            "d.request_start_time,\n " +
            "d.request_end_time\n " +
            "From sns_post_draft d\n " +
            "Join user u on d.model_id = u.id\n " +
            "join model m on d.model_id = m.user_id\n " +
            "join job j on j.id = d.job_id\n " +
            "join client c on j.client_id = c.user_id\n "+
            "join user u2 on u2.id = c.user_id\n ";

    private final static String SQL_GET_SNS_POST_DRAFT_FOR_DOWNLOAD_CSV = "select\n" +
            "spd.job_id as offerId ,\n" +
            "j.job_name as offerName,\n" +
            " CASE \n" +
            "        WHEN c.corporate_abbreviation IS NULL \n" +
            "            THEN client_name \n" +
            "        WHEN c.usage_corporate_abbreviation = 1 \n" +
            "            THEN CONCAT(c.corporate_abbreviation, '', j.client_name) \n" +
            "        WHEN c.usage_corporate_abbreviation = 2 \n" +
            "            THEN CONCAT(j.client_name, '', c.corporate_abbreviation) \n" +
            "        ELSE j.client_name \n" +
            "        END AS client_name, \n" +
            "u.name as castName ,\n" +
            "m.profile_code as profileCode ,\n" +
            "spd.submitted_at as submittedAt,\n" +
            "spd.replied_at as repliedAt,\n" +
            "spd.status ,\n" +
            "spd.img1 ,\n" +
            "spd.img2 ,\n" +
            "spd.img3 ,\n" +
            "spd.img4 ,\n" +
            "spd.img5 ,\n" +
            "spd.img6 ,\n" +
            "spd.img7 ,\n" +
            "spd.img8 ,\n" +
            "spd.img9 ,\n" +
            "spd.img10 ,\n" +
            "spd.video_url as video ,\n" +
            "spd.caption ,\n" +
            "spd.note ,\n" +
            "j.job_type ,\n" +
            "spd.edit_request as editRequest, \n" +
            "u2.type_id, \n" +
            "spd.id ,\n" +
            "spd.video_type \n" +
            "from sns_post_draft spd\n" +
            "join user u on spd.model_id = u.id\n" +
            "join model m on spd.model_id = m.user_id\n" +
            "join job j on spd.job_id = j.id\n" +
            "join client c on j.client_id = c.user_id\n " +
            "Join user u2 on c.user_id = u2.id\n " +
            "where spd.status != 0 ";

    private final static String SQL_GET_DRAFT_RESPONSE_DETAIL =
            "select spd.*, u.type_id \n" +
                    "from sns_post_draft spd\n" +
                    "join job j on j.id = spd.job_id\n" +
                    "join client c on j.client_id = c.user_id\n " +
                    "Join user u on c.user_id = u.id\n " +
                    "where spd.job_id = :jobId\n" +
                    "  and spd.model_id = :modelId\n" +
                    "  and spd.status <> 0\n" +
                    "order by case spd.status\n" +
                    "             when 1 then 0\n" +
                    "             else 1\n" +
                    "             end;";

    private final static String BASE_IMAGE_URL = "https://%s/uploaded/snsdraft/%s/images/%s";
    private final static String BASE_VIDEO_URL = "https://%s%s";

    @Override
    public List<SnsPostDraftCsv> downloadSnsPostDraftCsv(String jobId) {

        Map<String, Object> parameterMap = new HashMap<>();

        String queryString = SQL_GET_SNS_POST_DRAFT_FOR_DOWNLOAD_CSV;

        if(!StringUtils.isEmptyOrWhitespaceOnly(jobId)){
            queryString += "and j.id = :jobId ";
            parameterMap.put("jobId", snsPostService.getJobId(jobId));
        }

        Query query = entityManager.createNativeQuery(queryString + " ORDER BY spd.id DESC \n");
        parameterMap.forEach(query::setParameter);
        List<Object[]> results = query.getResultList();
        List<SnsPostDraftCsv> dto = new ArrayList<>();
        for (Object[] record : results) {
            SnsPostDraftCsv entity = new SnsPostDraftCsv();
            byte jobType = (boolean) record[21] ? (byte) 1 : (byte) 0;
            Byte videoType = Objects.isNull(record[25]) ? (byte) 0 : (Byte) record[25];
            entity.setOfferId(snsPostService.getCode(jobType, (Byte) record[23]) + org.apache.commons.lang3.StringUtils.leftPad(record[0].toString(), 13, '0'));
            entity.setOfferName(Objects.isNull(record[1]) ? "" : record[1].toString());
            entity.setClientName(Objects.isNull(record[2]) ? "" : record[2].toString());
            entity.setCastName(Objects.isNull(record[3]) ? "" : record[3].toString());
            entity.setProfileCode(Objects.isNull(record[4]) ? "" : record[4].toString());
            if (Objects.isNull(record[5])) {
                entity.setSubmittedAt(null);
            } else {
                String submittAtString = record[5].toString();
                LocalDateTime subAt = LocalDateTime.parse(submittAtString, formatter);
                entity.setSubmittedAt(subAt);
            }
            if (Objects.isNull(record[6])) {
                entity.setRepliedAt(null);
            } else {
                String repliedAtString = record[6].toString();
                LocalDateTime endAt = LocalDateTime.parse(repliedAtString, formatter);
                entity.setRepliedAt(endAt);
            }

            entity.setStatus(Objects.isNull(record[7]) ? null : Integer.parseInt(record[7].toString()));
            entity.setImg1(Objects.isNull(record[8]) ? "" : String.format(BASE_IMAGE_URL, serverName, record[24].toString(), record[8].toString()));
            entity.setImg2(Objects.isNull(record[9]) ? "" : String.format(BASE_IMAGE_URL, serverName, record[24].toString(), record[9].toString()));
            entity.setImg3(Objects.isNull(record[10]) ? "" : String.format(BASE_IMAGE_URL, serverName, record[24].toString(), record[10].toString()));
            entity.setImg4(Objects.isNull(record[11]) ? "" : String.format(BASE_IMAGE_URL, serverName, record[24].toString(), record[11].toString()));
            entity.setImg5(Objects.isNull(record[12]) ? "" : String.format(BASE_IMAGE_URL, serverName, record[24].toString(), record[12].toString()));
            entity.setImg6(Objects.isNull(record[13]) ? "" : String.format(BASE_IMAGE_URL, serverName, record[24].toString(), record[13].toString()));
            entity.setImg7(Objects.isNull(record[14]) ? "" : String.format(BASE_IMAGE_URL, serverName, record[24].toString(), record[14].toString()));
            entity.setImg8(Objects.isNull(record[15]) ? "" : String.format(BASE_IMAGE_URL, serverName, record[24].toString(), record[15].toString()));
            entity.setImg9(Objects.isNull(record[16]) ? "" : String.format(BASE_IMAGE_URL, serverName, record[24].toString(), record[16].toString()));
            entity.setImg10(Objects.isNull(record[17]) ? "" : String.format(BASE_IMAGE_URL, serverName, record[24].toString(), record[17].toString()));
            entity.setVideo(Objects.isNull(record[18]) ? "" : videoType == (byte) 1 ? String.format(BASE_VIDEO_URL, serverName, record[18]) : record[18].toString());
            entity.setCaption(Objects.isNull(record[19]) ? "" : record[19].toString());
            entity.setNote(Objects.isNull(record[20]) ? "" : record[20].toString());
            entity.setEditRequest(Objects.isNull(record[22]) ? "" : record[22].toString());
            dto.add(entity);
        }
        return dto;
    }

    @Override
    public List<DraftResponseDetailDto> getDraftResponseDetailList(Long jobId, Long modelId) {

        ImmutableMap.Builder<String, Object> BUILDER = new ImmutableMap.Builder<>();
        BUILDER.put("jobId", jobId);
        BUILDER.put("modelId", modelId);

        try {
            List<DraftResponseDetailDto> dto = jdbcTemplate.query(SQL_GET_DRAFT_RESPONSE_DETAIL,
                    BUILDER.build(),
                    (r, n) -> {
                        return new DraftResponseDetailDto(
                                r.getLong("id"),
                                r.getLong("job_id"),
                                r.getLong("model_id"),
                                r.getString("caption"),
                                r.getString("note"),
                                r.getInt("status"),
                                Objects.isNull(r.getTimestamp("created_at"))
                                        ? null
                                        : r.getTimestamp("created_at").toLocalDateTime(),
                                Objects.isNull(r.getTimestamp("submitted_at"))
                                        ? null
                                        : r.getTimestamp("submitted_at").toLocalDateTime(),
                                r.getString("edit_request"),
                                Objects.isNull(r.getTimestamp("request_start_time"))
                                        ? null
                                        : r.getTimestamp("request_start_time").toLocalDateTime(),
                                Objects.isNull(r.getTimestamp("request_end_time"))
                                        ? null
                                        : r.getTimestamp("request_end_time").toLocalDateTime(),
                                Objects.isNull(r.getTimestamp("replied_at"))
                                        ? null
                                        : r.getTimestamp("replied_at").toLocalDateTime(),
                                r.getString("video_url"),
                                r.getBoolean("video_type"),
                                r.getString("img1"),
                                r.getString("img2"),
                                r.getString("img3"),
                                r.getString("img4"),
                                r.getString("img5"),
                                r.getString("img6"),
                                r.getString("img7"),
                                r.getString("img8"),
                                r.getString("img9"),
                                r.getString("img10"),
                                r.getByte("type_id"),
                                r.getBoolean("is_view")
                        );
                    });

            return dto;
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    @Override
    public Page<SnsPostDraftSearchResponse> searchSnsPostDraft(SnsPostDraftSearchRequest request) {
        final int PAGE_SIZE = 20;

        SnsPostSearchRequest snsPostSearchRequest =  new SnsPostSearchRequest(request);

        List<String> whereCause = !StringUtils.isEmptyOrWhitespaceOnly(request.getSearchValue()) ?
                snsPostService.getWhereCause(snsPostSearchRequest) : new ArrayList<>();
        Map<String, Object> parameterMap = !StringUtils.isEmptyOrWhitespaceOnly(request.getSearchValue()) ?
                snsPostService.getParameterMap(snsPostSearchRequest) : new HashMap<>();


        String where = whereCause.isEmpty() ? "" : " WHERE " + "(" + String.join(" OR ", whereCause) + ")";
        String queryString = SQL_GET_SNS_POST_DRAFT_FOR_SEARCH;

        if (StringUtils.isEmptyOrWhitespaceOnly(request.getStatus())) {
            queryString += where + " AND d.status != 0";

        } else {
            queryString += where + " AND d.status = :status";
            parameterMap.put("status", request.getStatus());
        }

        Query query = entityManager.createNativeQuery(queryString + " ORDER BY d.id DESC \n");
        parameterMap.forEach(query::setParameter);

        List<SnsPostDraftSearchResponse> responses = new ArrayList<>();
        List<Object[]> results = query.getResultList();
        for (Object[] record : results) {
            SnsPostDraftSearchResponse entity = new SnsPostDraftSearchResponse();
            entity.setId(Long.valueOf(record[0].toString()));
            entity.setOfferId(Long.valueOf(record[1].toString()));
            entity.setOfferName(record[2].toString());
            entity.setCastName(record[3].toString());
            if (Objects.isNull(record[4])) {
                entity.setClientName(null);
            }
            entity.setClientName(record[4].toString());
            entity.setJobType((byte) ((Boolean) record[5] ? 1 : 0));
            if (Objects.isNull(record[6])) {
                entity.setSubmittedAt(null);
            } else {
                String submittAtString = record[6].toString();
                LocalDateTime subAt = LocalDateTime.parse(submittAtString, formatter);
                String sub = subAt.format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
                entity.setSubmittedAt(sub);
            }
            if (Objects.isNull(record[7])) {
                entity.setRepliedAt(null);
            } else {
                String repliedAtString = record[7].toString();
                LocalDateTime endAt = LocalDateTime.parse(repliedAtString, formatter);
                String end = endAt.format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
                entity.setRepliedAt(end);
            }
            entity.setStatus(record[8].toString());
            entity.setClientId(record[9].toString());
            entity.setProfileCode(record[10].toString());
            entity.setUserType((Byte) record[11]);
            entity.setRequestStartTime((Timestamp) record[12]);
            entity.setRequestEndTime((Timestamp) record[13]);
            responses.add(entity);
        }

        int startIndex = request.getPageNo() * PAGE_SIZE;
        int endIndex = Math.min(startIndex + PAGE_SIZE, responses.size());
        List<SnsPostDraftSearchResponse> draftList = responses.subList(startIndex, endIndex);
        return new PageImpl<>(draftList, PageRequest.of(request.getPageNo(), PAGE_SIZE), responses.size());
    }

}
