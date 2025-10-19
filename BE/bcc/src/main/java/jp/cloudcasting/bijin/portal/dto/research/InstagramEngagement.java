package jp.cloudcasting.bijin.portal.dto.research;

import java.util.Date;

public class InstagramEngagement {

    private int talent_id;
    private String instagram_id;
    private int comment_count;
    private int like_count;
    private double engagement_ratio;
    private Date target_date;
    private Date created_at;
    private Date updated_at;

    public int getTalent_id() {
        return talent_id;
    }

    public void setTalent_id(int talent_id) {
        this.talent_id = talent_id;
    }

    public String getInstagram_id() {
        return instagram_id;
    }

    public void setInstagram_id(String instagram_id) {
        this.instagram_id = instagram_id;
    }

    public int getComment_count() {
        return comment_count;
    }

    public void setComment_count(int comment_count) {
        this.comment_count = comment_count;
    }

    public int getLike_count() {
        return like_count;
    }

    public void setLike_count(int like_count) {
        this.like_count = like_count;
    }

    public double getEngagement_ratio() {
        return engagement_ratio;
    }

    public void setEngagement_ratio(double engagement_ratio) {
        this.engagement_ratio = engagement_ratio;
    }

    public Date getTarget_date() {
        return target_date;
    }

    public void setTarget_date(Date target_date) {
        this.target_date = target_date;
    }

    public Date getCreated_at() {
        return created_at;
    }

    public void setCreated_at(Date created_at) {
        this.created_at = created_at;
    }

    public Date getUpdated_at() {
        return updated_at;
    }

    public void setUpdated_at(Date updated_at) {
        this.updated_at = updated_at;
    }
}
