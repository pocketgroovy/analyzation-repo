package jp.cloudcasting.bijin.v2.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CheckJobCancelDto {

    private boolean isJobCancel;
    private List<CastMessageCancelDto> castMessageCancel;
}
