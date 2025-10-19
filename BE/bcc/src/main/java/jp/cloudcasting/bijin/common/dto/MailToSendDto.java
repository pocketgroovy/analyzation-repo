package jp.cloudcasting.bijin.common.dto;

public class MailToSendDto {
    private String email;
    private String subject;
    private String message;
    private String attachFile;

    public MailToSendDto() {
    }

    public MailToSendDto(String email, String subject, String message, String attachFile) {
        this.email = email;
        this.subject = subject;
        this.message = message;
        this.attachFile = attachFile;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getAttachFile() {
        return attachFile;
    }

    public void setAttachFile(String attachFile) {
        this.attachFile = attachFile;
    }
}
