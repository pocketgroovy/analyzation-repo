package jp.cloudcasting.bijin.portal.service;

import com.amazonaws.auth.InstanceProfileCredentialsProvider;
import com.amazonaws.regions.Regions;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;

/**
 * S3 client for prd environment.
 */
public class S3ClientProd extends S3Client {
  public S3ClientProd() {
    configS3Client();
    setupConnection();
  }

  /**
   * Initialize connection for prd environment.
   */
  @Override
  protected void setupConnection() {
    this.amazonS3 = AmazonS3ClientBuilder.standard()
        .withCredentials(new InstanceProfileCredentialsProvider(false))
        .withRegion(Regions.AP_NORTHEAST_1)
        .withClientConfiguration(this.clientConfiguration)
        .build();
    LOGGER.info("Initiated S3 Connection -> {}", this.amazonS3);
  }

  public AmazonS3 getConnection() {
    return amazonS3;
  }

}
