package jp.cloudcasting.bijin.common.repository.enterprise.impl;

import com.google.common.collect.ImmutableMap;
import jp.cloudcasting.bijin.common.crypto.Crypto;
import jp.cloudcasting.bijin.common.entity.ExtendWebsite;
import jp.cloudcasting.bijin.common.entity.Sns;
import jp.cloudcasting.bijin.common.repository.enterprise.EnterpriseCastPagingRepository;
import jp.cloudcasting.bijin.portal.dto.enterprise.EnterpriseCastAgentManagementDto;
import jp.cloudcasting.bijin.portal.dto.enterprise.EnterpriseCastManagementDto;
import jp.cloudcasting.bijin.portal.dto.enterprise.EnterpriseTagsDto;
import jp.cloudcasting.bijin.portal.dto.GenretagDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Objects;

@Repository
public class EnterpriseCastPagingRepositoryImpl implements EnterpriseCastPagingRepository {


	private static final String SQL_SELECT_BASE =
			"SELECT " +
					"m.user_id, " +
					"m.profile_code, " +
					"m.bms_image_hash1, " +
					"m.occupation, " +
					"m.birthdate, " +
					"m.current_prefectures_id, " +
					"m.height, " +
					"m.bust, " +
					"m.waist, " +
					"m.hip, " +
					"m.shoe_size, " +
					"m.special_skill, " +
					"m.has_model_experience, " +
					"m.has_acting_experience, " +
					"m.performance, " +
					"m.my_appeal, " +
					"m.youtube_url, " +
					"m.facebook_friend_count, " +
					"m.twitter_follower_count, " +
					"m.instagram_follower_count, " +
					"m.blog_url, " +
					"m.priority, " +
					"m.last_name, " +
					"m.first_name, " +
					"m.last_name_kana, " +
					"m.first_name_kana, " +
					"m.prefecture_id, " +
					"m.zip, " +
					"m.address1, " +
					"m.address2, " +
					"m.tel, " +
					"m.gender, " +
					"m.is_production_affiliation, " +
					"m.salt, " +
					"m.twitter_url, " +
					"m.instagram_url, " +
					"m.profile, " +
					"m.reach, " +
					"m.organizer_id, " +
					"m.image2, " +
					"m.image3, " +
					"m.image4, " +
					"m.genre, " +
					"m.instagram_account, " +
					"m.roots, " +
					"m.price, " +
					"m.weight, " +
					"IFNULL(m.has_marriage, 2) AS has_marriage,  " +
					"IFNULL(m.has_child, 2) AS has_child, " +
					"m.experience, " +
					"m.occupation_detail, " +
					"m.production_name, " +
					"m.mynumber, " +
					"m.average_response_time, " +
					"m.average_evaluation, " +
					"m.appointments, " +
					"m.agency_code, " +
					"m.is_open_profile, " +
					"m.catch_copy, " +
					"m.wish_work_prefecture_id, " +
					"m.country, " +
					"s.*, " +
					"u.*, " +
					"sns.* ";

	private static final String SQL_GENRE_TAG_BASE =
			"SELECT g.* FROM user_genre_tag ug " +
					"LEFT JOIN genre_tag g ON ug.tag_id = g.id " +
					"WHERE ug.user_id = :userId " +
					"AND ug.status = 1 AND g.status = 1 ";

	private static final String SQL_SNS_BASE =
			"SELECT s.* FROM sns s " +
					"WHERE s.model_id = :userId";

	private static final String SQL_ENTERPRISE_TAG_BASE  =
			"SELECT et.* from enterprise_tags et INNER JOIN enterprise_models_tags emt ON et.id = emt.tag_id " +
					"WHERE emt.profile_code = :profileCode ";

	private static final String SQL_EXTEND_WEBSITE_BASE =
			"SELECT ex.* FROM extend_website ex " +
					"WHERE ex.model_id = :userId";

	//ベースSQL（カウント選択句）
	private static final String SQL_SELECT_COUNT_BASE_START = "SELECT COUNT(*) FROM( SELECT m.user_id ";
	private static final String SQL_SELECT_COUNT_BASE_END = ") count";

	//検索ベースＳＱＬ（結合句）
	private static final String SQL_FROM_BASE =
			"FROM model m " ;

	//検索ベースＳＱＬ（条件句）
	private static final String SQL_WHERE_BASE =
			"WHERE m.user_id > 0 AND u.user_status = 1 " ;

	private static final String SQL_CAST_GENRE_LIST = "SELECT genre_id FROM cast_genre_relation WHERE model_id = :userId";

	@Autowired
	NamedParameterJdbcTemplate jdbcTemplate;


	/**
	 * 条件検索ページャ取得
	 */
	@Override
	public Page<EnterpriseCastManagementDto> castManagementFilter(
			String name,
			String profileCode,
			Integer tagId,
			Integer minHeight,
			Integer maxHeight,
			String order,
			String sortColumn,
			String query,
			Long organizerId,
			String agencyCode,
			Pageable pageable,
			byte entry
	) {
		Objects.requireNonNull(pageable);

		Integer count = jdbcTemplate.queryForObject(
				createTalentSearchSql(name, profileCode, tagId, minHeight, maxHeight, order, sortColumn, query, organizerId, agencyCode, -1, -1, true, entry),
				getTalentSearchParameter(tagId, minHeight, maxHeight, query, organizerId, agencyCode, -1, -1),
				Integer.class);

		List<EnterpriseCastManagementDto> list = jdbcTemplate.query(
				createTalentSearchSql(name, profileCode, tagId, minHeight, maxHeight, order, sortColumn, query, organizerId, agencyCode, (int) pageable.getOffset(), pageable.getPageSize(), false, entry),
				getTalentSearchParameter(tagId, minHeight, maxHeight, query, organizerId, agencyCode, (int) pageable.getOffset(), pageable.getPageSize()),
				(rs, rowNum) -> {
					return new EnterpriseCastManagementDto(
							rs.getLong("user_id"),
							rs.getString("profile_code"),
							rs.getString("bms_image_hash1"),
							rs.getString("image2"),
							rs.getString("image3"),
							rs.getString("image4"),
							rs.getString("occupation"),
							rs.getDate("birthdate"),
							rs.getByte("current_prefectures_id"),
							rs.getShort("height"),
							rs.getByte("bust"),
							rs.getByte("waist"),
							rs.getByte("hip"),
							rs.getString("shoe_size"),
							rs.getByte("priority"),
							rs.getString("special_skill"),
							rs.getBoolean("has_model_experience"),
							rs.getBoolean("has_acting_experience"),
							rs.getString("performance"),
							rs.getString("my_appeal"),
							Crypto.decrypt(rs.getString("youtube_url")),
							rs.getInt("facebook_friend_count"),
							rs.getInt("twitter_follower_count"),
							rs.getInt("instagram_follower_count"),
							Crypto.decrypt(rs.getString("blog_url")),
							rs.getLong("version"),
							rs.getString("name"),
							rs.getString("token"),
							Crypto.decrypt(rs.getString("email")),
							rs.getString("last_name"),
							rs.getString("first_name"),
							rs.getString("last_name_kana"),
							rs.getString("first_name_kana"),
							rs.getByte("prefecture_id"),
							Crypto.decrypt(rs.getString("zip")),
							Crypto.decrypt(rs.getString("address1")),
							Crypto.decrypt(rs.getString("address2")),
							Crypto.decrypt(rs.getString("tel")),
							rs.getString("gender"),
							rs.getByte("user_status"),
							rs.getByte("type_id"),
							rs.getBoolean("is_production_affiliation"),
							rs.getString("production_name"),
							rs.getString("occupation_detail"),
							rs.getShort("weight"),
							rs.getInt("has_marriage") > 1? null : rs.getBoolean("has_marriage"),
							rs.getInt("has_child") > 1? null : rs.getBoolean("has_child"),
							rs.getString("experience"),
							rs.getInt("average_response_time"),
							rs.getByte("average_evaluation"),
							rs.getInt("appointments"),
							rs.getLong("organizer_id"),
							rs.getString("agency_code"),
							rs.getByte("is_open_profile"),
							jdbcTemplate.query(
									SQL_GENRE_TAG_BASE,
									ImmutableMap.of("userId", rs.getLong("user_id")),
									(rs1, rowNum1) -> {
										return new GenretagDto(
												rs1.getLong("id"),
												rs1.getString("name"),
												rs1.getString("main_img"),
												rs1.getByte("type_id"),
												rs1.getByte("status"),
												rs1.getTimestamp("upd_date"),
												rs1.getTimestamp("created"),
												rs1.getInt("display_area_public"),
												rs1.getInt("display_area_cast_management"),
												rs1.getInt("display_area_candidate_list"),
												rs1.getInt("display_area_search"),
												rs1.getByte("negative_flag")
										);
									}
							),
							checkLine(rs.getLong("user_id")),
							Crypto.decrypt(rs.getString("s.protector_name")),
							Crypto.decrypt(rs.getString("s.protector_address")),
							Crypto.decrypt(rs.getString("s.protector_tel")),
							Crypto.decrypt(rs.getString("s.protector_email")),
							rs.getTimestamp("created"),
							rs.getTimestamp("last_login"),
							Crypto.decrypt(rs.getString("twitter_url")),
							rs.getString("twitter_account_name"),
							Crypto.decrypt(rs.getString("instagram_url")),
							Crypto.decrypt(rs.getString("instagram_account")),
							rs.getString("catch_copy"),
							jdbcTemplate.query(
									SQL_CAST_GENRE_LIST,
									ImmutableMap.of("userId", rs.getLong("user_id")),
									(rs2, rowNum2) -> {
										return rs2.getLong("genre_id");
									}
							),
							rs.getString("wish_work_prefecture_id"),
							jdbcTemplate.query(
									SQL_ENTERPRISE_TAG_BASE,
									ImmutableMap.of("profileCode", rs.getString("profile_code")),
									(rs3, rowNum3) -> {
										return new EnterpriseTagsDto(
												rs3.getInt("id"),
												rs3.getLong("created_by"),
												rs3.getString("label"),
												rs3.getString("memo"),
												0,
												rs3.getTimestamp("created_at"),
												rs3.getTimestamp("updated_at")
										);
									}
							),
							rs.getString("line_access_token"),
							rs.getString("youtube_channel_url"),
							rs.getInt("youtube_channel_registered_count"),
							rs.getString("tiktok_user_id"),
							rs.getInt("tiktok_follower_count"),
							jdbcTemplate.query(
									SQL_EXTEND_WEBSITE_BASE,
									ImmutableMap.of("userId", rs.getString("user_id")),
									(rs4, rowNum4) -> {
										return new ExtendWebsite(
												rs4.getInt("id"),
												rs4.getLong("model_id"),
												rs4.getString("website_title"),
												rs4.getString("url"),
												rs4.getLong("follower_count")
										);
									}
							),
							rs.getString("country")
					);
				});

		return new PageImpl<>(list, pageable, count);
	}

	/**
	 * 条件検索ページャ取得
	 */
	@Override
	public Page<EnterpriseCastAgentManagementDto> castAgentManagementFilter(
			String name,
			String profileCode,
			Integer tagId,
			Integer minHeight,
			Integer maxHeight,
			String order,
			String sortColumn,
			String query,
			Long organizerId,
			String agencyCode,
			Pageable pageable) {
		Objects.requireNonNull(pageable);
		Integer count = jdbcTemplate.queryForObject(
				createTalentSearchSql(name, profileCode, tagId, minHeight, maxHeight, order, sortColumn, query, organizerId, agencyCode, -1, -1, true, (byte)1),
				getTalentSearchParameter(tagId, minHeight, maxHeight, query, organizerId, agencyCode, -1, -1),
				Integer.class);

		List<EnterpriseCastAgentManagementDto> list = jdbcTemplate.query(
				createTalentSearchSql(name, profileCode, tagId, minHeight, maxHeight, order, sortColumn, query, organizerId, agencyCode, (int) pageable.getOffset(), pageable.getPageSize(), false, (byte)1),
				getTalentSearchParameter(tagId, minHeight, maxHeight, query, organizerId, agencyCode, (int) pageable.getOffset(), pageable.getPageSize()),
				(rs, rowNum) -> {
					return new EnterpriseCastAgentManagementDto(
							rs.getLong("user_id"),
							rs.getString("profile_code"),
							rs.getString("bms_image_hash1"),
							rs.getString("image2"),
							rs.getString("image3"),
							rs.getString("image4"),
							rs.getString("occupation"),
							rs.getDate("birthdate"),
							rs.getByte("current_prefectures_id"),
							rs.getShort("height"),
							rs.getByte("bust"),
							rs.getByte("waist"),
							rs.getByte("hip"),
							rs.getString("shoe_size"),
							rs.getByte("priority"),
							rs.getString("special_skill"),
							rs.getBoolean("has_model_experience"),
							rs.getBoolean("has_acting_experience"),
							rs.getString("performance"),
							rs.getString("my_appeal"),
							Crypto.decrypt(rs.getString("youtube_url")),
							rs.getInt("facebook_friend_count"),
							rs.getInt("twitter_follower_count"),
							rs.getInt("instagram_follower_count"),
							Crypto.decrypt(rs.getString("blog_url")),
							rs.getLong("version"),
							rs.getString("name"),
							rs.getString("last_name"),
							rs.getString("first_name"),
							rs.getString("last_name_kana"),
							rs.getString("first_name_kana"),
							rs.getByte("prefecture_id"),
							rs.getString("gender"),
							rs.getByte("user_status"),
							rs.getByte("type_id"),
							rs.getBoolean("is_production_affiliation"),
							rs.getString("production_name"),
							rs.getString("occupation_detail"),
							rs.getShort("weight"),
							rs.getBoolean("has_marriage"),
							rs.getBoolean("has_child"),
							rs.getString("experience"),
							rs.getInt("average_response_time"),
							rs.getByte("average_evaluation"),
							rs.getInt("appointments"),
							rs.getLong("organizer_id"),
							rs.getString("agency_code"),
							jdbcTemplate.query(
									SQL_GENRE_TAG_BASE,
									ImmutableMap.of("userId", rs.getLong("user_id")),
									(rs1, rowNum1) -> {
										return new GenretagDto(
												rs1.getLong("id"),
												rs1.getString("name"),
												rs1.getString("main_img"),
												rs1.getByte("type_id"),
												rs1.getByte("status"),
												rs1.getTimestamp("upd_date"),
												rs1.getTimestamp("created"),
												rs1.getInt("display_area_public"),
												rs1.getInt("display_area_cast_management"),
												rs1.getInt("display_area_candidate_list"),
												rs1.getInt("display_area_search"),
												rs1.getByte("negative_flag")
										);
									}
							),
							checkLine(rs.getLong("user_id")),
							rs.getTimestamp("created"),
							rs.getTimestamp("last_login"),
							rs.getString("catch_copy"),
							jdbcTemplate.query(
									SQL_CAST_GENRE_LIST,
									ImmutableMap.of("userId", rs.getLong("user_id")),
									(rs2, rowNum2) -> {
										return rs2.getLong("genre_id");
									}
							),
							rs.getString("wish_work_prefecture_id"),
							jdbcTemplate.query(
									SQL_ENTERPRISE_TAG_BASE,
									ImmutableMap.of("profileCode", rs.getString("profile_code")),
									(rs3, rowNum3) -> {
										return new EnterpriseTagsDto(
												rs3.getInt("id"),
												rs3.getLong("created_by"),
												rs3.getString("label"),
												rs3.getString("memo"),
												0,
												rs3.getTimestamp("created_at"),
												rs3.getTimestamp("updated_at")
										);
									}
							),
							rs.getString("line_access_token"),
							rs.getByte("is_open_profile"),
							Crypto.decrypt(rs.getString("instagram_account")),
							rs.getString("twitter_account_name"),
							rs.getString("youtube_channel_url"),
							rs.getInt("youtube_channel_registered_count"),
							rs.getString("tiktok_user_id"),
							rs.getInt("tiktok_follower_count"),
							rs.getString("country")
					);
				});

		return new PageImpl<>(list, pageable, count);
	}

	/*
	 * LINE認証確認
	 */
	private boolean checkLine(Long userId){
		try{
			Sns sns = jdbcTemplate.queryForObject(
					SQL_SNS_BASE,
					new MapSqlParameterSource().addValue("userId", userId),
					new BeanPropertyRowMapper<Sns>(Sns.class));
			if(sns != null && sns.getLineAccessToken() == null){
				return true;
			}else {
				return false;
			}
		}catch (EmptyResultDataAccessException ex){
			return false;
		}
	}

	/**
	 * 条件検索SQL作成
	 *
	 * @return SQL
	 */
	private String createTalentSearchSql(
			String name,
			String profileCode,
			Integer tagId,
			Integer minHeight,
			Integer maxHeight,
			String order,
			String sortColumn,
			String query,
			Long organizerId,
			String agencyCode,
			int startLimit,
			int endLimit,
			boolean isCount,
			byte entry
	) {
		String sql = SQL_SELECT_BASE;

		if (isCount == true){
			sql = SQL_SELECT_COUNT_BASE_START;
		}

		sql += SQL_FROM_BASE;

		// tagIdで検索する場合はまずinner join
		if (Objects.nonNull(tagId)) {
			sql += "INNER JOIN enterprise_models_tags emt on m.profile_code = emt.profile_code ";
		}

		sql += "LEFT JOIN user u ON m.user_id = u.id  ";
		sql += "LEFT JOIN model_sub_profile s ON m.user_id = s.model_id  ";
		sql += "LEFT JOIN sns ON m.user_id = sns.model_id  ";

		sql += SQL_WHERE_BASE;
		sql += (Objects.isNull(tagId)) ? "" : "AND emt.tag_id = :tagId ";
		sql += (name == null) ? "" : "AND u.name LIKE '%" + name + "%' ";
		sql += (profileCode == null) ? "" : "AND m.profile_code LIKE '%" + profileCode + "%' ";
		sql += (minHeight == null) ? "" : "AND m.height >= :minHeight ";
		sql += (maxHeight == null) ? "" : "AND m.height <= :maxHeight ";
		sql += (organizerId == null) ? "" : "AND m.organizer_id = :organizerId ";
		sql += (agencyCode == null) ? "" : "AND m.agency_code = :agencyCode ";
		sql += (Objects.nonNull(query) && !query.equals("")) ? "AND (m.performance LIKE :query OR u.name LIKE :query OR m.profile_code = :query_pmatch) " : "";

		if(entry != (byte)1) {
			sql += "AND ( u.name IS NULL OR u.name = '' " +
				"OR m.bms_image_hash1 IS NULL OR m.bms_image_hash1 = '' OR m.bms_image_hash1 like '%delete%' " +
				"OR m.my_appeal IS NULL OR m.my_appeal = '' " + 
				"OR NOT EXISTS (SELECT genre_id FROM cast_genre_relation WHERE model_id = u.id) " + 
				"OR m.wish_work_prefecture_id IS NULL OR m.wish_work_prefecture_id NOT LIKE '%1%' " + 
				"OR m.experience IS NULL OR m.experience = '' " + 
				"OR m.performance IS NULL OR m.performance = '' " +
				"OR m.last_name IS NULL OR m.last_name = '' " +
				"OR m.first_name IS NULL OR m.first_name = '' " +
				"OR m.last_name_kana IS NULL OR m.last_name_kana = '' " +
				"OR m.first_name_kana IS NULL OR m.first_name_kana = '' ) "
				;
		}

		if (order == null)order = "DESC";

		if (!isCount) {
			if (sortColumn == null) sortColumn = "m.user_id";
			sql += "ORDER BY " + sortColumn + " " + order + " ";
		}

		if (startLimit > -1 && endLimit > -1){
			sql += " LIMIT :startLimit, :endLimit ";
		}

		if (isCount == true){
			sql += SQL_SELECT_COUNT_BASE_END;
		}

		return sql;
	}

	/**
	 * 条件検索パラメータ取得
	 *
	 * @param organizerId           オーガナイザーID
	 * @return
	 */
	private ImmutableMap<String, Object> getTalentSearchParameter(
			Integer tagId,
			Integer minHeight,
			Integer maxHeight,
			String query,
			Long organizerId,
			String agencyCode,
			int startLimit,
			int endLimit
	) {
		ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();

		if (Objects.nonNull(tagId)) {
			builder.put("tagId", tagId);
		}

		if (Objects.nonNull(query) && !query.equals("")) {
			builder.put("query", "%" + query + "%");
			builder.put("query_pmatch", query );			
		}

		if (organizerId != null) {
			builder.put("organizerId", organizerId);
		}

		if (agencyCode != null) {
			builder.put("agencyCode", agencyCode);
		}

		if (minHeight != null) {
			builder.put("minHeight", minHeight);
		}

		if (maxHeight != null) {
			builder.put("maxHeight", maxHeight);
		}

		if (startLimit > -1 && endLimit > -1){
			builder.put("startLimit", startLimit);
			builder.put("endLimit", endLimit);
		}
		return builder.build();
	}

}
