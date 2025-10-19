package jp.cloudcasting.bijin.common.repository.impl;

import com.google.common.collect.ImmutableMap;
import jp.cloudcasting.bijin.common.crypto.Crypto;
import jp.cloudcasting.bijin.common.entity.Sns;
import jp.cloudcasting.bijin.common.entity.CastGenreRelation;
import jp.cloudcasting.bijin.common.repository.CastPagingRepository;
import jp.cloudcasting.bijin.portal.dto.CastAgentManagementDto;
import jp.cloudcasting.bijin.portal.dto.CastManagementDto;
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
public class CastPagingRepositoryImpl implements CastPagingRepository {

	  //ベースSQL（選択句）
//	  private static final String SQL_SELECT_BASE =
//	          "SELECT " +
//	        		  "m.*, " +
//	                  "s.*, " +
//	        		  "u.* ";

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
	  public Page<CastManagementDto> castManagementFilter(
			  	String name,
			  	String profileCode,
				Integer minHeight,
				Integer maxHeight,
			  	String order,
			  	String sortColumn,
				Long organizerId,
				String agencyCode,
				Pageable pageable) {
	      Objects.requireNonNull(pageable);
	      Integer count = jdbcTemplate.queryForObject(
	              createTalentSearchSql(name, profileCode, minHeight, maxHeight, order, sortColumn, organizerId, agencyCode, -1, -1, true),
	              getTalentSearchParameter(minHeight, maxHeight, organizerId, agencyCode, -1, -1),
	              Integer.class);

	      List<CastManagementDto> list = jdbcTemplate.query(
	    		  createTalentSearchSql(name, profileCode, minHeight, maxHeight, order, sortColumn, organizerId, agencyCode, (int) pageable.getOffset(), pageable.getPageSize(), false),
	    		  getTalentSearchParameter(minHeight, maxHeight, organizerId, agencyCode, (int) pageable.getOffset(), pageable.getPageSize()),
	              (rs, rowNum) -> {
	                  return new CastManagementDto(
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
                              rs.getString("country")
					  );
	              });

	      System.out.println("PPPPPPPPPPPPPPPPPP");
	      System.out.println(list);
	      System.out.println("EEEEEEEEEEEEEEEEEE");
	      return new PageImpl<>(list, pageable, count);
	  }

	/**
	 * 条件検索ページャ取得
	 */
	@Override
	public Page<CastAgentManagementDto> castAgentManagementFilter(
			String name,
			String profileCode,
			Integer minHeight,
			Integer maxHeight,
			String order,
			String sortColumn,
			Long organizerId,
			String agencyCode,
			Pageable pageable) {
		Objects.requireNonNull(pageable);
		Integer count = jdbcTemplate.queryForObject(
				createTalentSearchSql(name, profileCode, minHeight, maxHeight, order, sortColumn, organizerId, agencyCode, -1, -1, true),
				getTalentSearchParameter(minHeight, maxHeight, organizerId, agencyCode, -1, -1),
				Integer.class);

		List<CastAgentManagementDto> list = jdbcTemplate.query(
				createTalentSearchSql(name, profileCode, minHeight, maxHeight, order, sortColumn, organizerId, agencyCode, (int) pageable.getOffset(), pageable.getPageSize(), false),
				getTalentSearchParameter(minHeight, maxHeight, organizerId, agencyCode, (int) pageable.getOffset(), pageable.getPageSize()),
				(rs, rowNum) -> {
					return new CastAgentManagementDto(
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
                            rs.getString("wish_work_prefecture_id")
					);
				});

		System.out.println("PPPPPPPPPPPPPPPPPP");
		System.out.println(list);
		System.out.println("EEEEEEEEEEEEEEEEEE");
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
			Integer minHeight,
			Integer maxHeight,
			String order,
			String sortColumn,
			Long organizerId,
			String agencyCode,
	        int startLimit,
	        int endLimit,
	        boolean isCount
	          ) {
	      String sql = SQL_SELECT_BASE;

	      if(isCount == true){
	          sql = SQL_SELECT_COUNT_BASE_START;
	      }

	      sql += SQL_FROM_BASE;

	      sql += "LEFT JOIN user u ON m.user_id = u.id  ";
          sql += "LEFT JOIN model_sub_profile s ON m.user_id = s.model_id  ";
          sql += "LEFT JOIN sns ON m.user_id = sns.model_id  ";

	      sql += SQL_WHERE_BASE;
	      sql += (name == null) ? "" : "AND u.name LIKE '%" + name + "%' ";
		  sql += (profileCode == null) ? "" : "AND m.profile_code LIKE '%" + profileCode + "%' ";
		  sql += (minHeight == null) ? "" : "AND m.height >= :minHeight ";
		  sql += (maxHeight == null) ? "" : "AND m.height <= :maxHeight ";
	      sql += (organizerId == null) ? "" : "AND m.organizer_id = :organizerId ";
		  sql += (agencyCode == null) ? "" : "AND m.agency_code = :agencyCode ";

		  if(order == null)order = "DESC";
		  if(sortColumn == null)sortColumn = "m.user_id";
	      sql += "ORDER BY " + sortColumn + " " + order + " ";

	      if (startLimit > -1 && endLimit > -1){
	          sql += " LIMIT :startLimit, :endLimit ";
	      }

	      if(isCount == true){
	          sql += SQL_SELECT_COUNT_BASE_END;
	      }

	      System.out.println("XXXXXXXXXXXXXXXXXXXXXXXXXXX");
	      System.out.println(sql);
	      System.out.println("XXXXXXXXXXXXXXXXXXXXXXXXXXX");
	      return sql;
	  }

	  /**
	   * 条件検索パラメータ取得
	   *
	   * @param organizerId           オーガナイザーID
	   * @return
	   */
	  private ImmutableMap<String, Object> getTalentSearchParameter(
			  Integer minHeight,
			  Integer maxHeight,
			  Long organizerId,
			  String agencyCode,
	          int startLimit,
	          int endLimit
	          ) {
	      ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();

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
