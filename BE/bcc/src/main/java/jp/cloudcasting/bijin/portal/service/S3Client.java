package jp.cloudcasting.bijin.portal.service;

import com.amazonaws.ClientConfiguration;
import com.amazonaws.HttpMethod;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.GetObjectRequest;
import com.amazonaws.services.s3.model.ListObjectsRequest;
import com.amazonaws.services.s3.model.ListObjectsV2Request;
import com.amazonaws.services.s3.model.ListObjectsV2Result;
import com.amazonaws.services.s3.model.ObjectListing;
import com.amazonaws.services.s3.model.ObjectMetadata;
import com.amazonaws.services.s3.model.S3Object;
import com.amazonaws.services.s3.model.S3ObjectSummary;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.Calendar;
import java.util.Date;

public abstract class S3Client {
  protected static final Logger LOGGER =
      LoggerFactory.getLogger(S3Client.class);

  protected AmazonS3 amazonS3;

  protected ClientConfiguration clientConfiguration;

  protected abstract void setupConnection();

  public abstract AmazonS3 getConnection();

  /**
   * Upload file is MultipartFile format to amazon S3.
   * @param bucketName
   * @param savePath
   * @param fileUpload
   * @return Uploaded file.
   */
  public boolean uploadFile(String bucketName, String savePath, MultipartFile fileUpload) {
    try {
      byte[] contentByte = fileUpload.getBytes();
      return putObject(bucketName, savePath, contentByte, FileService.getMimeType(fileUpload));
    } catch (IOException e) {
      return false;
    }
  }

  /**
   * Upload file is File format to amazon S3.
   * @param bucketName
   * @param savePath
   * @param fileUpload
   * @return Uploaded file.
   */
  public boolean uploadFileFormatFile(String bucketName, String savePath, File fileUpload) {
    try {
      byte[] contentByte = Files.readAllBytes(fileUpload.toPath());
      return putObject(bucketName, savePath, contentByte, Files.probeContentType(fileUpload.toPath()));
    }catch (IOException e){
      return false;
    }
  }

  /**
   * Check bucket exists and push file to S3 bucket.
   * @param bucketName
   * @param savePath
   * @param contentByte
   * @param contentType
   * @return Uploaded file.
   */
  private boolean putObject(String bucketName, String savePath, byte[] contentByte, String contentType){
    try {
      InputStream fis = new ByteArrayInputStream(contentByte);
      ObjectMetadata metadata = new ObjectMetadata();
      metadata.setContentLength(contentByte.length);
      metadata.setContentType(contentType);
      if (!this.amazonS3.doesBucketExistV2(bucketName)) {
        LOGGER.error("Upload failed! Bucket named {} does not exist!", bucketName);
        return false;
      }
      this.amazonS3.putObject(bucketName, savePath, fis, metadata);
      LOGGER.info("PutObject data:%n{}%n{}%n{}%n{}%n", bucketName, savePath, fis, metadata);
      return true;
    } catch (Exception e) {
      return false;
    }
  }

  /**
   * Get all object of specified path.
   * @param bucketName
   * @param path
   * @return ObjectListing.
   */
  public ObjectListing getAllFileInBucket(String bucketName, String path) {
    ListObjectsRequest listObjectsRequest = new ListObjectsRequest()
        .withBucketName(bucketName)
        .withPrefix(path);
    ObjectListing objectListing;

    do {
      objectListing = this.amazonS3.listObjects(listObjectsRequest);
      listObjectsRequest.setMarker(objectListing.getNextMarker());
    } while (objectListing.isTruncated());
    return objectListing;
  }

  /**
   * Get object by path.
   * @param bucketName
   * @param path
   * @return S3Object.
   */
  public S3Object getFileByPath(String bucketName,String path) {
    try {
      S3Object s3object =
          this.amazonS3.getObject(new GetObjectRequest(bucketName, path));
      LOGGER.debug("getS3Object {} -> {}", path, s3object);
      LOGGER.info("getFileByPath {} success!", path);
      return s3object;
    } catch (Exception e) {
      return null;
    }
  }

  /**
   * Copy files between folders in bucket.
   * @param bucket
   * @param sourcePath
   * @param targetPath
   * @return Copied file.
   */
  public boolean copyFileSameBucket(String bucket, String sourcePath, String targetPath) {
    try {
      this.amazonS3.copyObject(bucket, sourcePath, bucket, targetPath);
      return true;
    } catch (Exception e) {
      return false;
    }
  }

  public void configS3Client(){
    this.clientConfiguration = new ClientConfiguration();
    this.clientConfiguration.setConnectionMaxIdleMillis(50000);
    this.clientConfiguration.setMaxConnections(100000);
  }

  /**
   * Delete object of specified path.
   * @param bucketName
   * @param filePath
   * @return deleted file.
   */
  public boolean deleteFile(String bucketName, String filePath) {
    try {
      this.amazonS3.deleteObject(bucketName, filePath);
      return true;
    } catch (Exception e) {
      return false;
    }
  }

  /**
   * Check file is exist.
   * @param bucket
   * @param filePath
   * @return Existed file.
   */
  public boolean doesFileExist(String bucket, String filePath) {
    return this.amazonS3.doesObjectExist(bucket, filePath);
  }

  /**
   * Delete all file of folder.
   * @param bucketName
   * @param folderPath
   * @return deleted all file.
   */
  public boolean deleteFolderInS3(String bucketName, String folderPath) {
    try {
      int deleted = 0;
      ListObjectsV2Request listObjectsRequest = new ListObjectsV2Request()
          .withBucketName(bucketName)
          .withPrefix(folderPath);
      ListObjectsV2Result result = this.amazonS3.listObjectsV2(listObjectsRequest);
      LOGGER.info("Deleting files by folder {}...", folderPath);
      for (S3ObjectSummary object : result.getObjectSummaries()) {
        deleted++;
        LOGGER.info("Delete {}", object.getKey());
        this.amazonS3.deleteObject(bucketName, object.getKey());
      }
      LOGGER.info( "{} object deleted!", deleted);
      return true;
    } catch (Exception e) {
      return false;
    }
  }

  /**
   * Generate signed url of file.
   * @param bucketName
   * @param filePath
   * @return signed url of file.
   */
  public String generatePresignedUrl(String bucketName, String filePath){
    Calendar calendar = Calendar.getInstance();
    calendar.setTime(new Date());
    calendar.add(Calendar.MINUTE, 5); // Generated URL will be valid for 5 minutes.
    return amazonS3.generatePresignedUrl(bucketName, filePath, calendar.getTime(), HttpMethod.GET).toString();
  }
}

