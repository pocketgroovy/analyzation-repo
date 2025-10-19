package jp.cloudcasting.bijin.common.service;

import java.util.Arrays;
import java.util.List;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
@Component
@Data
@ConfigurationProperties(prefix="mail")
public class SendMailToAddress {
	private String talent;

	private String bijin;

	private String contact;

	private String support;

	private List<String> addressList;
	public List<String> getAddressList() {
		return addressList = Arrays.asList(talent, bijin);
	}
}
