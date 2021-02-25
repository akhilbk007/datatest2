package com.alivecor.service.data.service;

import com.alivecor.service.util.definition.Utils;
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


//    public void sendSMS() {
//        try {
//// Below example is for sending Plain text
//            Sender s = new Sender("sms6.rmlconnect.net", 8080, "Medantatrans",
//                "Medanta1", "test for unicode", "1", "0", "9654442162",
//                "MEDNTA", "1601100000000000352", "1007024878557345351");
//            s.submitMessage();
//// Below example is for sending unicode
//            Sender s1 = new Sender("sms6.rmlconnect.net", 8080, "Medantatrans",
//                "Medanta1", "test for unicode", "1", "0", "7011338644",
//                "MEDNTA", "1601100000000000352", "1007024878557345351");
//            s1.submitMessage();
//        } catch (
//            Exception ex) {
//
//        }
//    }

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

    public void sendSms(String templateId, String message, String receiverMobNo) throws IOException {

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

//            HttpHost target = new HttpHost("checkip.amazonaws.com", 80, "http");
            message = Utils.encodeMessage(message);
            logger.info("Encoded message----->{}" + message);

//            String sms = "http://sms6.rmlconnect.net:8080/bulksms/bulksms?username=Medantatrans" +
//                "&password=Medanta1&type=0&dlr=1&destination=" + receiverMobNo + "&source=MEDNTA" +
//                "&message=" + message + "&entityid=1601100000000000352&tempid=" + templateId;

            String smsFinalURL = smsUrl + "?username=" + userName + "&password=" + password + "&type=0&dlr=1&destination="
                + receiverMobNo + "&source=" + source + "&message=" + message + "&entityid=" + entityId + "&tempid=" + templateId;


            logger.info("smsFinalURL ---->{}", smsFinalURL);

            HttpGet httpget = new HttpGet(smsFinalURL);
            httpget.setConfig(config);

//            CloseableHttpResponse response = httpclient.execute(target, httpget);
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

    public void testMethod() throws IOException {
        String templateId = "1007107362503637637";
        String message = "Dear __name__,\nWe have received your ECG. We will shortly share our diagnosis with you. \n \nRegards\nTeam Medanta\nContact: 24/7 Helpline Number +91 124 414 1414, 24/7 Emergency Number 1068";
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

//            HttpHost target = new HttpHost("checkip.amazonaws.com", 80, "http");
//            message = Utils.encodeMessage(message);
            logger.info("before msg :{}, and encode :{}", message, StandardCharsets.UTF_8);
            message = URLEncoder.encode(message, StandardCharsets.UTF_8);
            logger.info("Encoded message----->{}" + message);

//            String sms = "http://sms6.rmlconnect.net:8080/bulksms/bulksms?username=Medantatrans" +
//                "&password=Medanta1&type=0&dlr=1&destination=" + receiverMobNo + "&source=MEDNTA" +
//                "&message=" + message + "&entityid=1601100000000000352&tempid=" + templateId;

            String smsFinalURL = smsUrl + "?username=" + userName + "&password=" + password + "&type=0&dlr=1&destination="
                + receiverMobNo + "&source=" + source + "&message=" + message + "&entityid=" + entityId + "&tempid=" + templateId;


            logger.info("smsFinalURL ---->{}", smsFinalURL);

            HttpGet httpget = new HttpGet(smsFinalURL);
            httpget.setConfig(config);

//            CloseableHttpResponse response = httpclient.execute(target, httpget);
            CloseableHttpResponse response = httpclient.execute(httpget);

//        String fixieUrl = System.getenv("FIXIE_URL");
//        logger.info("Web hook called ....data : {}", fixieUrl.toString());
//
//        String[] fixieValues = fixieUrl.split("[/(:\\/@)/]+");
//        String fixieUser = fixieValues[1];
//        String fixiePassword = fixieValues[2];
//        String fixieHost = fixieValues[3];
//        int fixiePort = Integer.parseInt(fixieValues[4]);
//
//        CredentialsProvider credsProvider = new BasicCredentialsProvider();
//        credsProvider.setCredentials(
//            new AuthScope(fixieHost, fixiePort),
//            new UsernamePasswordCredentials(fixieUser, fixiePassword));
//        CloseableHttpClient httpclient = HttpClients.custom()
//            .setDefaultCredentialsProvider(credsProvider).build();
//        try {
//            HttpHost proxy = new HttpHost(fixieHost, fixiePort);
//            RequestConfig config = RequestConfig.custom()
//                .setProxy(proxy)
//                .build();
//
////            HttpHost target = new HttpHost("checkip.amazonaws.com", 80, "http");
//
//            String sms = "http://sms6.rmlconnect.net:8080/bulksms/bulksms?username=Medantatrans&password=Medanta1&type=0&dlr=1&destination=8527809821&source=MEDNTA&message=testin,Regards,%20Team%20Medanta&entityid=1601100000000000352&tempid=1007016499836158449";
//
//            HttpGet httpget = new HttpGet(sms);
//            httpget.setConfig(config);
//
////            CloseableHttpResponse response = httpclient.execute(target, httpget);
//            CloseableHttpResponse response = httpclient.execute(httpget);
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
