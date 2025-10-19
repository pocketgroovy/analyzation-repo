package jp.cloudcasting.bijin.portal.model.sns.post.draft.request.response.form;

import java.sql.Timestamp;

public class AdminDraftResponseForm {
    private int draftId;
    private String editRequest;
    private int status;
    private Timestamp requestStartTime;
    private Timestamp requestEndTime;

    public AdminDraftResponseForm(int draftId, String editRequest, int status, Timestamp requestStartTime, Timestamp requestEndTime) {
        this.draftId = draftId;
        this.editRequest = editRequest;
        this.status = status;
        this.requestStartTime = requestStartTime;
        this.requestEndTime = requestEndTime;
    }

    public AdminDraftResponseForm() {
    }

    public int getDraftId() {
        return draftId;
    }

    public void setDraftId(int draftId) {
        this.draftId = draftId;
    }

    public String getEditRequest() {
        return editRequest;
    }

    public void setEditRequest(String editRequest) {
        this.editRequest = editRequest;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public Timestamp getRequestStartTime() {
        return requestStartTime;
    }

    public void setRequestStartTime(Timestamp requestStartTime) {
        this.requestStartTime = requestStartTime;
    }

    public Timestamp getRequestEndTime() {
        return requestEndTime;
    }

    public void setRequestEndTime(Timestamp requestEndTime) {
        this.requestEndTime = requestEndTime;
    }
}
