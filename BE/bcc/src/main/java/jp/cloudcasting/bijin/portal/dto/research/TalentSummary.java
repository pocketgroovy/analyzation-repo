package jp.cloudcasting.bijin.portal.dto.research;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Objects;

import jp.cloudcasting.bijin.portal.helper.CastHelper;

public class TalentSummary {

    private int talent_id;
    private String uuid;
    private String name;
    private String category;
    private Date birthday;
    private int reference_price;
    private String instagram_id;
    private Integer instagram_follower;
    private String twitter_id;
    private Integer twitter_follower;
    private int media_count;
    private String blog_url;
    private String icon;
    private String instagram_icon;
    private String twitter_icon;
    private Date created_at;
    private Date updated_at;

    public int getTalent_id() {
        return talent_id;
    }

    public void setTalent_id(int talent_id) {
        this.talent_id = talent_id;
    }

    public String getUuid() {
        return uuid;
    }

    public void setUuid(String uuid) {
        this.uuid = uuid;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Date getBirthday() {
        return birthday;
    }

    public void setBirthday(Date birthday) {
        this.birthday = birthday;
    }

    public int getReference_price() {
        return reference_price;
    }

    public void setReference_price(int reference_price) {
        this.reference_price = reference_price;
    }

    public String getInstagram_id() {
        return instagram_id;
    }

    public void setInstagram_id(String instagram_id) {
        this.instagram_id = instagram_id;
    }

    public Integer getInstagram_follower() {
        return instagram_follower;
    }

    public void setInstagram_follower(Integer instagram_follower) {
        this.instagram_follower = instagram_follower;
    }

    public String getTwitter_id() {
        return twitter_id;
    }

    public void setTwitter_id(String twitter_id) {
        this.twitter_id = twitter_id;
    }

    public Integer getTwitter_follower() {
        return twitter_follower;
    }

    public void setTwitter_follower(Integer twitter_follower) {
        this.twitter_follower = twitter_follower;
    }

    public int getMedia_count() {
        return media_count;
    }

    public void setMedia_count(int media_count) {
        this.media_count = media_count;
    }

    public String getBlog_url() {
        return blog_url;
    }

    public void setBlog_url(String blog_url) {
        this.blog_url = blog_url;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public String getInstagram_icon() {
        return instagram_icon;
    }

    public void setInstagram_icon(String instagram_icon) {
        this.instagram_icon = instagram_icon;
    }

    public String getTwitter_icon() {
        return twitter_icon;
    }

    public void setTwitter_icon(String twitter_icon) {
        this.twitter_icon = twitter_icon;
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

    public String toString() {
        String result = "[ talent_id ] " + this.talent_id + "\n";
        result += "[ name ] "  + this.name + "\n";
        result += "[ instagram_id ] " + this.instagram_id + "\n";
        result += "[ twitter_id ] " + this.twitter_id + "\n";
        result += "[ blog_url ] " + this.blog_url + "\n";

        return result;
    }

    /**
     * 年齢計算
     * @return
     */
    public Integer getAge() {
        Integer age = CastHelper.getAgeFromDate(this.birthday);
        return age;
    }

    public boolean hasSnsIcon() {

        boolean hasIcon = false;

        if (this.hasInstagramIcon()) {
            hasIcon = true;
        } else if (this.hasTwitterIcon()) {
            hasIcon = true;
        } else if (this.hasIcon()) {
            hasIcon = true;
        }

        return hasIcon;
    }

    public String getSnsIcon() {

        if (this.hasInstagramIcon()) {
            return this.instagram_icon;
        } else if (this.hasTwitterIcon()) {
            return this.twitter_icon;
        } else if (this.hasIcon()) {
            return this.icon;
        } else {
            return "default";
        }
    }

    public boolean hasInstagramIcon() {
        boolean has = false;
        if (Objects.nonNull(this.instagram_icon) && !this.instagram_icon.isEmpty()) {
            has = true;
        }
        return has;
    }

    public boolean hasTwitterIcon() {
        boolean has = false;
        if (Objects.nonNull(this.twitter_icon) && !this.twitter_icon.isEmpty()) {
            has = true;
        }
        return has;
    }

    public boolean hasIcon() {
        boolean has = false;
        if (Objects.nonNull(this.icon) && !this.icon.isEmpty()) {
            has = true;
        }
        return has;
    }
}
