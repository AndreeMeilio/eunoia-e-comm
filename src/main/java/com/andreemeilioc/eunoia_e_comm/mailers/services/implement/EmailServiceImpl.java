package com.andreemeilioc.eunoia_e_comm.mailers.services.implement;

import com.andreemeilioc.eunoia_e_comm.core.configs.exceptions.BussinessRequirementInvalidException;
import com.andreemeilioc.eunoia_e_comm.mailers.services.contract.EmailServiceContract;
import org.apache.tomcat.util.digester.DocumentProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.mail.*;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.net.InetAddress;
import java.net.URL;
import java.net.URLEncoder;
import java.net.UnknownHostException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

@Service
public class EmailServiceImpl implements EmailServiceContract {

    @Autowired
    private JavaMailSender mailSender;

    @Value("${server.port}")
    private Integer port;
    @Value("${spring.mail.username}")
    private String sender;

    @Override
    public void sendVerificationAccountToEmail(String email, String code) {
        try {
            final String hostNameLocal = InetAddress.getLocalHost().getHostName();
            final String portLocal = port.toString();
            final String codeUrl = URLEncoder.encode(code, StandardCharsets.UTF_8);

            final String completeUrl = "http://" + hostNameLocal + ":" + portLocal + "/api/auth/verify?code=" + codeUrl;

            SimpleMailMessage mailMessage = new SimpleMailMessage();
            mailMessage.setSubject("Eunoia e-Commerce Email Verification");
            mailMessage.setFrom(sender);
            mailMessage.setTo(email);
            mailMessage.setText("Welcome to Eunoia E-Commerce!\n" +
                    "\n" +
                    "To complete your registration and activate your account, please verify your email address by clicking the button/link below:\n" +
                    "\n" +
                    completeUrl +
                    "\n" +
//                    "This link is valid for {{expiration_time}}.\n" +
                    "\n" +
                    "If you did not create this account, please ignore this email. No further action is required.\n" +
                    "\n" +
                    "Thank you,\n" +
                    "Eunoia E-Commerce Team\n");

            mailSender.send(mailMessage);
        } catch (MailException e){
            throw new BussinessRequirementInvalidException("The mail configuration is invalid, please contact admin");
        } catch (
                UnknownHostException |
                RuntimeException e
        ) {
            throw new RuntimeException("Sending email has failed");
        }
    }
}
