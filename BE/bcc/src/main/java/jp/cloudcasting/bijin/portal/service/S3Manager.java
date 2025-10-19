package jp.cloudcasting.bijin.portal.service;

import com.amazonaws.services.s3.model.ObjectListing;
import com.amazonaws.services.s3.model.S3Object;
import com.amazonaws.services.s3.model.S3ObjectSummary;
import com.amazonaws.util.IOUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public class S3Manager {
  protected static final Logger LOGGER =
      LoggerFactory.getLogger(S3Manager.class);

  private S3Client s3Client;

  /**
   * Initialize S3Manager class.
   * @param isLocal
   * @param accessKey
   * @param secretKey
   */
  public S3Manager(Boolean isLocal, String accessKey, String secretKey) {
    if (isLocal) {
      this.s3Client = new S3ClientDev(accessKey, secretKey);
    } else {
      this.s3Client = new S3ClientProd();
    }
  }

  public S3Object getFileByPath(String bucketName, String path) {
    return this.s3Client.getFileByPath(bucketName, path);
  }

  /**
   * Upload file is MultipartFile format to amazon S3.
   * @param bucketName
   * @param savePath
   * @param uploadFile
   * @return Uploaded file.
   */
  public boolean uploadFile(String bucketName, String savePath, MultipartFile uploadFile) {
    return this.s3Client.uploadFile(bucketName, savePath, uploadFile);
  }

  /**
   * Upload file is File format to amazon S3.
   * @param bucketName
   * @param savePath
   * @param uploadFile
   * @return Uploaded file.
   */
  public boolean uploadFileFormatFile(String bucketName, String savePath, File uploadFile){
    return this.s3Client.uploadFileFormatFile(bucketName, savePath, uploadFile);
  }

  /**
   * Get file from S3 by byte array.
   * @param bucketName
   * @param filePath
   * @return byte array.
   */
  public byte[] getFileFromS3InByteArray(String bucketName, String filePath) {
    S3Object s3Object = null;
    InputStream inputStream;
    byte[] result = null;
    try {
      s3Object = this.getFileByPath(bucketName, filePath);
      if (s3Object == null) {
        throw new IllegalArgumentException("File not found! " + filePath);
      }
      inputStream = new BufferedInputStream(s3Object.getObjectContent());
      result = IOUtils.toByteArray(inputStream);
    } catch (Exception e) {
      LOGGER.error("Get file failed : {}", e.getMessage(), e);
    } finally {
      closeS3Object(s3Object);
    }
    return result;
  }

  /**
   * Copy files between folders in bucket.
   * @param bucket
   * @param sourcePath
   * @param targetPath
   * @return Copied file.
   */
  public boolean copyFileSameBucket(String bucket, String sourcePath, String targetPath){
    return this.s3Client.copyFileSameBucket(bucket, sourcePath, targetPath);
  }

  /**
   * Delete object of specified path.
   * @param bucketName
   * @param filePath
   * @return deleted file.
   */
  public boolean deleteFile(String bucketName, String filePath) {
    return this.s3Client.deleteFile(bucketName, filePath);
  }

  /**
   * Check file is exist.
   * @param bucket
   * @param filePath
   * @return Existed file.
   */
  public boolean doesFileExist(String bucket, String filePath) {
    return this.s3Client.doesFileExist(bucket, filePath);
  }

  /**
   * Delete all file of folder.
   * @param bucket
   * @param folderPath
   * @return deleted all file.
   */
  public boolean deleteFolderInS3(String bucket, String folderPath) {
    return this.s3Client.deleteFolderInS3(bucket, folderPath);
  }

  /**
   * Get all object of specified path.
   * @param bucketName
   * @param path
   * @return ObjectListing.
   */
  public Map<String, Long> getAllFileNameInPath(String bucketName, String path){
    Map<String, Long> result = new HashMap<>();
    try {
      ObjectListing objectListing = s3Client.getAllFileInBucket(bucketName, path);
      for (S3ObjectSummary summary : objectListing.getObjectSummaries()){
        result.put(summary.getKey(), summary.getSize());
      }
    }catch (Exception e){
      LOGGER.error("Get all object from S3 failed!");
    }

    return result;
  }

  /**
   * Close connection.
   * @param s3Object
   */
  public void closeS3Object(S3Object s3Object){
    if (s3Object != null) {
      try {
        // Close the object
        s3Object.close();
      } catch (Exception e) {
        LOGGER.error("Unable to close S3 object: {}", e.getMessage(), e);
      }
    }
  }

  /**
   * Generate signed url of file.
   * @param bucketName
   * @param filePath
   * @return signed url of file.
   */
  public String generatePresignedUrl(String bucketName, String filePath){
    return s3Client.generatePresignedUrl(bucketName, filePath);
  }

}
