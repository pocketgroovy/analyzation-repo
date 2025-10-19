package jp.cloudcasting.bijin.portal.controller.api;

import com.google.common.collect.ImmutableMap;
import jp.cloudcasting.bijin.common.entity.*;
import jp.cloudcasting.bijin.common.service.Line.LineNotify;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.Constants.Common.AccountType;
import jp.cloudcasting.bijin.portal.dto.*;
import jp.cloudcasting.bijin.portal.dto.model.UpdateFeeDto;
import jp.cloudcasting.bijin.portal.exception.InvalidRequestException;
import jp.cloudcasting.bijin.portal.form.*;
import jp.cloudcasting.bijin.portal.service.DatabaseService;
import jp.cloudcasting.bijin.portal.service.FileService;
import jp.cloudcasting.bijin.portal.service.MailMessageService;
import jp.cloudcasting.bijin.portal.service.MailerService;
import jp.cloudcasting.bijin.portal.thread.MailThread;
import jp.cloudcasting.bijin.portal.thread.OfferMailThread;
import jp.cloudcasting.bijin.portal.util.ConvertDateFormatUtil;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.access.annotation.Secured;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.BindingResult;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.mail.MessagingException;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.validation.Valid;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * クライアント REST API コントローラ
 */
@RestController
@RequestMapping("my_number/api")
@Transactional(readOnly = true)
public class BijinMyNumberRestController {

    private static String[] IMAGE_NAMES = {"image1", "image2", "image3", "image4"};

    @Autowired
    DatabaseService databaseService;

    @Autowired
    MailerService mailerService;

    @Autowired
    MailMessageService mailMessageService;

    @Autowired
    FileService fileService;

    @Autowired
    LineNotify lineNotify;

    @PersistenceContext
    EntityManager entityManager;

    /**
     * Aws bucket name.
     */
    @Value("${aws.s3.bucket-name}")
    private String awsBucketName;

    @RequestMapping(value = "register", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public Map.Entry<String, String> registerMyNumberImage(
            //@PathVariable long id,
            @RequestPart("file") List<MultipartFile> files,
            @RequestPart("my_number") @Valid MyNumberForm form
    ) throws IOException {

        // 画像をDBに登録（レコードのID取得の為）
        final HashMap<String, MultipartFile> uploadList = fileService.compileUploadListAndUpdateForm(files, IMAGE_NAMES, form);

        MyNumber entity = databaseService.registerMyNumber(form);

        // 画像をパスに置く
        final String directory = "my_number" + "/" + String.valueOf(entity.getId()) + "/";
        for (String key : uploadList.keySet()) {
            fileService.uploadFileToS3(awsBucketName, uploadList.get(key), directory + key);
        }

        return new AbstractMap.SimpleEntry<>("status", "Success");
    }

}
