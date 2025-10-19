package jp.cloudcasting.bijin.portal.model.sns.post.draft.request;

import jp.cloudcasting.bijin.common.exception.BCCException;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;
import org.hibernate.validator.constraints.URL;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Objects;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RegistrationSnsPostDraftForm {

    @NotNull(message = "draft ID not null.")
    private Long snsPostDraftId;

    private String caption;

    private String note;

    @URL(message = "videoUrl is not a valid URL.")
    private String videoUrl;

    private MultipartFile videoFile;

    private List<MultipartFile> imageList;

    @Length(max = 10, min = 10, message = "The length of the isUpdate list must be exactly 10 elements.")
    private List<Boolean> isUpdate;

    public void validateForm() {

        if (Objects.isNull(this.videoUrl) &&
                Objects.isNull(this.videoFile) &&
                Objects.isNull(this.caption) &&
                Objects.isNull(this.imageList)) {
            throw new BCCException("Form not have information");
        }

        if (Objects.nonNull(this.videoUrl) && Objects.nonNull(this.videoFile)) {
            throw new BCCException("Video URL and Video name cannot both have values");
        }

        if (Objects.nonNull(this.imageList)) {
            if (this.imageList.size() > 10) {
                throw new BCCException("Image list length should not exceed 10");
            }
            for (MultipartFile file : this.imageList) {
                if (Objects.isNull(file) || file.isEmpty()) {
                    throw new BCCException("List of images should not contain null or empty");
                }

                String fileName = file.getOriginalFilename();
                String fileExtension = fileName.substring(fileName.lastIndexOf(".") + 1);
                if (!fileExtension.equals("jpg") && !fileExtension.equals("png")) {
                    throw new BCCException("The image format is not correct");
                }
            }
        }

        if (Objects.nonNull(this.videoFile) && this.videoFile.getSize() > 52428800) {
            throw new BCCException("Video size should not be larger than 50MB");
        }
    }
}
