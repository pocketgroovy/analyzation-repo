package jp.cloudcasting.bijin.common.repository.enterprise.impl;

import com.google.common.collect.ImmutableMap;
import jp.cloudcasting.bijin.common.repository.enterprise.EnterpriseSuggestionOfferPagingRepository;
import jp.cloudcasting.bijin.portal.dto.enterprise.EnterprisePossibleOfferDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class EnterpriseSuggestionOfferPagingRepositoryImp implements EnterpriseSuggestionOfferPagingRepository {

    // SELECT
    private static final String SQL_SELECT_BASE =
            "SELECT " +
                    "DISTINCT " +
                    "j.id, " +
                    "j.job_name, " +
                    "j.job_type, " +
                    "j.offer_type, " +
                    "j.client_name, " +
                    "j.main_img, " +
                    "j.work_prefecture_id, " +
                    "j.work_start_datetime, " +
                    "j.recruitment_end_datetime, " +
                    "ec.entry_count, " +
                    "j.open_for_recommend "
            ;

    // SELECT（COUNT）
    private static final String SQL_SELECT_COUNT_BASE_START = "SELECT COUNT(DISTINCT j.id) ";

    // FROM
    private static final String SQL_FROM_BASE =
            "FROM " +
                    "job j " +
                    "INNER JOIN user u ON j.client_id = u.id " +
                    "INNER JOIN client c ON u.id = c.user_id " +
                    "LEFT JOIN " +
                    "( " +
                    "SELECT " +
                    "j2.id AS id, " +
                    "COUNT(*) AS entry_count " +
                    "FROM job j2 " +
                    "INNER JOIN cast_recommend cr2 ON cr2.job_id = j2.id " +
                    "INNER JOIN model m ON cr2.model_id = m.user_id " +
                    "WHERE m.agency_code = :agencyCode " +
                    "GROUP BY j2.id " +
                    ") " +
                    "AS ec ON j.id = ec.id " +
                    "INNER JOIN cast_recommend cr ON cr.job_id = j.id "
            ;
    private static final String SQL_WHERE_BASE =
            "WHERE " +
                    "j.job_type = 0 " +
                    "AND j.approval_status = 2 " +
                    "AND j.selection_announcement >= DATE_SUB(NOW(), INTERVAL 8 DAY) " +
                    "AND ec.entry_count IS NOT NULL "
            ;


    @Autowired
    NamedParameterJdbcTemplate jdbcTemplate;

    @Override
    public Page<EnterprisePossibleOfferDto> getEntrySuggestionOfferListPage(String agencyCode, Pageable pageable, String sortColumn, List<Integer> offerTypeList, String filter) {

        Integer count = jdbcTemplate.queryForObject(
                createSearchSql(-1, -1, sortColumn, true, offerTypeList, filter),
                getSearchParameter(agencyCode, -1, -1),
                Integer.class);

        List<EnterprisePossibleOfferDto> list = jdbcTemplate.query(
                createSearchSql((int) pageable.getOffset(), pageable.getPageSize(), sortColumn, false, offerTypeList, filter),
                getSearchParameter(agencyCode, (int) pageable.getOffset(), pageable.getPageSize()),
                (rs, rowNum) -> {
                    return new EnterprisePossibleOfferDto(
                            rs.getLong("j.id"),
                            rs.getString("j.job_name"),
                            rs.getByte("j.job_type"),
                            rs.getInt("j.offer_type"),
                            rs.getString("j.client_name"),
                            rs.getString("j.main_img"),
                            rs.getString("j.work_prefecture_id"),
                            rs.getTimestamp("j.work_start_datetime"),
                            rs.getTimestamp("j.recruitment_end_datetime"),
                            rs.getInt("ec.entry_count"),
                            rs.getBoolean("j.open_for_recommend")
                    );
                });

        return new PageImpl<>(list, pageable, count);
    }


    /**
     * 条件検索SQL作成
     *
     * @return SQL
     */
    private String createSearchSql(
            int startLimit,
            int endLimit,
            String sortColumn,
            boolean isCount,
            List<Integer> offerTypeList,
            String filter
    ) {
        String sql = SQL_SELECT_BASE;

        if (isCount){
            sql = SQL_SELECT_COUNT_BASE_START;
        }

        sql += SQL_FROM_BASE;

        sql += SQL_WHERE_BASE;

        if (filter != null && filter.equals("openForRecommend")) {
            sql += "AND j.open_for_recommend = 1 ";
        }

        if (offerTypeList != null && offerTypeList.size() > 0) {
            sql += "AND (";
            for (int i = 0; i < offerTypeList.size(); i++) {
                if (i == (offerTypeList.size() - 1)) {
                    sql += "j.offer_type = " + offerTypeList.get(i) + " ";
                } else {
                    sql += "j.offer_type = " + offerTypeList.get(i) + " OR ";
                }
            }
            sql += ") ";
        }

        if (!isCount) {

            if (sortColumn == null || sortColumn == "") {
                sortColumn = "registerDatetime";
            }
            switch (sortColumn) {
                case "registerDatetime": // 新着
                    sql += "ORDER BY j.id DESC ";
                    break;
                case "entryCount": // 応募人数が多い
                    sql += "ORDER BY ec.entry_count DESC ";
                    break;
                case "recruitmentEndDatetime": // 締切
                    sql += "ORDER BY j.recruitment_end_datetime ASC ";
                    break;
                case "appearanceFee": // 報酬が高い
                    sql += "ORDER BY j.appearance_fee DESC ";
                    break;
                case "openForRecommend": // 提案可能のみ
                    sql += "ORDER BY j.open_for_recommend DESC ";
                    break;
                default: // 新着
                    sql += "ORDER BY j.id DESC ";
                    break;
            }

        }

        if (startLimit > -1 && endLimit > -1) {
            sql += "LIMIT :startLimit, :endLimit ";
        }

        return sql;
    }

    /**
     * 条件検索パラメータ取得
     *
     * @return
     */
    private ImmutableMap<String, Object> getSearchParameter(String agencyCode, int startLimit, int endLimit) {
        ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();
        if (agencyCode != null) {
            builder.put("agencyCode", agencyCode);
        }

        if (startLimit > -1 && endLimit > -1) {
            builder.put("startLimit", startLimit);
            builder.put("endLimit", endLimit);
        }
        return builder.build();
    }
}
