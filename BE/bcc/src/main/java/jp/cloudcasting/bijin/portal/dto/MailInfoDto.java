package jp.cloudcasting.bijin.portal.dto;

public class MailInfoDto {
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getJobName() {
        return jobName;
    }

    public void setJobName(String jobName) {
        this.jobName = jobName;
    }

    private Long id;
    private String name;
    private String email;
    private String jobName;

    public MailInfoDto(Long id, String name, String email,String jobName) {
       this.id = id;
       this.name = name;
       this.jobName = jobName;
       this.email = email;
    }
}
