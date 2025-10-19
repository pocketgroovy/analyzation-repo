package jp.cloudcasting.bijin.common.repository.impl;

class OfferSqlBuilder {
	
	private String sql;
	
	private String select;
	private String table;
	private String where;
	private String order;
	private String limit;
	
	public OfferSqlBuilder() {

		this.select = " o.id as subscriber_id, "
				+ " o.job_id, "
				+ " o.receiver_id, "
				+ " sns.twitter_access_token, "
				+ " sns.instagram_access_token, "
				+ " cd.external_check_flg, "
				+ " cd.id ";

		this.table = " FROM offer o "
				+ " INNER JOIN model m ON o.receiver_id = m.user_id "
				+ " LEFT JOIN sns ON sns.model_id = o.receiver_id"
				+ " LEFT JOIN candidate_detail cd ON cd.offer_id = o.id";
	}
	
	public String getSql() {
		return this.sql;
	}
	
	public OfferSqlBuilder setOrder(String column, String order) {
		
		// ソート対応
		String sortColumn = "id";
		if (column != null) {
            switch (column) {
                case "instagramFollowerCount":
                    sortColumn = " m.instagram_follower_count ";
                    break;

                case "twitterFollowerCount":
                    sortColumn = " m.twitter_follower_count ";
                    break;

                case "youtubeChannelRegisteredCount":
                    sortColumn = " sns.youtube_channel_registered_count ";
                    break;

                case "tiktokFollowerCount":
                    sortColumn = " sns.tiktok_follower_count ";
                    break;

                case "age":
					this.select += ", YEAR(CURDATE()) - year(m.birthdate) as age_sort ";
                    sortColumn = " age_sort ";
                    break;

                case "height":
                    sortColumn = " m.height ";
                    break;

                case "currentPrefecturesId": //
                    sortColumn = " m.current_prefectures_id ";
                    break;
                case "appointments": //
                    sortColumn = " m.appointments ";
                    break;
                default:
                    sortColumn = " o.id ";
            }
		}
		
		// ソート順
		if (order == null) {
			order = "desc";
		} else {
			order = (order.equals("desc")) ? order : "asc";
		}
		if(column == "age"){
			order = "desc";
		}

		// set
		this.order = " ORDER BY " + sortColumn + " " + order;

		return this;
	}
	
	public OfferSqlBuilder setLimit(String offset, String size) {

		String sql = "";
		if (size == null) {
			// sizeがnullの場合は、offsetの値によらずlimitを設定しない
			this.limit = null;
		} else {
			sql += " LIMIT ";
			if (offset == null) {
				sql += size;
			} else {
				sql += offset + ", " + size;
			}
			this.limit = sql;
		}
		
		return this;
	}
	
	public OfferSqlBuilder setSql(String sql) {
		this.sql = sql;
		return this;
	}
	
	public OfferSqlBuilder build(boolean count) {
		String sql = " SELECT ";
		if (count) {
			sql += " count(o.id) ";
		} else {
			sql += this.select + " ";
		}
		sql += this.table + " " + this.where;
		
		if (!count) {
			sql += " " + this.order + " ";
			if (this.limit != null) {
				sql += this.limit;
			}
		}
		this.sql = sql;
		
		return this;
	}
	
	public OfferSqlBuilder createWhere(long jobId, String condition) {
		this.where = " WHERE "
				+ " o.job_id = :jobId ";
		if (condition != null && !condition.equals("all")) {
			this.where += " AND " + this.createCondition(condition);
		}
		
		return this;
	}
	
	private String createCondition(String condition) {
		
		String sql = " ";
		switch (condition) {

			case "all":
				break;

			case "undetermined": // 未判定
				sql = "o.status = 6";
				break;

			case "underReview": // 検討中
				sql = "o.status = 7";
				break;
				
			case "underFinished": // 成立決済待ち
				sql = "o.status = 8";
				break;
				
			case "finished": // 成立完了
				sql = "o.status = 10";
				break;
				
			case "failure": // 不成立
				sql = "(o.status = 2 or o.status = 3 or o.status = 4)";
				break;

			case "candidateFlag":
				sql = "o.candidate_flag = 1";
				break;
			case "externalCheckFlg":
				sql = "cd.external_check_flg = 1";
				break;
			case "male":
				sql = "m.gender = 'male'";
				break;
			case "female":
				sql = "m.gender = 'female'";
				break;
			case "otherGenders":
				sql = "m.gender != 'female' AND m.gender != 'male' ";
				break;
				
			default:
				break;
		}	
		sql += " ";

		return sql;
	}
	
	
	
}