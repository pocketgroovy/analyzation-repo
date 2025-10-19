package jp.cloudcasting.bijin.common.repository.impl;

class SubscriberSqlBuilder {
	
	private String sql;
	
	private String select;
	private String table;
	private String where;
	private String order;
	private String limit;
	
	public SubscriberSqlBuilder() {

		this.select = " s.id as subscriber_id, "
				+ " sns.twitter_access_token, "
				+ " sns.instagram_access_token, "
				+ " cd.id,"
				+ " cd.external_check_flg,"
				+ " s.model_id as model_id ";

		this.table = " FROM subscriber s "
				+ " INNER JOIN model md ON s.model_id = md.user_id "
				+ " LEFT JOIN sns ON sns.model_id = s.model_id"
				+ " LEFT JOIN candidate_detail cd ON cd.subscriber_id = s.id ";
	}
	
	public String getSql() {
		return this.sql;
	}
	
	public SubscriberSqlBuilder setOrder(String column, String order) {
		
		// ソート対応
        String sortColumn = "id";
        if (column != null) {
            switch (column) {
                case "instagramFollowerCount": // Instagramフォロワー数
                    sortColumn = " md.instagram_follower_count ";
                    break;

                case "twitterFollowerCount": // Twitterフォロワー数
                    sortColumn = " md.twitter_follower_count ";
                    break;

                case "youtubeChannelRegisteredCount": //Youtubeフォロワー数
                    sortColumn = " sns.youtube_channel_registered_count ";
                    break;

                case "tiktokFollowerCount": //Tiktokフォロワー数
                    sortColumn = " sns.tiktok_follower_count ";
                    break;

                case "age": //年齢
                    this.select += ", YEAR(CURDATE()) - year(md.birthdate) as age_sort ";
                    sortColumn = " age_sort ";
                    break;

                case "height": // 候補者
                    sortColumn = " s.height ";
                    break;

                case "currentPrefecturesId": //
                    sortColumn = " md.current_prefectures_id ";
                    break;
                case "appointments": //
                    sortColumn = " md.appointments ";
                    break;
                default:
                    sortColumn = " s.id ";
            }
        }

        // ソート順
        if (order == null) {
            order = "desc";
        } else {
            order = (order.equals("desc")) ? order : "asc";
        }

        // set
        this.order = " ORDER BY " + sortColumn + " " + order;

        return this;
    }
	
	public SubscriberSqlBuilder setLimit(String offset, String size) {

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
	
	public SubscriberSqlBuilder setSql(String sql) {
		this.sql = sql;
		return this;
	}
	
	public SubscriberSqlBuilder build(boolean count) {
		String sql = " SELECT ";
		if (count) {
			sql += " count(s.id) ";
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
	
	public SubscriberSqlBuilder createWhere(long jobId, String condition) {
		this.where = " WHERE "
				+ " s.job_id = :jobId ";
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
				sql = "s.subscriber_status = 0";
				break;

			case "underReview": // 検討中
				sql = "s.subscriber_status = 3";
				break;
				
			case "underFinished": // 成立決済待ち
				sql = "s.subscriber_status = 2 and s.settlement_status = 0";
				break;
				
			case "finished": // 成立完了
				sql = "s.subscriber_status = 2 and (s.settlement_status = 1 or s.settlement_status = 2)";
				break;
				
			case "failure": // 不成立
				sql = "s.subscriber_status = 4";
				break;
				
			case "candidateFlag":
				sql = "s.candidate_flag = 1";
				break;
			case "externalCheckFlg":
				sql = "cd.external_check_flg = 1";
				break;
			case "male":
				sql = "md.gender = 'male'";
				break;
			case "female":
				sql = "md.gender = 'female'";
				break;
			case "otherGenders":
				sql = "md.gender != 'female' AND md.gender != 'male' ";
				break;
				
			default:
				break;
		}	
		sql += " ";

		return sql;
	}
	
	
	
}