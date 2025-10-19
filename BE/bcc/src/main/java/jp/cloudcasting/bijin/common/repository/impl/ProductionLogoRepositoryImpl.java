package jp.cloudcasting.bijin.common.repository.impl;

import jp.cloudcasting.bijin.common.repository.ProductionLogoRepository;
import jp.cloudcasting.bijin.portal.dto.ProductionLogoDto;

import com.google.common.collect.ImmutableMap;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.dao.EmptyResultDataAccessException;

@Repository
public class ProductionLogoRepositoryImpl implements ProductionLogoRepository {
    @Autowired
    NamedParameterJdbcTemplate jdbcTemplate;

    public static final String QUERY = "SELECT tc.id, tc.url_code, tc.castgenre_image FROM user u "
    + "LEFT OUTER JOIN genre_tag gt "
    + "ON gt.user_id = u.id "
    + "LEFT OUTER JOIN tag_castlist tc "
    + "ON tc.tag_id = gt.id "
    + "AND tc.delete_flag = 0 "
    + "AND tc.available = 1 "
    + "AND (tc.posting_start_date IS NULL OR tc.posting_start_date <= now()) "
    + "AND (tc.posting_end_date IS NULL OR tc.posting_end_date >= now()) "
    + "WHERE u.id = :organizerId "
    + "AND u.type_id = 3";

    @Override
    public ProductionLogoDto findProductionLogoByOrganizerId(long organizerId) {
        ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();
        builder.put("organizerId", organizerId);

        try {
            ProductionLogoDto dto = jdbcTemplate.queryForObject(QUERY, builder.build(), (r, n) -> {
                return new ProductionLogoDto(
                    r.getLong("id"),
                    r.getString("url_code"),
                    r.getString("castgenre_image")
                );
            });

            return dto;
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }
}
