package jp.cloudcasting.bijin.portal.service.enterprise;

import jp.cloudcasting.bijin.common.entity.*;
import jp.cloudcasting.bijin.common.exception.BCCBadRequestException;
import jp.cloudcasting.bijin.common.exception.BCCEntityConflictException;
import jp.cloudcasting.bijin.common.exception.BCCEntityNotFoundException;
import jp.cloudcasting.bijin.common.repository.*;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.dto.JobDto;
import jp.cloudcasting.bijin.common.repository.ModelRepository;
import jp.cloudcasting.bijin.portal.form.CastRecommendForm;
import jp.cloudcasting.bijin.portal.form.CreateJobRecommendForm;
import jp.cloudcasting.bijin.portal.form.CreateOfferRecommendForm;
import jp.cloudcasting.bijin.portal.service.DatabaseService;
import jp.cloudcasting.bijin.portal.service.FileService;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Date;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


@Service
public class EnterpriseCastRecommendService {

    @Autowired
    ModelRecommendReponsitory modelRecommendReponsitory;

    @Autowired
    CastRecommendRepository castRecommendRepository;

    @Autowired
    JobRepository jobRepository;

    @Autowired
    ModelRepository modelRepository;
    @Autowired
    JobSimpleRepository jobSimpleRepository;

    @Autowired
    OfferItemRepository offerItemRepository;

    @Autowired
    OfferCreateRepository offerCreateRepository;

    @Autowired
    DatabaseService databaseService;

    @Autowired
    FileService fileService;

    public Job getJob(final long id) {
        Job job = jobRepository.findById(id).orElse(null);
        if (job == null) throw new BCCEntityNotFoundException("ジョブが見つかりません. id : " + id);
        return job;
    }

    private static final Logger LOGGER = LoggerFactory.getLogger(EnterpriseCastRecommendService.class);

    public boolean validateModel(String agencyCode, long modelId) {
        BigInteger modelIdBigInteger = BigInteger.valueOf(modelId);
        List<BigInteger> ids = modelRecommendReponsitory.getAllUserbyAgencyCode(agencyCode);
        for (BigInteger x : ids) {
            if (x.compareTo(modelIdBigInteger) == 0)
                return true;
        }
        return false;
    }

    public void validateCastRecommend(CastRecommendForm castRecommendForm) {

        if (!isApprovalJob(castRecommendForm.getJobId())) {
            throw new BCCEntityConflictException("ジョブは認証られていません");
        }

        if (isduplicateData(castRecommendForm.getJobId(), castRecommendForm.getModelId())) {
            throw new BCCEntityConflictException("キャストは提案されました");
        }

        if (isEmptyFields(castRecommendForm)) {
            throw new BCCBadRequestException("データが十分ではありません");
        }

        LocalDate dateNow = LocalDate.now();

        if (Objects.nonNull(castRecommendForm.getContractStartTime()) &&
                Objects.nonNull(castRecommendForm.getContractEndTime()) &&
                (isStartDateAfterEndDate(convertLocalDateToDate(dateNow), castRecommendForm.getContractStartTime()) ||
                        isStartDateAfterEndDate(castRecommendForm.getContractStartTime(), castRecommendForm.getContractEndTime()))) {
            throw new BCCBadRequestException("契約開始日は今日の前で、契約終了日を超えない");
        } else if (Objects.isNull(castRecommendForm.getContractStartTime()) &&
                Objects.nonNull(castRecommendForm.getContractEndTime()) &&
                (isStartDateAfterEndDate(convertLocalDateToDate(dateNow), castRecommendForm.getContractEndTime()))) {
            throw new BCCBadRequestException("契約終了日は今日の前");
        } else if (Objects.nonNull(castRecommendForm.getContractStartTime()) &&
                Objects.isNull(castRecommendForm.getContractEndTime()) &&
                (isStartDateAfterEndDate(convertLocalDateToDate(dateNow), castRecommendForm.getContractStartTime()))) {
            throw new BCCBadRequestException("契約開始日は今日の前");
        }


        if ((Objects.nonNull(castRecommendForm.getWorkStartTime()) &&
                Objects.nonNull(castRecommendForm.getWorkEndTime())) &&
                (isStartDateAfterEndDate(convertLocalDateToDate(dateNow), castRecommendForm.getWorkStartTime()) ||
                        isStartDateAfterEndDate(castRecommendForm.getWorkStartTime(), castRecommendForm.getWorkEndTime()))) {
            throw new BCCBadRequestException("稼動開始日は今日の前で、契約終了日を超えない");
        } else if (Objects.isNull(castRecommendForm.getWorkStartTime()) &&
                Objects.nonNull(castRecommendForm.getWorkEndTime()) &&
                (isStartDateAfterEndDate(convertLocalDateToDate(dateNow), castRecommendForm.getWorkEndTime()))) {
            throw new BCCBadRequestException("稼動終了日は今日の前");
        } else if (Objects.nonNull(castRecommendForm.getWorkStartTime()) &&
                Objects.isNull(castRecommendForm.getWorkEndTime()) &&
                (isStartDateAfterEndDate(convertLocalDateToDate(dateNow), castRecommendForm.getWorkStartTime()))) {
            throw new BCCBadRequestException("稼動開始日は今日の前");
        }

        List<String> videoTypes = new ArrayList<>();
        videoTypes.add("mp4");
        videoTypes.add("mov");
        List<String> imageTypes = new ArrayList<>();
        imageTypes.add("jpg");
        imageTypes.add("png");
        imageTypes.add("gif");
        if (isNotInTypes(castRecommendForm.getVideo(), videoTypes)) {
            throw new BCCBadRequestException("動画の拡張子が正しくありません ");
        }
        if (isNotInTypes(castRecommendForm.getImage1(), imageTypes)) {
            throw new BCCBadRequestException("画像1の拡張子が正しくありません ");
        }
        if (isNotInTypes(castRecommendForm.getImage2(), imageTypes)) {
            throw new BCCBadRequestException("画像2の拡張子が正しくありません ");
        }

    }

    private boolean isEmptyFields(CastRecommendForm castRecommendForm) {

        if (castRecommendForm.getWageProposal() == null &&
                castRecommendForm.getContractEndTime() == null &&
                castRecommendForm.getContractStartTime() == null &&
                castRecommendForm.getWorkStartTime() == null &&
                castRecommendForm.getWorkEndTime() == null && (
                castRecommendForm.getOthers() == null ||
                        (Objects.nonNull(castRecommendForm.getOthers()) &&
                                castRecommendForm.getOthers().trim().isEmpty()))) {
            return true;
        }

        Job job = getJob(castRecommendForm.getJobId());
        if (Objects.isNull(job)) {
            throw new BCCEntityNotFoundException("ジョブは見つかりません");
        }

        if (checkEmptyQuestion(job.getFreeQuestion1(), castRecommendForm.getAnswer1()) ||
                checkEmptyQuestion(job.getFreeQuestion2(), castRecommendForm.getAnswer2()) ||
                checkEmptyQuestion(job.getFreeQuestion3(), castRecommendForm.getAnswer3()) ||
                checkEmptyQuestion(job.getFreeQuestion4(), castRecommendForm.getAnswer4()) ||
                checkEmptyQuestion(job.getFreeQuestion5(), castRecommendForm.getAnswer5()) ||
                checkEmptyComment(castRecommendForm.getWorkStartTime(), castRecommendForm.getWorkTimeComment()) ||
                checkEmptyComment(castRecommendForm.getWorkEndTime(), castRecommendForm.getWorkTimeComment()) ||
                checkEmptyComment(castRecommendForm.getContractStartTime(), castRecommendForm.getContractPeriodComment()) ||
                checkEmptyComment(castRecommendForm.getContractEndTime(), castRecommendForm.getContractPeriodComment()) ||
                checkEmptyComment(castRecommendForm.getWageProposal(), castRecommendForm.getWageProposalComment()) ||
                checkNullVideo(job.getMovieCaption(), castRecommendForm.getVideo(), castRecommendForm.getVideoUrl()) ||
                checkNullPicture(job.getPicture1Caption(), castRecommendForm.getImage1()) ||
                checkNullPicture(job.getPicture2Caption(), castRecommendForm.getImage2())) {
            return true;
        }
        castRecommendForm.setContractPeriodComment(resetCommentDate(castRecommendForm.getContractStartTime()
                , castRecommendForm.getContractEndTime()
                , castRecommendForm.getContractPeriodComment()));

        castRecommendForm.setWorkTimeComment(resetCommentDate(castRecommendForm.getWorkStartTime()
                , castRecommendForm.getWorkEndTime()
                , castRecommendForm.getWorkTimeComment()));

        castRecommendForm.setWageProposalComment(castRecommendForm.getWageProposal() == null ? null : castRecommendForm.getWageProposalComment());
        castRecommendForm.setAnswer1(resetDataAnswer(job.getFreeQuestion1(), castRecommendForm.getAnswer1()));
        castRecommendForm.setAnswer2(resetDataAnswer(job.getFreeQuestion2(), castRecommendForm.getAnswer2()));
        castRecommendForm.setAnswer3(resetDataAnswer(job.getFreeQuestion3(), castRecommendForm.getAnswer3()));
        castRecommendForm.setAnswer4(resetDataAnswer(job.getFreeQuestion4(), castRecommendForm.getAnswer4()));
        castRecommendForm.setAnswer5(resetDataAnswer(job.getFreeQuestion5(), castRecommendForm.getAnswer5()));

        castRecommendForm.setImage1(resetDataPicture(job.getPicture1Caption(), castRecommendForm.getImage1()));
        castRecommendForm.setImage2(resetDataPicture(job.getPicture2Caption(), castRecommendForm.getImage2()));
        castRecommendForm.setVideo(resetDataPicture(job.getMovieCaption(), castRecommendForm.getVideo()));


        return false;
    }

    private String resetCommentDate(Date date1, Date date2, String comment) {
        return Objects.isNull(date1) && Objects.isNull(date2) ? null : comment;
    }

    private String resetDataAnswer(String condition, String data) {
        return condition == null || condition.trim().isEmpty() ? null : data;
    }

    private MultipartFile resetDataPicture(String caption, MultipartFile picture) {
        return Objects.isNull(caption) || caption.trim().isEmpty() ? null : picture;
    }

    private void dateInsideJob(CastRecommendForm castRecommendForm) {
        Job job = getJob(castRecommendForm.getJobId());
        OfferItem offerItem = offerItemRepository.findOneByJobId(castRecommendForm.getJobId());
        if (Objects.nonNull(castRecommendForm.getWorkStartTime()) && Objects.nonNull(job.getWorkStartDatetime())) {
            if (isStartDateAfterEndDate(job.getWorkStartDatetime(), castRecommendForm.getWorkStartTime())) {
                throw new BCCBadRequestException("稼働開始日はジョブ期間内ではありません");
            }
        }

        if (Objects.nonNull(castRecommendForm.getWorkEndTime()) && Objects.nonNull(job.getWorkEndDatetime())) {
            if (isStartDateAfterEndDate(castRecommendForm.getWorkEndTime(), job.getWorkEndDatetime())) {
                throw new BCCBadRequestException("稼働終了日はジョブ期間内ではありません");
            }
        }

        if (Objects.nonNull(castRecommendForm.getContractStartTime()) && Objects.nonNull(offerItem.getImageUsageStart())) {
            if (isStartDateAfterEndDate(offerItem.getImageUsageStart(), castRecommendForm.getContractStartTime())) {
                throw new BCCBadRequestException("契約開始日はジョブ期間内ではありません");
            }
        }

        if (Objects.nonNull(castRecommendForm.getContractEndTime()) && Objects.nonNull(offerItem.getImageUsageEnd())) {
            if (isStartDateAfterEndDate(castRecommendForm.getContractEndTime(), offerItem.getImageUsageEnd())) {
                throw new BCCBadRequestException("契約終了日はジョブ期間内ではありません");
            }
        }

    }

    private Date convertLocalDateToDate(LocalDate localDate) {
        return Date.from(localDate.atStartOfDay()
                .atZone(ZoneId.systemDefault())
                .toInstant());
    }

    private boolean isStartDateAfterEndDate(Date date1, Date date2) {
        if (date1.after(date2))
            return true;
        return false;
    }


    private boolean checkEmptyComment(Object o, String comment) {
        return (Objects.nonNull(o) && (comment == null || comment.trim().isEmpty()));
    }

    private boolean checkEmptyQuestion(String o, String comment) {
        return (Objects.nonNull(o) && !o.trim().isEmpty() && (comment == null || comment.trim().isEmpty()));
    }

    private boolean checkNullPicture(String caption, MultipartFile picture) {
        return (Objects.nonNull(caption) && !caption.trim().isEmpty() && (Objects.isNull(picture) || picture.isEmpty()));
    }

    private boolean checkNullVideo(String caption, MultipartFile picture, String videoUrl) {
        if (Objects.nonNull(caption) && !caption.trim().isEmpty()) {
            if ((Objects.isNull(picture) || picture.isEmpty()) && Objects.isNull(videoUrl)) {
                return true;
            } else {
                return false;
            }
        }
        return (Objects.nonNull(caption) && !caption.trim().isEmpty() && (Objects.isNull(picture) || picture.isEmpty()));
    }

    private boolean isduplicateData(long jobId, long modelId) {
        return castRecommendRepository.checkExist(jobId, modelId) == BigInteger.ONE;

    }

    public void saveCastRecommed(CastRecommendForm castRecommendForm, String picture1, String picture2, String movie) {


        CastRecommend castRecommend = new CastRecommend();
        castRecommend.setJobId(castRecommendForm.getJobId());
        castRecommend.setModelId(castRecommendForm.getModelId());
        castRecommend.setWorkStartTime(castRecommendForm.getWorkStartTime());
        castRecommend.setWorkEndTime(castRecommendForm.getWorkEndTime());
        castRecommend.setWorkTimeComment(castRecommendForm.getWorkTimeComment());
        castRecommend.setContractStartTime(castRecommendForm.getContractStartTime());
        castRecommend.setContractEndTime(castRecommendForm.getContractEndTime());
        castRecommend.setContractPeriodComment(castRecommendForm.getContractPeriodComment());
        castRecommend.setWageProposal(castRecommendForm.getWageProposal());
        castRecommend.setWageProposalComment(castRecommendForm.getWageProposalComment());
        castRecommend.setOthers(castRecommendForm.getOthers());
        castRecommend.setAnswer1(castRecommendForm.getAnswer1());
        castRecommend.setAnswer2(castRecommendForm.getAnswer2());
        castRecommend.setAnswer3(castRecommendForm.getAnswer3());
        castRecommend.setAnswer4(castRecommendForm.getAnswer4());
        castRecommend.setAnswer5(castRecommendForm.getAnswer5());
        castRecommend.setImage1(picture1);
        castRecommend.setImage2(picture2);
        castRecommend.setVideo(movie);
        castRecommend.setSeenFlag(0);
        castRecommend.setMyAppeal(castRecommendForm.getMyAppeal());
        castRecommend.setCreateDate(new Timestamp(System.currentTimeMillis()));
        castRecommend.setVideoUrl(castRecommendForm.getVideoUrl());
        castRecommendRepository.save(castRecommend);
    }

    private boolean isApprovalJob(long jobId) {
        Job job = getJob(jobId);
        return job.getApprovalStatus() == 2;
    }

    private boolean isNotInTypes(MultipartFile file, List<String> fileTypes) {
        if (Objects.isNull(file)) {
            return false;
        }
        String fileType = FileService.getFileExtension(file);
        if (fileTypes.contains(fileType)) {
            return false;
        }
        return true;
    }

    /**
     * GET キャスト提案
     */
    public CastRecommend getCastRecommend(long jobId, long modelId) {
        return castRecommendRepository.findbyJobIdAndModelId(jobId, modelId);
    }

    /*
     * クライアント: 過去オファーコピー
     */
    public JobDto createOfferRecommend(long jobId, long modelId, final Long accountId, boolean isChangeStatus) throws IOException {

        JobSimple entity = jobSimpleRepository.findById(jobId).orElse(null);

        if (entity == null) throw new BCCEntityNotFoundException("ジョブは見つかりません. id : " + jobId);

        CreateJobRecommendForm form = new CreateJobRecommendForm(entity);
        CastRecommend castRecommend = castRecommendRepository.findbyJobIdAndModelId(jobId, modelId);

        if (castRecommend == null) {
            throw new BCCEntityNotFoundException("提案が見つかりません");
        }

        form.setJobType((byte) 1);
        form.setClientId(accountId);
        if (castRecommend.getWorkStartTime() != null)
            form.setWorkStartDatetime(castRecommend.getWorkStartTime());
        if (castRecommend.getWorkEndTime() != null)
            form.setWorkEndDatetime(castRecommend.getWorkEndTime());
        if (castRecommend.getWageProposal() != null)
            form.setAppearanceFee(castRecommend.getWageProposal());
        List<Long> castIds = new ArrayList<>();
        castIds.add(modelId);
        form.setCastIds(castIds);

        JobDto jobDto = form.saveEntity(jobSimpleRepository, accountId);

        if (entity.getMainImg() != null && entity.getMainImg() != "") {
            String copySourcePath = "uploaded/job/" + entity.getId() + "/" + entity.getMainImg();
            String copyTargetPath = "uploaded/job/" + jobDto.getId() + "/" + entity.getMainImg();
            fileService.copyFileSameBucket(copySourcePath, copyTargetPath);
        }

        OfferItem item = offerItemRepository.findOneByJobId(jobId);
        OfferItem offerItem = new OfferItem(
                jobDto.getId(),
                getJob(jobDto.getId()),
                form.getCopyrightedMatterialLimit(),
                form.getImageUsageNoLimit(),
                castRecommend.getContractStartTime() != null ? castRecommend.getContractStartTime() : item.getImageUsageStart(),
                castRecommend.getContractEndTime() != null ? castRecommend.getContractEndTime() : item.getImageUsageEnd(),
                form.getSnsUsage(),
                form.getSnsUrl(),
                form.getSnsPostCount(),
                form.getSnsPostCondition(),
                form.getSnsPostConditionDetail(),
                form.getAcceptsSuggestions(),
                form.getContentionScope(),
                form.getCompetitiveExclusionLimit(),
                null,
                null,
                null,
                form.getInformationPlace(),
                form.getCopyrightedMatterialPlaceDetail(),
                null
        );
        offerItemRepository.save(offerItem);

        //指定オファー
        // 条件：案件種別=指定 and モデル指定 の場合
        if (modelId != 0) {
            // オファー毎にofferテーブルに追加
            OfferCreate offerCreate = new OfferCreate(
                    form.getJobName(),
                    accountId,
                    modelId,
                    (byte) 0,
                    null,
                    null,
                    form.getUrl(),
                    form.getWorkPlace(),
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    form.getAcceptsSuggestions(),
                    form.getRecruitmentNotes(),
                    form.getNotes(),
                    new Date(),
                    jobDto.getId(),
                    (byte) 0,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    castRecommend.getId()
            );
            offerCreate = offerCreateRepository.save(offerCreate);
        }

        if (isChangeStatus) {
            castRecommendRepository.updateStatus(jobId, modelId);
        }
        return jobDto;
    }

    public Long getJobId(Long recommendId) {
        return jobSimpleRepository.findJobIdByRecommendId(recommendId);
    }

    public Long getRecommendId(long jobId, long modelId) {
        return castRecommendRepository.findRecommendIdByJobIdAndModelId(jobId, modelId);
    }
}
