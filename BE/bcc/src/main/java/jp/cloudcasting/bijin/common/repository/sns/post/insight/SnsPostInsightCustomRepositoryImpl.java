package jp.cloudcasting.bijin.common.repository.sns.post.insight;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;

import jp.cloudcasting.bijin.common.service.sns.post.SnsPostService;
import jp.cloudcasting.bijin.portal.model.sns.post.insight.request.SnsPostSearchRequest;
import jp.cloudcasting.bijin.portal.model.sns.post.insight.response.SnsPostInsightCsv;
import jp.cloudcasting.bijin.portal.model.sns.post.insight.response.SnsPostInsightSearchResponse;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

public class SnsPostInsightCustomRepositoryImpl implements SnsPostInsightCustomRepository {
    @Autowired
    NamedParameterJdbcTemplate jdbcTemplate;

    @Autowired
    SnsPostService snsPostService;

    @PersistenceContext
    private EntityManager entityManager;

    @Value("${server.name}")
    private String serverName;

    private DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.S");

    private final static String BASE_IMAGE_URL = "https://%s/uploaded/postinsignt/%s/%s";

    private final static String SQL_GET_SNS_POST_INSIGHT_FOR_DOWNLOAD_CSV = "select\n" +
            "spi.job_id as offerId,\n" +
            "j.job_name as offerName,\n" +
            " CASE \n" +
            "        WHEN c.corporate_abbreviation IS NULL \n" +
            "            THEN client_name \n" +
            "        WHEN c.usage_corporate_abbreviation = 1 \n" +
            "            THEN CONCAT(c.corporate_abbreviation, '', j.client_name) \n" +
            "        WHEN c.usage_corporate_abbreviation = 2 \n" +
            "            THEN CONCAT(j.client_name, '', c.corporate_abbreviation) \n" +
            "        ELSE j.client_name \n" +
            "        END AS clientName, \n" +
            "u.name as castName,\n" +
            "m.profile_code as profileCode,\n" +
            "IF(spr.post_url IS NULL or spr.post_url = '', spr.img, spr.post_url) as postUrl,\n" +
            "spr.submitted_at as submittedAt,\n" +
            "spi.img1 as image1,\n" +
            "spi.img2 as image2,\n" +
            "spi.img3 as image3,\n" +
            "spi.img4 as image4,\n" +
            "spi.img5 as image5,\n" +
            "j.job_type, \n" +
            "u2.type_id, \n" +
            "spi.id \n" +
            "from sns_post_insight spi \n" +
            "join user u on spi.model_id = u.id \n" +
            "join model m on spi.model_id = m.user_id \n" +
            "join job j on spi.job_id = j.id \n" +
            "join sns_post_report spr on spi.report_id = spr.id  \n" +
            "join client c on j.client_id = c.user_id\n " +
            "Join user u2 on c.user_id = u2.id\n ";
    ;

    private final static String SQL_GET_SNS_POST_INSIGHT_FOR_SEARCH = "SELECT\n " +
            "j.id as offerId,\n " +
            "j.job_name as offerName,\n " +
            "u.name as castName,\n " +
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
            "c.user_id as clientId\n, " +
            "m.profile_code as profileCode\n, " +
            "r.id as reportId,\n " +
            "r.submitted_at,\n " +
            "r.img as image,\n " +
            "i.img1,\n" +
            "i.img2,\n" +
            "i.img3,\n" +
            "i.img4,\n" +
            "i.img5,\n" +
            "i.id as insightId,\n" +
            "r.post_url as postUrl, \n " +
            "u2.type_id \n " +
            "From sns_post_insight i\n " +
            "Join sns_post_report r on i.report_id = r.id\n " +
            "Join user u on i.model_id = u.id\n " +
            "join model m on i.model_id = m.user_id\n " +
            "join job j on j.id = i.job_id\n " +
            "join client c on j.client_id = c.user_id\n " +
            "Join user u2 on c.user_id = u2.id\n ";


    @Override
    public Page<SnsPostInsightSearchResponse> searchSnsPostInsight(SnsPostSearchRequest request) {
        final int PAGE_SIZE = 20;

        List<String> whereCause = !com.mysql.jdbc.StringUtils.isEmptyOrWhitespaceOnly(request.getSearchValue()) ?
                snsPostService.getWhereCause(request) : new ArrayList<>();
        Map<String, Object> parameterMap = !com.mysql.jdbc.StringUtils.isEmptyOrWhitespaceOnly(request.getSearchValue()) ?
                snsPostService.getParameterMap(request) : new HashMap<>();

        String where = whereCause.isEmpty() ? "" : " WHERE " + "(" + String.join(" OR ", whereCause) + ")";
        String queryString = SQL_GET_SNS_POST_INSIGHT_FOR_SEARCH + where + " ORDER BY i.id DESC\n";
        ;

        Query query = entityManager.createNativeQuery(queryString);
        parameterMap.forEach(query::setParameter);

        List<SnsPostInsightSearchResponse> responses = new ArrayList<>();
        List<Object[]> results = query.getResultList();
        for (Object[] record : results) {
            SnsPostInsightSearchResponse entity = new SnsPostInsightSearchResponse();
            entity.setOfferId(Long.valueOf(Objects.isNull(record[0]) ? "0" : record[0].toString()));
            entity.setOfferName(Objects.isNull(record[1]) ? "" : record[1].toString());
            entity.setCastName(Objects.isNull(record[2]) ? "" : record[2].toString());
            entity.setClientName(Objects.isNull(record[3]) ? "" : record[3].toString());
            entity.setJobType((byte) ((Boolean) record[4] ? 1 : 0));
            entity.setClientId(Objects.isNull(record[5]) ? "" : record[5].toString());
            entity.setProfileCode(Objects.isNull(record[6]) ? "" : record[6].toString());
            entity.setReportId(Long.valueOf(Objects.isNull(record[7]) ? "0" : record[7].toString()));
            if (Objects.isNull(record[8])) {
                entity.setSubmittedAt(null);
            } else {
                String submittAtString = record[8].toString();
                LocalDateTime subAt = LocalDateTime.parse(submittAtString, formatter);
                String sub = subAt.format(DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm"));
                entity.setSubmittedAt(sub);
            }
            entity.setImage(Objects.isNull(record[9]) ? "" : record[9].toString());
            entity.setImg1(Objects.isNull(record[10]) ? "" : record[10].toString());
            entity.setImg2(Objects.isNull(record[11]) ? "" : record[11].toString());
            entity.setImg3(Objects.isNull(record[11]) ? "" : record[11].toString());
            entity.setImg4(Objects.isNull(record[13]) ? "" : record[13].toString());
            entity.setImg5(Objects.isNull(record[14]) ? "" : record[14].toString());
            entity.setInsightId(Long.valueOf(Objects.isNull(record[15]) ? "0" : record[15].toString()));
            entity.setPostUrl(Objects.isNull(record[16]) ? "" : record[16].toString());
            entity.setUserType(Objects.isNull(record[17]) ? 1 : (Byte) record[17]);
            responses.add(entity);
        }
        int startIndex = request.getPageNo() * PAGE_SIZE;
        int endIndex = Math.min(startIndex + PAGE_SIZE, responses.size());
        List<SnsPostInsightSearchResponse> insightList = responses.subList(startIndex, endIndex);

        return new PageImpl<>(insightList, PageRequest.of(request.getPageNo(), PAGE_SIZE), responses.size());
    }

    @Override
    public List<SnsPostInsightCsv> downloadSnsPostInsightByJobId(String jobId) {

        Map<String, Object> parameterMap = new HashMap<>();
        String queryString = SQL_GET_SNS_POST_INSIGHT_FOR_DOWNLOAD_CSV;
        if (StringUtils.isNoneBlank(jobId)) {
            parameterMap.put("jobId", snsPostService.getJobId(jobId));
            queryString += " WHERE j.id = :jobId";
        }
        Query query = entityManager.createNativeQuery(queryString);
        parameterMap.forEach(query::setParameter);

        List<Object[]> results = query.getResultList();
        List<SnsPostInsightCsv> dto = new ArrayList<>();
        for (Object[] record : results) {
            SnsPostInsightCsv entity = new SnsPostInsightCsv();
            byte jobType = (boolean) record[12] ? (byte) 1 : (byte) 0;
            entity.setOfferId(snsPostService.getCode(jobType, (Byte) record[13]) + StringUtils.leftPad(record[0].toString(), 13, '0'));
            entity.setOfferName(Objects.isNull(record[1]) ? "" : record[1].toString());
            entity.setClientName(Objects.isNull(record[2]) ? "" : record[2].toString());
            entity.setCastName(Objects.isNull(record[3]) ? "" : record[3].toString());
            entity.setProfileCode(Objects.isNull(record[4]) ? "" : record[4].toString());
            entity.setPostUrl(Objects.isNull(record[5]) ? "" : record[5].toString());
            if (Objects.isNull(record[6])) {
                entity.setSubmittedAt(null);
            } else {
                String submittAtString = record[6].toString();
                LocalDateTime subAt = LocalDateTime.parse(submittAtString, formatter);
                entity.setSubmittedAt(subAt);
            }
            entity.setImg1(Objects.isNull(record[7]) ? "" : String.format(BASE_IMAGE_URL, serverName, Long.valueOf(record[14].toString()), record[7].toString()));
            entity.setImg2(Objects.isNull(record[8]) ? "" : String.format(BASE_IMAGE_URL, serverName, Long.valueOf(record[14].toString()), record[8].toString()));
            entity.setImg3(Objects.isNull(record[9]) ? "" : String.format(BASE_IMAGE_URL, serverName, Long.valueOf(record[14].toString()), record[9].toString()));
            entity.setImg4(Objects.isNull(record[10]) ? "" : String.format(BASE_IMAGE_URL, serverName, Long.valueOf(record[14].toString()), record[10].toString()));
            entity.setImg5(Objects.isNull(record[11]) ? "" : String.format(BASE_IMAGE_URL, serverName, Long.valueOf(record[14].toString()), record[11].toString()));
            dto.add(entity);
        }

        return dto;
    }
}
