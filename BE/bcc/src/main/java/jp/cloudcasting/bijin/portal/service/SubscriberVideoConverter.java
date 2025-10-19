package jp.cloudcasting.bijin.portal.service;

import jp.cloudcasting.bijin.common.repository.SubscriberRepository;
import jp.cloudcasting.bijin.portal.form.CreateSubscriberForm;
import jp.cloudcasting.bijin.portal.service.enterprise.EnterpriseDatabaseService;
import org.apache.commons.io.FilenameUtils;
import org.bytedeco.ffmpeg.global.avcodec;
import org.bytedeco.javacv.FFmpegFrameGrabber;
import org.bytedeco.javacv.FFmpegFrameRecorder;
import org.bytedeco.javacv.Frame;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;

import javax.mail.MessagingException;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.InputStream;

public class SubscriberVideoConverter extends Thread {

    private static final Logger LOGGER = LoggerFactory.getLogger(SubscriberVideoConverter.class);
    private static final String BASE_PATH = System.getProperty("user.dir") + "/src/main/resources/static/uploaded/";
    private String threadName;
    private String filePath;
    private Long subscriberId;
    private int castFeeRatio;
    private Boolean inProduction;
    private CreateSubscriberForm subscriber;
    private String bucketName;
    private FileService fileService;

    @Autowired
    MailerService mailerService;

    @Autowired
    MailMessageService mailMessageService;

    @Autowired
    SubscriberRepository subscriberRepository;

    @Autowired
    EnterpriseDatabaseService enterpriseDatabaseService;

    @Autowired
    DatabaseService databaseService;

    public SubscriberVideoConverter(String threadName, String filePath, CreateSubscriberForm subscriber, long subscriberId, int castFeeRatio, boolean inProduction, String bucketName, FileService fileService) {
        this.threadName = threadName;
        this.filePath = filePath;
        this.subscriber = subscriber;
        this.subscriberId = subscriberId;
        this.castFeeRatio = castFeeRatio;
        this.inProduction = inProduction;
        this.bucketName = bucketName;
        this.fileService = fileService;
        LOGGER.info("CREATE THREAD " + threadName);
    }

    @Override
    public void run() {
        LOGGER.info("STARTING THREAD " + threadName);
        byte[] contentByte = fileService.getFileFromS3InByteArray(bucketName, "uploaded/" + filePath);
        InputStream inputStream = new ByteArrayInputStream(contentByte);

        FFmpegFrameGrabber frameGrabber = new FFmpegFrameGrabber(inputStream);
        String fileName;
        Frame captured_frame;
        FFmpegFrameRecorder recorder;

        try {
            frameGrabber.start();

            // Case video not in codec h265
            if (frameGrabber.getVideoCodec() != avcodec.AV_CODEC_ID_H265) {
                frameGrabber.stop();
                return;
            }

            fileService.createPathIfNonExistent(BASE_PATH + filePath);
            fileName = FilenameUtils.removeExtension(BASE_PATH + filePath) + "_h264.mp4";
            recorder = new FFmpegFrameRecorder(fileName, frameGrabber.getImageWidth(), frameGrabber.getImageHeight(), frameGrabber.getAudioChannels());
            recorder.setVideoCodec(avcodec.AV_CODEC_ID_H264);
            recorder.setFormat("mp4");
            recorder.setFrameRate(frameGrabber.getFrameRate());
            recorder.setSampleRate(frameGrabber.getSampleRate());
            recorder.setVideoBitrate(frameGrabber.getVideoBitrate());
            if (!StringUtils.isEmpty(frameGrabber.getVideoMetadata("rotate"))) {
                recorder.setVideoMetadata("rotate", frameGrabber.getVideoMetadata("rotate"));
            }
            recorder.start();

            while ((captured_frame = frameGrabber.grabFrame()) != null) {
                try {
                    recorder.setTimestamp(frameGrabber.getTimestamp());
                    recorder.record(captured_frame);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            recorder.stop();
            recorder.release();
            frameGrabber.stop();
            // No error when converting video
            File video = new File(fileName);
            fileService.uploadFileFormatFileToS3(bucketName, video, FilenameUtils.removeExtension(filePath) + "_h264.mp4");
            fileService.deleteFileInS3(bucketName, "uploaded/" + filePath);
            video.delete();
            subscriberRepository.updateMovie(subscriberId, FilenameUtils.getName(fileName));
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            LOGGER.info("SENDING RESULT EMAIL OF 「" + subscriber.getJob().getJobName() + "」");
            String title = "【CLOUDCASTING】応募完了しました「" + subscriber.getJob().getJobName() + "」";
            try {
                String email = databaseService.getEmailSubscriber(this.subscriberId);
                if(!StringUtils.isEmpty(email)) {
                    mailerService.sendMail(email, title, mailMessageService.subscriberRegisterJobMessage(subscriber, castFeeRatio, inProduction));
                }
            } catch (MessagingException e) {
                e.printStackTrace();
            }
            LOGGER.info("EXITING THREAD " + threadName);
        }
    }
}
