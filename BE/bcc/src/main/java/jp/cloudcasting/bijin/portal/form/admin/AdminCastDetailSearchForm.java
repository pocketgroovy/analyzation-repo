package jp.cloudcasting.bijin.portal.form.admin;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AdminCastDetailSearchForm {
    private boolean profileCode;
    private boolean modelName;
    private boolean orderId;
    private boolean jobId;
    private boolean jobName;
    private boolean firstName;
    private boolean lastName;
    private String searchValue;
    private byte searchDateType;
    private String startDate;
    private String endDate;
    private Integer startAmount;
    private Integer endAmount;

    public boolean getProfileCode() {
        return profileCode;
    }

    public void setProfileCode(boolean profileCode) {
        this.profileCode = profileCode;
    }

    public boolean getModelName() {
        return modelName;
    }

    public void setModelName(boolean modelName) {
        this.modelName = modelName;
    }

    public boolean getOrderId() {
        return orderId;
    }

    public void setOrderId(boolean orderId) {
        this.orderId = orderId;
    }

    public boolean getJobId() {
        return jobId;
    }

    public void setJobId(boolean jobId) {
        this.jobId = jobId;
    }

    public boolean getJobName() {
        return jobName;
    }

    public void setJobName(boolean jobName) {
        this.jobName = jobName;
    }

    public boolean getFirstName() {
        return firstName;
    }

    public void setFirstName(boolean firstName) {
        this.firstName = firstName;
    }

    public boolean getLastName() {
        return lastName;
    }

    public void setLastName(boolean lastName) {
        this.lastName = lastName;
    }

    public String getSearchValue() {
        return searchValue;
    }

    public void setSearchValue(String searchValue) {
        this.searchValue = searchValue;
    }

    public byte getSearchDateType() {
        return searchDateType;
    }

    public void setSearchDateType(byte searchDateType) {
        this.searchDateType = searchDateType;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }

    public Integer getStartAmount() {
        return startAmount;
    }

    public void setStartAmount(Integer startAmount) {
        this.startAmount = startAmount;
    }

    public Integer getEndAmount() {
        return endAmount;
    }

    public void setEndAmount(Integer endAmount) {
        this.endAmount = endAmount;
    }
}
