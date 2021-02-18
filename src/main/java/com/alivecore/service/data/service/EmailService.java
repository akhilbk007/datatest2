package com.alivecore.service.data.service;

import com.alivecore.service.data.db.model.EmailTemplate;
import com.alivecore.service.data.db.repo.EmailTemplateRepo;
import com.microtripit.mandrillapp.lutung.MandrillApi;
import com.microtripit.mandrillapp.lutung.model.MandrillApiError;
import com.microtripit.mandrillapp.lutung.view.MandrillMessage;
import com.microtripit.mandrillapp.lutung.view.MandrillMessageStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;


@Service
public class EmailService {

    @Autowired
    private EmailTemplateRepo emailTemplateRepo;

    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);
    //    MandrillApi mandrillApi = new MandrillApi("ONUopNeahPcoqck|18qSDQ");
//    MandrillApi mandrillApi = new MandrillApi("ONUopNeahPcoqckl18qSDQ");
    MandrillApi mandrillApi = new MandrillApi("1WYLoqKCJOlZSUhwssXsxg");


    public void sendEmailExample(String toEmail, String ccEmail, MandrillMessage message, String subject) {

        message.setSubject(subject);
        message.setHtml(message.getHtml());
        message.setAutoText(true);


        message.setFromEmail("HomeECG@medanta.org");
        message.setFromName("HomeECG");

        logger.info("To email in email service --> {}", toEmail);


        ArrayList<MandrillMessage.Recipient> recipients = new ArrayList<>();

        String[] recieverMailId = toEmail.split(",");
        logger.info("Recievers' list ---> {}", recieverMailId);
        for (String mailId : recieverMailId) {
            MandrillMessage.Recipient recipient = new MandrillMessage.Recipient();
            recipient.setType(MandrillMessage.Recipient.Type.TO);
            recipient.setEmail(mailId);
            // recipient.setName("Gayatri");
            recipients.add(recipient);
        }
        logger.info("Recipients --> {}", recipients);
/*
        String[] ccMailId = ccEmail.split(",");
        logger.info("Recievers' list ---> {}", ccMailId);
        for (String ccMail : ccMailId) {
            MandrillMessage.Recipient recipient = new MandrillMessage.Recipient();
            recipient.setType(MandrillMessage.Recipient.Type.CC);
            recipient.setEmail(ccMail);
            // recipient.setName("Gayatri");
            recipients.add(recipient);
        }*/

        message.setPreserveRecipients(true);
        message.setTo(recipients);
        message.setPreserveRecipients(true);


        /* recipient = new MandrillMessage.Recipient();
        recipient.setType(MandrillMessage.Recipient.Type.CC);
        recipient.setEmail("vikram.kumar@daffodilsw.com");
        recipient.setName("Vikram");
        recipients.add(recipient);*/
        try {
            logger.info("Sending email to - {} with subject {}" + recieverMailId);
            MandrillMessageStatus[] messageStatusReports = mandrillApi.messages().send(message, false);
            for (MandrillMessageStatus messageStatusReport : messageStatusReports) {
                final String status = messageStatusReport.getStatus();
                logger.info("MessageStatusReports = " + status);
                if (status.equalsIgnoreCase("rejected") || status.equalsIgnoreCase("invalid")) {
                    logger.error("Could not send email to {} status {}" + recieverMailId);
                }
            }
        } catch (MandrillApiError mandrillApiError) {
            logger.error("MandrillApiError: " + mandrillApiError.getMandrillErrorAsJson());
            logger.error("MandrillApiError sending email - ");
        } catch (IOException e) {
            logger.error("IOException sending email - ");
        }
    }


    public void sendEmail() {

        MandrillMessage message = new MandrillMessage();
        message.setSubject("Hello Team! (Test mail");
        message.setHtml("<h1>Hi Team!</h1><br />Really, I'm just saying hi! <br/> Vikram this site");
        message.setAutoText(true);


        message.setFromEmail("HomeECG@medanta.org");
        message.setFromName("HomeECG");

        ArrayList<MandrillMessage.Recipient> recipients = new ArrayList<>();
        MandrillMessage.Recipient recipient = new MandrillMessage.Recipient();

        recipient.setType(MandrillMessage.Recipient.Type.TO);
        recipient.setEmail("harpreet.singh@unthinkable.co");
        recipient.setName("Harpreet");
        recipients.add(recipient);

        recipient = new MandrillMessage.Recipient();
        recipient.setType(MandrillMessage.Recipient.Type.CC);
        recipient.setEmail("vikram.kumar@daffodilsw.com");
        recipient.setName("Vikram");
        recipients.add(recipient);

//        recipient = new MandrillMessage.Recipient();
//        recipient.setType(MandrillMessage.Recipient.Type.CC);
//        recipient.setEmail("vkaushal288@alivecor.com");
//        recipient.setName("Vaibhav");
//        recipients.add(recipient);
//
//        recipient = new MandrillMessage.Recipient();
//        recipient.setType(MandrillMessage.Recipient.Type.CC);
//        recipient.setEmail("akhandelw745@alivecor.com ");
//        recipient.setName("Amita");
//        recipients.add(recipient);
//
//        recipient = new MandrillMessage.Recipient();
//        recipient.setType(MandrillMessage.Recipient.Type.CC);
//        recipient.setEmail("aseth502@alivecor.com ");
//        recipient.setName("Anuj");
//        recipients.add(recipient);

        message.setPreserveRecipients(true);
        message.setTo(recipients);
        message.setPreserveRecipients(true);

        try {
            logger.info("Sending email to - {} with subject {}");
            MandrillMessageStatus[] messageStatusReports = mandrillApi.messages().send(message, false);
            for (MandrillMessageStatus messageStatusReport : messageStatusReports) {
                final String status = messageStatusReport.getStatus();
                logger.info("MessageStatusReports = " + status);
                if (status.equalsIgnoreCase("rejected") || status.equalsIgnoreCase("invalid")) {
                    logger.error("Could not send email to {} status {}");
                }
            }
        } catch (MandrillApiError mandrillApiError) {
            logger.error("MandrillApiError: " + mandrillApiError.getMandrillErrorAsJson());
            logger.error("MandrillApiError sending email - ");
        } catch (IOException e) {
            logger.error("IOException sending email - ");
        }
    }


}



