package jp.cloudcasting.bijin.portal.config;

import com.amazonaws.xray.AWSXRay;
import com.amazonaws.xray.AWSXRayRecorderBuilder;
import com.amazonaws.xray.javax.servlet.AWSXRayServletFilter;
import com.amazonaws.xray.slf4j.SLF4JSegmentListener;
import com.amazonaws.xray.strategy.sampling.LocalizedSamplingStrategy;
import jp.cloudcasting.bijin.portal.service.S3Manager;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.servlet.Filter;

@Configuration
public class AwsConfig {
  /**
   * Aws bucket name.
   */
  @Value("${aws.s3.local}")
  private Boolean isLocal;

  /**
   * Aws bucket name.
   */
  @Value("${aws.s3.access-key}")
  private String accessKey;

  /**
   * Aws bucket name.
   */
  @Value("${aws.s3.secret-key}")
  private String secretKey;

  @Bean
  public S3Manager s3Manager(){
    return new S3Manager(isLocal, accessKey, secretKey);
  }

  static {
    AWSXRayRecorderBuilder builder = AWSXRayRecorderBuilder.standard()
            .withSegmentListener(new SLF4JSegmentListener("TRACE"))
            .withSamplingStrategy(new LocalizedSamplingStrategy(AwsConfig.class.getResource("/xray-sampling-rules.json")));
    AWSXRay.setGlobalRecorder(builder.build());
  }

  @Bean
  public Filter TracingFilter() {
    return new AWSXRayServletFilter("CloudCasting");
  }
}
