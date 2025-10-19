package jp.cloudcasting.bijin.portal.model.sns.post.draft.request;


public class SnsPostDraftSearchRequest {
    boolean offerId;
    boolean offerName;
    boolean clientName;
    boolean profileCode;
    boolean castName;
    String searchValue;
    String status;
    int pageNo;

    public SnsPostDraftSearchRequest(boolean offerId, boolean offerName, boolean clientName, boolean profileCode, boolean castName, String searchValue, String status, int pageNo) {
        this.offerId = offerId;
        this.offerName = offerName;
        this.clientName = clientName;
        this.profileCode = profileCode;
        this.castName = castName;
        this.searchValue = searchValue;
        this.status = status;
        this.pageNo = pageNo;
    }

    public SnsPostDraftSearchRequest() {
    }

    public boolean isOfferId() {
        return offerId;
    }

    public void setOfferId(boolean offerId) {
        this.offerId = offerId;
    }

    public boolean isOfferName() {
        return offerName;
    }

    public void setOfferName(boolean offerName) {
        this.offerName = offerName;
    }

    public boolean isClientName() {
        return clientName;
    }

    public void setClientName(boolean clientName) {
        this.clientName = clientName;
    }

    public boolean isProfileCode() {
        return profileCode;
    }

    public void setProfileCode(boolean profileCode) {
        this.profileCode = profileCode;
    }

    public boolean isCastName() {
        return castName;
    }

    public void setCastName(boolean castName) {
        this.castName = castName;
    }

    public String getSearchValue() {
        return searchValue;
    }

    public void setSearchValue(String searchValue) {
        this.searchValue = searchValue;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getPageNo() {
        return pageNo;
    }

    public void setPageNo(int pageNo) {
        this.pageNo = pageNo;
    }
}
