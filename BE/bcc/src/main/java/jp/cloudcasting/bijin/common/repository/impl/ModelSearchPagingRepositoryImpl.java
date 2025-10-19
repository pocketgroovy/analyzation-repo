package jp.cloudcasting.bijin.common.repository.impl;

import com.google.common.collect.ImmutableMap;
import jp.cloudcasting.bijin.common.crypto.Crypto;
import jp.cloudcasting.bijin.common.entity.CastGenreRelation;
import jp.cloudcasting.bijin.common.repository.ModelSearchPagingRepository;
import jp.cloudcasting.bijin.portal.dto.GenretagDto;
import jp.cloudcasting.bijin.portal.dto.PrivateModelProfileDto;

import jp.cloudcasting.bijin.portal.form.admin.AdminCastModelListSearchForm;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

@Repository
public class ModelSearchPagingRepositoryImpl implements ModelSearchPagingRepository {

	  //ベースSQL（選択句）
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
					  "m.model_price, " +
					  "m.influencer_price, " +
					  "m.talent_price, " +
					  "m.wish_work_prefecture_id, " +
					  "m.country, " +
					  "m.test_flg, " +
                "u.*, " +
                "c.*, " +
                "cu.*, " +
                "a.*, " +
                "s.*, " +
                "sp.*, " +
                "(COALESCE(m.facebook_friend_count,0) + COALESCE(m.twitter_follower_count,0) + COALESCE(m.instagram_follower_count,0)) as follower ";

	  private static final String SQL_GENRE_TAG_BASE =
                 "SELECT g.* FROM user_genre_tag ug " +
                             "LEFT JOIN genre_tag g ON ug.tag_id = g.id " +
                             "WHERE ug.user_id = :userId " +
                               "AND ug.status = 1";

	  private static final String SQL_CAST_GENRE_RELATION_BASE =
			  "SELECT genre_id FROM cast_genre_relation WHERE model_id = :modelId ";

	  //ベースSQL（カウント選択句）
	  private static final String SQL_SELECT_COUNT_BASE_START = "SELECT COUNT(*) FROM( SELECT m.user_id ";
	  private static final String SQL_SELECT_COUNT_BASE_END = ") count";

	  //検索ベースＳＱＬ（結合句）
	  private static final String SQL_FROM_BASE =
			  "FROM model m " ;

	  //検索ベースＳＱＬ（条件句）
	  private static final String SQL_WHERE_BASE =
			  "WHERE " ;

	  @Autowired
	  NamedParameterJdbcTemplate jdbcTemplate;


	  /**
	   * ログイン後モデル条件検索ページャ取得
	   */
	  @Override
	  public Page<PrivateModelProfileDto> findModelBySearchFilter(
			  AdminCastModelListSearchForm params,
			  Pageable pageable) {
	      Objects.requireNonNull(pageable);
	      Integer count = jdbcTemplate.queryForObject(
	              createModelSearchSql(params.getSearchValue(), params.getMinHeight(), params.getMaxHeight(), -1, -1, params.getSearchProfileCode(), params.getSearchAddress(), params.getSearchNickName(), params.getSearchLastName(), params.getSearchFirstName(), params.getSearchAffiliation(), params.getSearchSnsUsername(), params.getSearchTel(), true, params.getOrder(), params.getSortColumn(), params.getGenderValue(), params.getUserStatus()),
	              getModelSearchParameter(params.getSearchValue(), params.getMinHeight(), params.getMaxHeight(), -1, -1),
	              Integer.class);

	      List<PrivateModelProfileDto> list = jdbcTemplate.query(
	    		  createModelSearchSql(params.getSearchValue(), params.getMinHeight(), params.getMaxHeight(), (int) pageable.getOffset(), pageable.getPageSize(), params.getSearchProfileCode(), params.getSearchAddress(), params.getSearchNickName(), params.getSearchLastName(), params.getSearchFirstName(), params.getSearchAffiliation(), params.getSearchSnsUsername(), params.getSearchTel(), false, params.getOrder(), params.getSortColumn(), params.getGenderValue(), params.getUserStatus()),
	    		  getModelSearchParameter(params.getSearchValue(), params.getMinHeight(), params.getMaxHeight(), (int) pageable.getOffset(), pageable.getPageSize()),
	              (rs, rowNum) -> {
	                  return new PrivateModelProfileDto(
	                		  rs.getLong("user_id"),
	                		  rs.getString("profile_code"),
	                		  rs.getString("bms_image_hash1"),
                              rs.getString("image2"),
                              rs.getString("image3"),
                              rs.getString("image4"),
	                		  rs.getString("occupation"),
	                		  rs.getString("occupation_detail"),
	                		  rs.getDate("birthdate"),
	                		  rs.getByte("current_prefectures_id"),
	                		  rs.getByte("prefecture_id"),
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
	                		  Crypto.decrypt(rs.getString("twitter_url")),
	                		  Crypto.decrypt(rs.getString("instagram_url")),
	                		  rs.getInt("facebook_friend_count"),
	                		  rs.getInt("twitter_follower_count"),
	                		  rs.getInt("instagram_follower_count"),
	                		  Crypto.decrypt(rs.getString("blog_url")),
	                		  rs.getLong("version"),
	                		  rs.getString("u.name"),
	                		  rs.getString("u.token"),
                              rs.getInt("average_response_time"),
                              rs.getByte("average_evaluation"),
                              rs.getInt("appointments"),
                              rs.getString("first_name"),
                              rs.getString("last_name"),
                              rs.getString("first_name_kana"),
                              rs.getString("last_name_kana"),
							  Crypto.decrypt(rs.getString("u.email")),
							  Crypto.decrypt(rs.getString("tel")),
					          Crypto.decrypt(rs.getString("zip")),
					          rs.getString("gender"),
							  rs.getByte("current_prefectures_id"),
							  Crypto.decrypt(rs.getString("address1")),
							  Crypto.decrypt(rs.getString("address2")),
                              rs.getString("a.code"),
                              rs.getString("a.name"),
                              rs.getTimestamp("u.created"),
                              rs.getBoolean("is_production_affiliation"),
                              rs.getString("production_name"),
                              rs.getString("experience"),
                              rs.getShort("weight"),
                              rs.getInt("has_marriage") > 1? null : rs.getBoolean("has_marriage"),
        					  rs.getInt("has_child") > 1? null : rs.getBoolean("has_child"),
                              rs.getString("s.line_access_token"),
                              rs.getString("s.twitter_access_token"),
                              rs.getString("s.facebook_access_token"),
                              Crypto.decrypt(rs.getString("m.instagram_account")),
							  rs.getString("s.twitter_account_name"),
							  rs.getString("s.facebook_account_name"),
							  Crypto.decrypt(rs.getString("m.instagram_account")),
                              rs.getByte("is_open_profile"),
                              rs.getString("c.agency_code"),
                              rs.getString("cu.name"),
                              Crypto.decrypt(rs.getString("sp.protector_name")),
                              Crypto.decrypt(rs.getString("sp.protector_address")),
                              Crypto.decrypt(rs.getString("sp.protector_tel")),
                              Crypto.decrypt(rs.getString("sp.protector_email")),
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
                              rs.getLong("u.type_id"),
                              rs.getString("m.catch_copy"),
							  rs.getString("model_price"),
							  rs.getString("influencer_price"),
							  rs.getString("talent_price"),
							  rs.getString("youtube_channel_url"),
							  rs.getString("youtube_channel_registered_count") == null ? null : rs.getInt("youtube_channel_registered_count"),
							  rs.getString("tiktok_user_id"),
							  rs.getString("tiktok_follower_count") == null ? null : rs.getInt("tiktok_follower_count"),
							  jdbcTemplate.query(
	                                  SQL_CAST_GENRE_RELATION_BASE,
	                                  ImmutableMap.of("modelId", rs.getLong("user_id")),
	                                  (rs2, rowNum2) -> {
	                                      return rs2.getLong("genre_id");
	                                  }
	                          ),
							  rs.getString("wish_work_prefecture_id"),
							  rs.getString("country"),
							  rs.getLong("organizer_id"),
							  rs.getByte("test_flg")
					  );
	              });
	      return new PageImpl<>(list, pageable, count);
	  }


	  /**
	   * 条件検索SQL作成
	   * @return SQL
	   */
	  private String createModelSearchSql(
			  	String searchValue,
				short heightMin,
				short heightMax,
	        	int startLimit,
	        	int endLimit,
                boolean searchProfileCode,
                boolean searchAddress,
                boolean searchNickName,
                boolean searchLastName,
                boolean searchFirstName,
                boolean searchAffiliation,
				boolean searchSnsUsername,
	        	boolean searchTel,
	        	boolean isCount,
	            String order,
	            String sortColumn,
				String gender,
				Byte userStatus
	          ) {
	      String sql = SQL_SELECT_BASE;

	      if(isCount == true){
	          sql = SQL_SELECT_COUNT_BASE_START;
	      }

	      sql += SQL_FROM_BASE;

	      sql += "LEFT JOIN user u ON m.user_id = u.id  ";
          sql += "LEFT JOIN client c ON m.organizer_id = c.user_id  ";
          sql += "LEFT JOIN user cu ON m.organizer_id = cu.id  ";
          sql += "LEFT JOIN agency a ON m.agency_code = a.code  ";
          sql += "LEFT JOIN sns s ON m.user_id = s.model_id  ";
          sql += "LEFT JOIN model_sub_profile sp ON m.user_id = sp.model_id  ";

		  sql += SQL_WHERE_BASE;
		  sql += "u.user_status = " + userStatus + " ";
	      sql += (heightMin == 0) ? "" : "AND m.height >= :heightMin ";
	      sql += (heightMax == 0) ? "" : "AND m.height <= :heightMax ";
	      System.out.println(searchProfileCode + "," + searchAddress + "," + searchNickName + "," + searchLastName + "," + searchFirstName + "," + searchAffiliation);
	      System.out.println(((searchValue == null || "".equals(searchValue)) && !searchProfileCode));
	      List<String> sqlList = new ArrayList<>();
	      if(searchProfileCode)sqlList.add("m.profile_code LIKE '%" + searchValue + "%' ");
	      if(searchAddress)sqlList.add("u.email = '" + Crypto.encrypt(searchValue) + "' ");
	      if(searchNickName)sqlList.add("u.name LIKE '%" + searchValue + "%' ");
	      if(searchLastName)sqlList.add("m.last_name LIKE '%" + searchValue + "%' ");
	      if(searchFirstName)sqlList.add("m.first_name LIKE '%" + searchValue + "%' ");
	      if(searchAffiliation)sqlList.add("(a.code LIKE '%" + searchValue + "%' OR c.agency_code LIKE '%" + searchValue + "%')");
		  if (searchSnsUsername) {
			  sqlList.add("s.tiktok_user_id LIKE :searchValue ");
			  sqlList.add("s.twitter_account_name LIKE :searchValue ");
			  sqlList.add("CONVERT(AES_DECRYPT(FROM_BASE64(instagram_account), :secretKey) USING utf8) LIKE :searchValue ");
		  }
		  if (searchTel && StringUtils.isNotBlank(searchValue)) {
			  sqlList.add("m.tel = '" + Crypto.encrypt(searchValue) + "' ");
		  }


	      if(!sqlList.isEmpty()){
	          sql += "AND (";
	          for (Iterator<String> iterator = sqlList.iterator(); iterator.hasNext();) {
	              String element = iterator.next();
	              sql += element;
	              System.out.println(element);
	              if (iterator.hasNext()) {
	                  sql += "OR ";
	              }
	            }
	          sql += ") ";
	      }

	      //性別絞り込み
	      if(StringUtils.isNotEmpty(gender)) {
	    	  if (gender.equals("1")) sql += "AND ( m.gender = 'male' ) ";
	    	  if (gender.equals("2")) sql += "AND ( m.gender = 'female' ) ";
	    	  if (gender.equals("3")) sql += "AND ( m.gender = 'extra' ) ";
	      }

	      if(!isCount){
	          if(order == null)order = "DESC";
              if(sortColumn == null)sortColumn = "m.user_id";
              sql += "ORDER BY " + sortColumn + " " + order + " ";
	      }

	      if (startLimit > -1 && endLimit > -1){
	          sql += " LIMIT :startLimit, :endLimit ";
	      }

	      if(isCount == true){
	          sql += SQL_SELECT_COUNT_BASE_END;
	      }
	      System.out.println(sql);
	      return sql;
	  }

	  /**
	   * 条件検索パラメータ取得
	   * @return
	   */
	  private ImmutableMap<String, Object> getModelSearchParameter(
			  	String searchValue,
				short heightMin,
				short heightMax,
	          	int startLimit,
	          	int endLimit
	          ) {
	      ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();

	      if (heightMin != 0) {
	          builder.put("heightMin", heightMin);
	      }

	      if (heightMax != 0) {
	          builder.put("heightMax", heightMax);
	      }

	      if (searchValue != null) {
	          builder.put("searchValue", "%" + searchValue + "%");
	      }

		  builder.put("secretKey", Crypto.SECRET_STRING);

	      if (startLimit > -1 && endLimit > -1){
	          builder.put("startLimit", startLimit);
	          builder.put("endLimit", endLimit);
	      }
	      return builder.build();
	  }
}
