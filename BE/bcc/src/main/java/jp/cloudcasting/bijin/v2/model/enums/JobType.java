package jp.cloudcasting.bijin.v2.model.enums;

import lombok.Getter;

/**
 * job.job_type column
 */
@Getter
public enum JobType {
    JOB(0),
    OFFER(1);

    private final byte value;

    JobType(Integer value) {
        this.value = value.byteValue();
    }
}
