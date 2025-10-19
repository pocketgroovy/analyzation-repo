package jp.cloudcasting.bijin.portal.service;

import jp.cloudcasting.bijin.portal.Constants;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.core.io.FileSystemResource;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.io.File;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;

@Service
public class MailerService {
	@Autowired
	JavaMailSender mailSender;

    ExecutorService executor = Executors.newCachedThreadPool();
	
	private MimeMessageHelper createMimeMessage(final MimeMessage mimeMessage, final String to, final String subject, final String body) throws MessagingException{ 
            MimeMessageHelper messageHelper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
            messageHelper.setFrom(Constants.Mail.SENDER);
            messageHelper.setTo(to);
            messageHelper.setSubject(subject);
            messageHelper.setText(body, false);
            return messageHelper;
       }

	private MimeMessageHelper createMimeMessageAttachFile(final MimeMessage mimeMessage, final String to, final String subject, final String body, final File file) throws MessagingException{ 
        MimeMessageHelper messageHelper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
        messageHelper.setFrom(Constants.Mail.SENDER);
        messageHelper.setTo(to);
        messageHelper.setSubject(subject);
        messageHelper.setText(body, false);
        FileSystemResource addFile = new FileSystemResource(file);
        messageHelper.addAttachment(file.getName(), addFile);
        return messageHelper;
   }

   private MimeMessageHelper createMimeMessageMultiAttachFile(final MimeMessage mimeMessage, final String to, final String subject, final String body, final List<File> files) throws MessagingException {
       MimeMessageHelper messageHelper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
       messageHelper.setFrom(Constants.Mail.SENDER);
       messageHelper.setTo(to);
       messageHelper.setSubject(subject);
       messageHelper.setText(body, false);
       for (File file : files) {
           FileSystemResource addFile = new FileSystemResource(file);
           messageHelper.addAttachment(file.getName(), addFile);
       }
       return messageHelper;
   }

	private MimeMessageHelper createMimeHtmlMessage(final MimeMessage mimeMessage, final String to, final String subject, final String body) throws MessagingException{ 
           MimeMessageHelper messageHelper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
           messageHelper.setFrom(Constants.Mail.SENDER);
           messageHelper.setTo(to);
           messageHelper.setSubject(subject);
           messageHelper.setText(body, true);
           return messageHelper;
      }

    private MimeMessageHelper createMimeHtmlMessageMultiAttachFileInLine(final MimeMessage mimeMessage, final String to, final String subject, final String body, final List<File> files) throws MessagingException{
        MimeMessageHelper messageHelper = createMimeHtmlMessage(mimeMessage, to, subject, body);
        for (File file : files) {
            FileSystemResource addFile = new FileSystemResource(file);
            messageHelper.addInline(file.getName(), addFile);
        }
        return messageHelper;
    }

    private MimeMessageHelper createMimeMessageWithReply(final MimeMessage mimeMessage, final String to, final String subject, final String body, final String replyTo) throws MessagingException{
        MimeMessageHelper messageHelper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
        messageHelper.setFrom(Constants.Mail.SENDER);
        messageHelper.setTo(to);
        messageHelper.setSubject(subject);
        messageHelper.setText(body, false);
        messageHelper.setReplyTo(replyTo);
        return messageHelper;
    }

	public void sendMail(final String to, final String subject, final String body) throws MessagingException {
	    if (StringUtils.isNotEmpty(to)) {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper messageHelper = createMimeMessage(mimeMessage, to, subject, body);
            mailSender.send(mimeMessage);
        }
	}

    public void sendMailThread(final String to, final String subject, final String body) throws MessagingException {
        if (StringUtils.isNotEmpty(to)) {
            CompletableFuture.runAsync(() -> {
                try {
                    MimeMessage mimeMessage = mailSender.createMimeMessage();
                    MimeMessageHelper messageHelper = createMimeMessage(mimeMessage, to, subject, body);
                    mailSender.send(mimeMessage);
                } catch (MessagingException e) {
                    throw new RuntimeException(e);
                }
            }, executor);
        }
    }

    public void sendMailWithReply(final String to, final String subject, final String body, final String reply) throws MessagingException {
        if (StringUtils.isNotEmpty(to)) {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper messageHelper = createMimeMessageWithReply(mimeMessage, to, subject, body, reply);
            mailSender.send(mimeMessage);
        }
    }

    public void sendHtmlMail(final String to, final String subject, final String body) throws MessagingException {
        MimeMessage mimeMessage = mailSender.createMimeMessage();
        MimeMessageHelper messageHelper = createMimeHtmlMessage(mimeMessage, to, subject, body);
        mailSender.send(mimeMessage);
    }
	
	public void sendMailAddBcc(final String to, final String bcc,final String subject, final String body) throws MessagingException {
		MimeMessage mimeMessage = mailSender.createMimeMessage();
		MimeMessageHelper messageHelper = createMimeMessage(mimeMessage, to, subject, body);
		messageHelper.setBcc(bcc);
		mailSender.send(mimeMessage);
	}

    public void sendHtmlMailAddBcc(final String to, final String bcc,final String subject, final String body) throws MessagingException {
        MimeMessage mimeMessage = mailSender.createMimeMessage();
        MimeMessageHelper messageHelper = createMimeHtmlMessage(mimeMessage, to, subject, body);
        messageHelper.setBcc(bcc);
        mailSender.send(mimeMessage);
    }
    
	public void sendMailAddBccs(final String to, final List<String> addresses, final String subject, final String body) throws MessagingException{ 
		MimeMessage mimeMessage = mailSender.createMimeMessage();
		MimeMessageHelper messageHelper = createMimeMessage(mimeMessage,to,subject,body);
		for(String bcc : addresses){
		    messageHelper.addBcc(bcc);
		}
		mailSender.send(mimeMessage);
	}

    public void sendMailAddCcs(final String to, final List<String> addresses, final String subject, final String body) throws MessagingException{
        MimeMessage mimeMessage = mailSender.createMimeMessage();
        MimeMessageHelper messageHelper = createMimeMessage(mimeMessage,to,subject,body);
        for(String cc : addresses){
            messageHelper.addCc(cc);
        }
        mailSender.send(mimeMessage);
    }

	public void sendMailAttachFile(final String to, final String subject, final String body, final File file) throws MessagingException {
        MimeMessage mimeMessage = mailSender.createMimeMessage();
        MimeMessageHelper messageHelper = createMimeMessageAttachFile(mimeMessage, to, subject, body, file);
        mailSender.send(mimeMessage);
    }

    public void sendMailMultiAttachFile(final String to, final String subject, final String body, final List<File> files) throws MessagingException {
        MimeMessage mimeMessage = mailSender.createMimeMessage();
        MimeMessageHelper messageHelper = createMimeMessageMultiAttachFile(mimeMessage, to, subject, body, files);
        mailSender.send(mimeMessage);
    }

    public void sendHtmlMailMultiAttachFileInLine(final String to, final String subject, final String body, final List<File> files) throws MessagingException {
        MimeMessage mimeMessage = mailSender.createMimeMessage();
        MimeMessageHelper messageHelper = createMimeHtmlMessageMultiAttachFileInLine(mimeMessage, to, subject, body, files);
        mailSender.send(mimeMessage);
    }

    public void sendEmailWithAttachment(String to, String subject, String text, MultipartFile file) throws MessagingException, IOException {
        MimeMessage message = mailSender.createMimeMessage();

        MimeMessageHelper helper = new MimeMessageHelper(message, true);
        helper.setFrom(Constants.Mail.SENDER);
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(text);

        helper.addAttachment(file.getOriginalFilename(), file);

        mailSender.send(message);
    }
}
