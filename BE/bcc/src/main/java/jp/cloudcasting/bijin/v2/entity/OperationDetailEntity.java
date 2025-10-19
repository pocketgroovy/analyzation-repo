package jp.cloudcasting.bijin.v2.entity;

import java.util.Date;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Table(name = "operation_detail", schema = "bijincloudcasting")
@Entity
public class OperationDetailEntity {

    @Id
    @Column(name = "id")
    private long id;

    @Column(name = "job_id")
    private long jobId;

    @Column(name = "cast_id")
    private long castId;

    @Column(name = "operation_start_datetime")
    private Date operationStartDatetime;

    @Column(name = "operation_end_datetime")
    private Date operationEndDatetime;

    @Column(name = "meeting_datetime")
    private Date meetingDatetime;
}
