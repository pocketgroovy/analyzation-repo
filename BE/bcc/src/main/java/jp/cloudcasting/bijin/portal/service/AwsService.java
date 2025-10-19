package jp.cloudcasting.bijin.portal.service;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;

import com.amazonaws.AmazonServiceException;
import com.amazonaws.auth.ClasspathPropertiesFileCredentialsProvider;
import com.amazonaws.regions.Region;
import com.amazonaws.regions.Regions;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3Client;
import com.amazonaws.services.s3.model.GetObjectRequest;
import com.amazonaws.services.s3.model.ObjectMetadata;
import com.amazonaws.services.s3.model.PutObjectRequest;
import com.amazonaws.services.s3.model.CannedAccessControlList;
import com.amazonaws.services.s3.model.S3Object;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.apache.commons.io.IOUtils;

@Component
public class AwsService {

    private static String bucket;
    private static String endpoint;


    @Value("${setting.bucket}")
    private void setBucket(String bucket) {
        this.bucket = bucket;
    }

    @Value("${setting.endpoint}")
    private void setEndpoint(String endpoint) {
        this.endpoint = endpoint;
    }

    /**
     * 認証処理
     * @return AmazonS3
     * @throws Exception
     */
    private static AmazonS3 auththorization() throws Exception {
        // 認証処理
        AmazonS3 client = new AmazonS3Client(new ClasspathPropertiesFileCredentialsProvider());
        Region apeast1 = Region.getRegion(Regions.AP_NORTHEAST_1);
        client.setRegion(apeast1);
        client.setEndpoint(endpoint);

        return client;
    }


    /**
     * アップロード
     * @param fileName
     */
    public static void upload(String fileName, String path) {
        try {
            // 認証処理
            AmazonS3 client = auththorization();

            File file = new File(path + fileName);
            FileInputStream fis = new FileInputStream(file);


            ObjectMetadata om = new ObjectMetadata();
            om.setContentLength(file.length());

            final PutObjectRequest putRequest = new PutObjectRequest(bucket, file.getName(), fis, om);

            // アップロード
            client.putObject(putRequest);
            fis.close();
        } catch (AmazonServiceException ase) {
            System.out.println("Occurred by upload.");
            System.out.println("Error Message:    " + ase.getMessage());
            System.out.println("HTTP Status Code: " + ase.getStatusCode());
            System.out.println("AWS Error Code:   " + ase.getErrorCode());
            System.out.println("Error Type:       " + ase.getErrorType());
            System.out.println("Request ID:       " + ase.getRequestId());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * ダウンロード
     * @param fileName
     */
    public static void download(String fileName, String path) {
        try {
            // 認証処理
            AmazonS3 client = auththorization();
            // ダウンロード
            final GetObjectRequest getRequest = new GetObjectRequest(bucket, fileName);

            S3Object object = client.getObject(getRequest);

            FileOutputStream fos = new FileOutputStream(new File(path + fileName));
            IOUtils.copy(object.getObjectContent(), fos);
            fos.close();
        } catch (AmazonServiceException ase) {
            System.out.println("Occurred by download.");
            System.out.println("Error Message:    " + ase.getMessage());
            System.out.println("HTTP Status Code: " + ase.getStatusCode());
            System.out.println("AWS Error Code:   " + ase.getErrorCode());
            System.out.println("Error Type:       " + ase.getErrorType());
            System.out.println("Request ID:       " + ase.getRequestId());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}