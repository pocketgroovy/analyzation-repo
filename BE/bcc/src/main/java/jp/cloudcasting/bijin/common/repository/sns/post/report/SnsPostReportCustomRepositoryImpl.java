package jp.cloudcasting.bijin.common.repository.sns.post.report;

import java.util.List;
import java.util.Objects;

import jp.cloudcasting.bijin.common.service.sns.post.SnsPostService;
import jp.cloudcasting.bijin.portal.model.sns.post.insight.request.SnsPostSearchRequest;
import jp.cloudcasting.bijin.portal.model.sns.post.report.response.SnsPostReportSearchResponse;
import com.google.common.collect.ImmutableMap;
import jp.cloudcasting.bijin.portal.model.sns.post.report.response.SnsPostReportCsv;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Repository
public class SnsPostReportCustomRepositoryImpl implements SnsPostReportCustomRepository{

    @Autowired
    NamedParameterJdbcTemplate jdbcTemplate;

    @PersistenceContext
    private EntityManager entityManager;

    @Autowired
    SnsPostService snsPostService;

    private final String BASE_IMAGE_URL = "https://%s/uploaded/postreport/%s/%s";

    @Value("${server.name}")
    private String serverName;

    private String SQL_GET_SNS_POST_REPORT_FOR_SEARCH = "SELECT\n " +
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
            "r.id\n, " +
            "r.submitted_at,\n " +
            "r.post_url as postUrl,\n " +
            "r.img as image,\n" +
            "u2.type_id, \n" +
            "c.corporate_abbreviation \n" +
            "From sns_post_report r\n " +
            "Join user u on r.model_id = u.id\n " +
            "join model m on r.model_id = m.user_id\n " +
            "join job j on j.id = r.job_id\n " +
            "join client c on j.client_id = c.user_id\n " +
            "join user u2 on u2.id = c.user_id\n ";

    private final static String SQL_GET_SNS_POST_REPORT_FOR_DOWNLOAD_CSV = "select\n" +
            "spr.job_id as offerId,\n" +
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
            "j.job_type, \n" +
            "u2.type_id, \n" +
            "c.corporate_abbreviation, \n" +
            "spr.id \n" +
            "from sns_post_report spr \n" +
            "join user u on spr.model_id = u.id \n" +
            "join model m on spr.model_id = m.user_id \n" +
            "join job j on spr.job_id = j.id \n" +
            "join client c on j.client_id = c.user_id\n " +
            "join user u2 on u2.id = c.user_id\n " +
            "where spr.status != 0 ";

    @Override
    public Page<SnsPostReportSearchResponse> searchSnsPostReport(SnsPostSearchRequest request) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.S");
        List<String> whereCause = !com.mysql.jdbc.StringUtils.isEmptyOrWhitespaceOnly(request.getSearchValue()) ?
                snsPostService.getWhereCause(request) : new ArrayList<>();
        Map<String, Object> parameterMap = !com.mysql.jdbc.StringUtils.isEmptyOrWhitespaceOnly(request.getSearchValue()) ?
                snsPostService.getParameterMap(request) : new HashMap<>();

        String where = whereCause.isEmpty() ? "" : " WHERE " + "(" + String.join(" OR ", whereCause) + ")";
        String queryString = "";
        queryString += SQL_GET_SNS_POST_REPORT_FOR_SEARCH + where + " AND r.status != 0";
        queryString += " ORDER BY r.id DESC\n";


        final int PAGE_SIZE = 20;
        Query query = entityManager.createNativeQuery(queryString);
        parameterMap.forEach(query::setParameter);

        List<SnsPostReportSearchResponse> responses = new ArrayList<>();
        List<Object[]> results = query.getResultList();
        for (Object[] record: results) {
            SnsPostReportSearchResponse entity = new SnsPostReportSearchResponse();
            entity.setOfferId(Long.valueOf(Objects.isNull(record[0]) ? "0" : record[0].toString()));
            entity.setOfferName(Objects.isNull(record[1]) ? "" : record[1].toString());
            entity.setCastName(Objects.isNull(record[2]) ? "" : record[2].toString());
            entity.setClientName(Objects.isNull(record[3]) ? "" : record[3].toString());
            entity.setJobType((byte) ((Boolean) record[4] ? 1 : 0));
            entity.setClientId(Objects.isNull(record[5]) ? "" : record[5].toString());
            entity.setProfileCode(Objects.isNull(record[6]) ? "" : record[6].toString());
            entity.setId(Long.valueOf(Objects.isNull(record[7]) ? "0" : record[7].toString()));
            if (Objects.isNull(record[8])) {
                entity.setSubmittedAt(null);
            } else{
                String submittAtString = record[8].toString();
                LocalDateTime subAt = LocalDateTime.parse(submittAtString, formatter);
                String sub = subAt.format(DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm"));
                entity.setSubmittedAt(sub);
            }
            entity.setPostUrl(Objects.isNull(record[9]) ? "" : record[9].toString());
            entity.setImage(Objects.isNull(record[10]) ? "" : record[10].toString());
            entity.setUserType((byte) record[11]);
            responses.add(entity);
        }
        int startIndex = request.getPageNo() * PAGE_SIZE;
        int endIndex = Math.min(startIndex + PAGE_SIZE, responses.size());
        List<SnsPostReportSearchResponse> reportList = responses.subList(startIndex, endIndex);
        return new PageImpl<>(reportList, PageRequest.of(request.getPageNo(), PAGE_SIZE), responses.size());
    }

    @Override
    public List<SnsPostReportCsv> downloadSnsPostReportCsvByJobId(String jobId) {
        ImmutableMap.Builder<String, Object> BUILDER = new ImmutableMap.Builder<>();
        String query = SQL_GET_SNS_POST_REPORT_FOR_DOWNLOAD_CSV;
        if(StringUtils.isNoneBlank(jobId)){
            query += "and j.id = :jobId  ";
            BUILDER.put("jobId", snsPostService.getJobId(jobId));
        }

        try {
            List<SnsPostReportCsv> dto = jdbcTemplate.query(query,
                    BUILDER.build(),
                    (r, n) -> {
                        byte jobType = r.getBoolean("job_type") ? (byte) 1 : (byte) 0;
                        byte userType = r.getByte("type_id");
                        String postUrl = "";
                        if(Objects.nonNull(r.getString("postUrl"))) {
                            postUrl = startsWithHttpOrHttps(r.getString("postUrl")) ?
                                    r.getString("postUrl")
                                    : String.format(BASE_IMAGE_URL, serverName, r.getString("id"), r.getString("postUrl"));
                        }
                        return new SnsPostReportCsv(
                                snsPostService.getCode(jobType, userType) + StringUtils.leftPad(String.valueOf(r.getLong("offerId")),13, '0'),
                                r.getString("offerName"),
                                r.getString("clientName"),
                                r.getString("castName"),
                                r.getString("profileCode"),
                                postUrl,
                                Objects.isNull(r.getTimestamp("submittedAt"))
                                        ? null
                                        : r.getTimestamp("submittedAt").toLocalDateTime()
                        );
                    });

            return dto;
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    private  boolean startsWithHttpOrHttps(String input) {
        if (input == null) {
            return false;
        }
        return input.trim().startsWith("http") || input.trim().startsWith("https");
    }
}
