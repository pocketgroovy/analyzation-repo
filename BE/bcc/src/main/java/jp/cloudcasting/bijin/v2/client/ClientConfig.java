package jp.cloudcasting.bijin.v2.client;

import jp.cloudcasting.bijin.v2.client.bankcode.BankcodeProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(BankcodeProperties.class)
public class ClientConfig {}
