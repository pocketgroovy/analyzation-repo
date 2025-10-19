package jp.cloudcasting.bijin.portal.service;

import com.amazonaws.auth.AWSCredentials;
import com.amazonaws.auth.AWSStaticCredentialsProvider;
import com.amazonaws.auth.BasicAWSCredentials;
import com.amazonaws.client.builder.AwsClientBuilder;
import com.amazonaws.regions.Regions;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;

/**
 * S3 client for dev environment.
 */
public class S3ClientDev extends S3Client {
  private String accessKey;
  private String secretKey;

  public S3ClientDev(String accessKey, String secretKey) {
    this.accessKey = accessKey;
    this.secretKey = secretKey;
    setupConnection();
  }

  /**
   * Initialize connection for dev environment.
   */
  @Override
  protected void setupConnection() {
    AWSCredentials credentials =
        new BasicAWSCredentials(accessKey, secretKey);
    amazonS3 = AmazonS3ClientBuilder
        .standard()
        .withEndpointConfiguration(new AwsClientBuilder.EndpointConfiguration("http://localhost:9000", Regions.US_EAST_1.name()))
        .withPathStyleAccessEnabled(true)
        .withForceGlobalBucketAccessEnabled(true)
        .withCredentials(new AWSStaticCredentialsProvider(credentials))
        .build();
    LOGGER.info(
        "An instance of S3ClientTest generated! %n this -> {}, connection -> {}",
        this, amazonS3);
  }

  /**
   * Get connection for dev environment.
   * @return AmazonS3 object.
   */
  public AmazonS3 getConnection() {
    return amazonS3;
  }

}
