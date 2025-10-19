package jp.cloudcasting.bijin.common.repository.impl;

import com.google.common.collect.ImmutableMap;
import jp.cloudcasting.bijin.common.crypto.Crypto;
import jp.cloudcasting.bijin.common.repository.ModelSearchedSkillRepository;
import jp.cloudcasting.bijin.common.repository.ProductionLogoRepository;
import jp.cloudcasting.bijin.portal.dto.ProductionLogoDto;
import jp.cloudcasting.bijin.common.entity.ModelSearchedSkill;
import jp.cloudcasting.bijin.portal.dto.ModelSearchedSkillDto;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

@Repository
public class ModelSearchedSkillRepositoryImpl implements ModelSearchedSkillRepository {

	@Autowired
	NamedParameterJdbcTemplate jdbcTemplate;

	@Autowired
	ProductionLogoRepository productionLogoRepository;

	private static final String SELECT = "select m.user_id, u.name, m.profile_code, m.bms_image_hash1, sg.id as skill_genre_id, sg.name as skill_genre_name, s.title as skill_title, s.detail as skill_detail, s.reference_price, m.organizer_id ";
	private static final String COUNT = "select count(s.id) ";
	private static final String FROM = "from model m inner join user u on m.user_id = u.id inner join skill s on m.user_id = s.user_id inner join skill_genre sg on s.skill_genre_id = sg.id ";
	private static final String WHERE_WORD = "where u.user_status = 1 and m.is_open_profile = 1 and s.delete_flag = 0 and sg.status = 1 and (s.title like :word or s.detail like :word or s.caution like :word) ";
	private static final String WHERE_GENRE = "where u.user_status = 1 and m.is_open_profile = 1 and s.delete_flag = 0 and sg.status = 1 and sg.id = :genreId ";
	private static final String ORDER_BY = "order by ";
	private static final String LIMIT = "limit :start, :end ";

	/**
	 * ログイン後モデル条件検索ページャ取得
	 */
	@Override
	public Page<ModelSearchedSkillDto> findModelsBySkillWord(String word, Pageable pageable, String sort, String order) {

		Integer count = jdbcTemplate.queryForObject(
				makeSqlForWordCount(),
				new MapSqlParameterSource().addValue("word", "%" + word + "%"),
				Integer.class);

		List<ModelSearchedSkillDto> contents = jdbcTemplate.query(
				makeSqlByWord(sort, order),
				new MapSqlParameterSource()
						.addValue("word", "%" + word + "%")
						.addValue("start", (int) pageable.getOffset())
						.addValue("end", pageable.getPageSize()),
				(rs, rowNum) -> {
					Long organizerId = rs.getLong("organizer_id");
					ProductionLogoDto logo = null;
					if (organizerId != null) {
						logo = productionLogoRepository.findProductionLogoByOrganizerId(organizerId);
					}

					ModelSearchedSkill entity = new ModelSearchedSkill(
						rs.getLong("user_id"),
						rs.getString("name"),
						rs.getString("profile_code"),
						rs.getString("bms_image_hash1"),
						rs.getLong("skill_genre_id"),
						rs.getString("skill_genre_name"),
						rs.getString("skill_title"),
						rs.getString("skill_detail"),
						rs.getString("reference_price")
					);

					ModelSearchedSkillDto dto = new ModelSearchedSkillDto(entity);
					dto.setLogo(logo);

					return dto;
				});

		return new PageImpl<>(contents, pageable, count);
	}

	@Override
	public Page<ModelSearchedSkillDto> findModelsBySkillId(long genreId, Pageable pageable, String sort, String order) {

		Integer count = jdbcTemplate.queryForObject(
				makeSqlForGenreCount(),
				new MapSqlParameterSource().addValue("genreId", genreId),
				Integer.class);

		List<ModelSearchedSkillDto> contents = jdbcTemplate.query(
				makeSqlByGenreId(sort, order),
				new MapSqlParameterSource()
						.addValue("genreId", genreId)
						.addValue("start", (int) pageable.getOffset())
						.addValue("end", pageable.getPageSize()),
				(rs, rowNum) -> {
					Long organizerId = rs.getLong("organizer_id");
					ProductionLogoDto logo = null;
					if (organizerId != null) {
						logo = productionLogoRepository.findProductionLogoByOrganizerId(organizerId);
					}

					ModelSearchedSkill entity = new ModelSearchedSkill(
						rs.getLong("user_id"),
						rs.getString("name"),
						rs.getString("profile_code"),
						rs.getString("bms_image_hash1"),
						rs.getLong("skill_genre_id"),
						rs.getString("skill_genre_name"),
						rs.getString("skill_title"),
						rs.getString("skill_detail"),
						rs.getString("reference_price")
					);

					ModelSearchedSkillDto dto = new ModelSearchedSkillDto(entity);
					dto.setLogo(logo);

					return dto;
				});

		return new PageImpl<>(contents, pageable, count);
	}

	/**
	 * 指定ワードでの検索
	 *
	 * @return sql 実行sql
	 */
	private String makeSqlByWord(String sort, String order) {
		String sql = SELECT + FROM + WHERE_WORD + makeSqlForOrderBy(sort, order) + LIMIT;
		return sql;
	}

	/**
	 * 検索ワードでのカウント
	 *
	 * @return sql 実行sql
	 */
	private String makeSqlForWordCount() {
		String sql = COUNT + FROM + WHERE_WORD;
		return sql;
	}

	/**
	 * ジャンルIDでの検索
	 *
	 * @return sql 実行sql
	 */
	private String makeSqlByGenreId(String sort, String order) {
		String sql = SELECT + FROM + WHERE_GENRE + makeSqlForOrderBy(sort, order) + LIMIT;
		return sql;
	}

	/**
	 * ジャンルIDでのカウント
	 *
	 * @return sql 実行sql
	 */
	private String makeSqlForGenreCount() {
		String sql = COUNT + FROM + WHERE_GENRE;
		return sql;
	}

	/**
	 * カラム名に変換
	 *
	 * @param sort
	 * @return
	 */
	private String createSortColumn(String sort) {

		String sortColumn;
		switch (sort) {
			case "created":
				sortColumn = "s.created_at";
				break;

			case "name":
				sortColumn = "u.name";
				break;

			default:
				sortColumn = "u.created";
				break;
		}

		return sortColumn;
	}

	/**
	 * order by 句の生成
	 *
	 * @param sort
	 * @param order
	 * @return
	 */
	private String makeSqlForOrderBy(String sort, String order) {
		String sortColumn = createSortColumn(sort);
		return ORDER_BY + sortColumn + " " + order + " ";
	}
}
