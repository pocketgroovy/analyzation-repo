package jp.cloudcasting.bijin.portal.model.sns.post.insight.mapper;

import jp.cloudcasting.bijin.common.entity.SnsPostInsight;
import jp.cloudcasting.bijin.common.repository.sns.post.insight.SnsPostInsightRepository;
import jp.cloudcasting.bijin.portal.model.sns.post.insight.request.RegistrationSnsPostInsightForm;
import jp.cloudcasting.bijin.portal.service.FileService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@Component
public class SnsPostInsightMapper {

    @Autowired
    FileService fileService;

    @Value("${aws.s3.bucket-name}")
    private String awsBucketName;

    @Autowired
    SnsPostInsightRepository snsPostInsightRepository;

    public SnsPostInsight createInsight(RegistrationSnsPostInsightForm registrationForm) {

        SnsPostInsight insight = new SnsPostInsight();
        insight.setReportId(registrationForm.getReportId());
        insight.setJobId(registrationForm.getJobId());
        insight.setModelId(registrationForm.getModelId());
        insight.setCreatedAt(LocalDateTime.now());
        insight = snsPostInsightRepository.save(insight);
        mergeData(insight,registrationForm);

        return insight;
    }

    public void
    mergeData(SnsPostInsight insight, RegistrationSnsPostInsightForm registrationForm) {

        if (registrationForm.getImageInsightList() == null) {
            registrationForm.setImageInsightList(Collections.emptyList());
        }
        long timeStamp = new Date().getTime();

        List<MultipartFile> images = registrationForm.getImageInsightList();

        int imageSize = 0;
        if (Objects.nonNull(images) || images.size() > 0) {
            imageSize = images.size();
        }

        int updateSize = registrationForm.getIsUpdate().size() > 5 ? 5 : registrationForm.getIsUpdate().size();

        for (int i = 0; i < updateSize; i++) {
            if (Objects.nonNull(registrationForm.getIsUpdate().get(i)) && StringUtils.isNoneBlank(registrationForm.getIsUpdate().get(i))) {
                if (imageSize > i) {
                    String fileExtention = fileService.getFileExtension(images.get(i));
                    fileExtention = StringUtils.isNoneBlank(fileExtention) ? fileExtention : registrationForm.getIsUpdate().get(i);
                    insight.setImage(i + 1, String.format("img%s.%s", i + "" + timeStamp, fileExtention));
                    fileService.uploadFileToS3(awsBucketName, images.get(i), "postinsignt/" + insight.getId() + "/" + String.format("img%s.%s", i + "" + timeStamp, fileExtention));
                } else {
                    insight.setImage(i + 1, null);
                    fileService.deleteFileInS3(awsBucketName, "uploaded/postinsignt/" + insight.getId() + "/" + insight.getImage(i + 1));
                }
            }

        }
    }
}
