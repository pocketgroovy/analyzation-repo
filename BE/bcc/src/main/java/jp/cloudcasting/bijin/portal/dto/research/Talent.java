package jp.cloudcasting.bijin.portal.dto.research;

import java.util.Objects;
import java.util.Date;

import java.util.Calendar;
import java.text.SimpleDateFormat;

import jp.cloudcasting.bijin.portal.helper.CastHelper;

public class Talent {

    private int talent_id;
    private String name;
    private String category;
    private Date birthday;
    private int reference_price;
    private String instagram_id;
    private String twitter_id;
    private String blog_url;
    private String icon;
    private String instagram_icon;
    private String twitter_icon;

    public int getTalent_id() {
        return talent_id;
    }

    public void setTalent_id(int talent_id) {
        this.talent_id = talent_id;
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

    public String getTwitter_id() {
        return twitter_id;
    }

    public void setTwitter_id(String twitter_id) {
        this.twitter_id = twitter_id;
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

    public String toString() {
        String result = "[ talent_id ] " + this.talent_id + "\n";
        result += "[ name ] "  + this.name + "\n";
        result += "[ category ] " + this.category + "\n";
        result += "[ birthday ] " + this.birthday + "\n";
        result += "[ reference_price ] " + this.reference_price + "\n";
        result += "[ instagram_id ] " + this.instagram_id + "\n";
        result += "[ twitter_id ] " + this.twitter_id + "\n";
        result += "[ blog_url ] " + this.blog_url + "\n";
        result += "[ icon ]" + this.icon + "\n";
        result += "[ instagram_icon ]" + this.instagram_icon + "\n";
        result += "[ twitter_icon ]" + this.twitter_icon + "\n";

        return result;
    }

    public Integer getAge() {
        return CastHelper.getAgeFromDate(this.birthday);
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

    private boolean hasInstagramIcon() {
        boolean has = false;
        if (Objects.nonNull(this.instagram_icon) && !this.instagram_icon.isEmpty()) {
            has = true;
        }
        return has;
    }

    private boolean hasTwitterIcon() {
        boolean has = false;
        if (Objects.nonNull(this.twitter_icon) && !this.twitter_icon.isEmpty()) {
            has = true;
        }
        return has;
    }

    private boolean hasIcon() {
        boolean has = false;
        if (Objects.nonNull(this.icon) && !this.icon.isEmpty()) {
            has = true;
        }
        return has;
    }
}
