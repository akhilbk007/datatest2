package com.alivecor.data.service;

import com.alivecor.data.db.repo.EmailTemplateRepo;
import com.microtripit.mandrillapp.lutung.MandrillApi;
import com.microtripit.mandrillapp.lutung.model.MandrillApiError;
import com.microtripit.mandrillapp.lutung.view.MandrillMessage;
import com.microtripit.mandrillapp.lutung.view.MandrillMessageStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.util.ArrayList;


@Service
public class EmailService {

    @Autowired
    private EmailTemplateRepo emailTemplateRepo;

    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);
/*
    @Value("${email.apikey}")
    String mandrillApiKey;*/

    @Value("${alivecor.email.fromEmail}")
    String fromEmail;

    @Value("${alivecor.email.fromName}")
    String fromName;

    MandrillApi mandrillApi = new MandrillApi("1WYLoqKCJOlZSUhwssXsxg");
//    MandrillApi mandrillApi = new MandrillApi(mandrillApiKey);

    /**
     * This function is used for sending email
     *
     * @param toEmail ,ccEmail ,message,subject
     * @return
     */
    public String sendEmail(String toEmail, String ccEmail, String bccEmail, MandrillMessage message, String subject) {
        //MandrillMessageStatus messageStatusReport= null;
        logger.info("Value of mandrill ApiKey --{}", mandrillApi);
        String status = null;
        message.setSubject(subject);
        message.setHtml(message.getHtml());
        message.setAutoText(true);
//        message.setFromEmail(fromEmail);
//        message.setFromName(fromName);
        message.setFromEmail("HomeECG@medanta.org");
        message.setFromName("HomeECG");


        ArrayList<MandrillMessage.Recipient> recipients = new ArrayList<>();
        String[] receiverMailId = toEmail.split(",");

        for (String mailId : receiverMailId) {
            MandrillMessage.Recipient recipient = new MandrillMessage.Recipient();
            recipient.setType(MandrillMessage.Recipient.Type.TO);
            recipient.setEmail(mailId);
            recipients.add(recipient);
        }
        if (StringUtils.hasLength(bccEmail)) {
            String[] bccEmailIds = bccEmail.split(",");
            for (String bccEmailId : bccEmailIds) {
                MandrillMessage.Recipient recipient = new MandrillMessage.Recipient();
                recipient.setType(MandrillMessage.Recipient.Type.BCC);
                recipient.setEmail(bccEmailId);
                recipients.add(recipient);
            }
        }

        logger.info("To email id:---->{}, Bcc email id:----->{}, Recipients --> {}", toEmail, bccEmail, recipients);
        message.setPreserveRecipients(true);
        message.setTo(recipients);
        message.setPreserveRecipients(true);

        try {
            logger.info("Sending mail to :-> {}, cc :-> {} with subject :-> {}", receiverMailId.toString(), ccEmail,
                subject);
            MandrillMessageStatus[] messageStatusReports = mandrillApi.messages().send(message, false);
            for (MandrillMessageStatus messageStatusReport : messageStatusReports) {
                status = messageStatusReport.getStatus();
                logger.info("MessageStatusReports for user -->{} and status-->{}, ", receiverMailId.toString(), status);

                if (status.equalsIgnoreCase("rejected") || status.equalsIgnoreCase("invalid")) {
                    logger.error("Could not send email to :->{}, status :-> {}", receiverMailId.toString(), status);
                }
            }
        } catch (MandrillApiError mandrillApiError) {
            logger.error("Error while sending email: " + mandrillApiError.getMandrillErrorAsJson());
        } catch (IOException e) {
            logger.error("IOException sending email to :->{} ");
        }
        return status;
    }
}