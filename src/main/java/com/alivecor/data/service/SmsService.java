package com.alivecor.data.service;

import org.apache.http.HttpHost;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.client.ClientProtocolException;
import org.apache.http.client.CredentialsProvider;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Service
public class SmsService {

    private static final Logger logger = LoggerFactory.getLogger(SmsService.class);

    @Value("${alivecor.sms.url}")
    String smsUrl;

    @Value("${alivecor.sms.username}")
    String userName;

    @Value("${alivecor.sms.password}")
    String password;

    @Value("${alivecor.sms.entityid}")
    String entityId;

    @Value("${alivecor.sms.source}")
    String source;

    @Value("${alivecor.isFixieUsed}")
    boolean isFixieUsed;

    /**
     * This function is used for sending sms
     *
     * @param templateId ,message,receiverMobNo,
     * @throws IOException
     */
    public String sendSms(String templateId, String message, String receiverMobNo) throws IOException {
        String smsStatus = null;
        CloseableHttpClient httpclient = null;
        try {
            RequestConfig config;
            if (isFixieUsed) {
                String fixieUrl = System.getenv("FIXIE_URL");
                logger.info("Web hook called ....data : {}", fixieUrl.toString());

                String[] fixieValues = fixieUrl.split("[/(:\\/@)/]+");
                String fixieUser = fixieValues[1];
                String fixiePassword = fixieValues[2];
                String fixieHost = fixieValues[3];
                int fixiePort = Integer.parseInt(fixieValues[4]);

                CredentialsProvider credsProvider = new BasicCredentialsProvider();
                credsProvider.setCredentials(
                        new AuthScope(fixieHost, fixiePort),
                        new UsernamePasswordCredentials(fixieUser, fixiePassword));
                httpclient = HttpClients.custom()
                        .setDefaultCredentialsProvider(credsProvider).build();
                HttpHost proxy = new HttpHost(fixieHost, fixiePort);
                config = RequestConfig.custom()
                        .setProxy(proxy)
                        .build();

            } else {
                httpclient = HttpClients.createDefault();
                config = RequestConfig.custom()
                        .build();
            }

            logger.info("before encoding message :-> {}", message);
            message = URLEncoder.encode(message, StandardCharsets.UTF_8);
            logger.info("Encoded message :-> {}", message);

            String smsFinalURL = smsUrl + "?username=" + userName + "&password=" + password + "&type=0&dlr=1"
                    + "&destination=" + receiverMobNo + "&source=" + source + "&message=" + message + "&entityid="
                    + entityId + "&tempid=" + templateId;

            logger.info("smsFinalURL ---->{}", smsFinalURL);

            HttpGet httpget = new HttpGet(smsFinalURL);
            httpget.setConfig(config);
            CloseableHttpResponse response = httpclient.execute(httpget);
            smsStatus = EntityUtils.toString(response.getEntity());
            try {
                logger.info("Sent SMS to --> {} with status ---> {}", receiverMobNo, smsStatus);

            } finally {
                response.close();
            }
        } catch (ClientProtocolException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            httpclient.close();
        }
        return smsStatus;
    }

    /*
    to test the static sms through this method...
     */
    public void sendSMStest() throws IOException {
        String templateId = "1007107362503637637";
        String message = "Dear __name__,\nWe have received your ECG. We will shortly share our diagnosis with you." +
                " \n \nRegards\nTeam Medanta\nContact: 24/7 Helpline Number +91 124 414 1414, 24/7 Emergency Number 1068";
        String receiverMobNo = "8527809821";
        String fixieUrl = System.getenv("FIXIE_URL");
        logger.info("Web hook called ....data : {}", fixieUrl.toString());

        String[] fixieValues = fixieUrl.split("[/(:\\/@)/]+");
        String fixieUser = fixieValues[1];
        String fixiePassword = fixieValues[2];
        String fixieHost = fixieValues[3];
        int fixiePort = Integer.parseInt(fixieValues[4]);

        CredentialsProvider credsProvider = new BasicCredentialsProvider();
        credsProvider.setCredentials(
                new AuthScope(fixieHost, fixiePort),
                new UsernamePasswordCredentials(fixieUser, fixiePassword));
        CloseableHttpClient httpclient = HttpClients.custom()
                .setDefaultCredentialsProvider(credsProvider).build();
        try {
            HttpHost proxy = new HttpHost(fixieHost, fixiePort);
            RequestConfig config = RequestConfig.custom()
                    .setProxy(proxy)
                    .build();

            logger.info("before msg :{}, and encode :{}", message, StandardCharsets.UTF_8);
            message = URLEncoder.encode(message, StandardCharsets.UTF_8);
            logger.info("Encoded message----->{}" + message);

            String smsFinalURL = smsUrl + "?username=" + userName + "&password=" + password + "&type=0&dlr=1&destination="
                    + receiverMobNo + "&source=" + source + "&message=" + message + "&entityid=" + entityId + "&tempid=" + templateId;
            logger.info("smsFinalURL ---->{}", smsFinalURL);

            HttpGet httpget = new HttpGet(smsFinalURL);
            httpget.setConfig(config);

            CloseableHttpResponse response = httpclient.execute(httpget);
            try {
                System.out.println(EntityUtils.toString(response.getEntity()));
            } finally {
                response.close();
            }
        } catch (ClientProtocolException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            httpclient.close();
        }

    }
}