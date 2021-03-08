package com.alivecor.service.remoteclient;

import com.alivecor.service.data.db.dto.Ecg;
import com.alivecor.service.data.dto.ApiKeyDto;
import com.alivecor.service.data.dto.DeviceInfoDto;
import com.alivecor.service.data.dto.PatientDto;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.apache.http.HttpEntity;
import org.apache.http.HttpStatus;
import org.apache.http.NameValuePair;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.util.EntityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.Base64Utils;
import org.springframework.util.StringUtils;

import java.lang.reflect.Type;
import java.net.SocketTimeoutException;
import java.util.ArrayList;
import java.util.List;

import static java.nio.charset.StandardCharsets.UTF_8;


@Component
public class GetClient {

    private final Logger logger = LoggerFactory.getLogger(GetClient.class);

    @Value("${alivecor.http.socketTimeOut:6000}")
    private Integer socketTimeOut;
    @Value("${alivecor.http.connectionTimeOut:7000}")
    private Integer connectionTimeOut;
    @Value("${alivecor.apikey}")
    private String apiKey;
    @Value("${alivecor.fetch.url}")
    private String url;

    Type type = new TypeToken<PatientDto>() {
    }.getType();

    public PatientDto getPatient(String patientId) {
        Gson gson = new Gson();
        String uri = "patients/" + patientId;
        String patientData = getData(uri);
        //PatientDto patientDto = gson.fromJson(patientData, type);
        //  logger.info("patientDto : {}", patientDto.toString());

        if (StringUtils.hasLength(patientData)) {
            PatientDto patientDto = gson.fromJson(patientData, type);
            if (patientDto != null) {
                logger.info("patientDto : {}", patientDto.toString());
                return patientDto;
            }
            return null;
        } else {
            logger.warn("patientId not found in....{}", patientId);
            return null;
        }
    }


    public DeviceInfoDto getDeviceInfo(String recordingId) {
        Type type = new TypeToken<Ecg>() {
        }.getType();
        Gson gson = new Gson();
        String uri = "recordings/" + recordingId;
        String ecgData = getData(uri);

        if (StringUtils.hasLength(ecgData)) {
            Ecg ecgDto = gson.fromJson(ecgData, type);

            if (ecgDto != null) {
//                logger.info("ecgDto : {}", ecgDto.toString());
                return ecgDto.getDeviceInfo() != null ? ecgDto.getDeviceInfo() : null;
            }
            logger.warn("Device info not found in ecg object");
            return null;
        } else {
            logger.warn("recordingId not found in.....{}", recordingId);
            return null;
        }
    }

    public String getData(String uri) {
        String data = null;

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

//        try (CloseableHttpClient client = HttpClients.custom()
//            .setDefaultCredentialsProvider(credsProvider).build();) {
//            HttpHost proxy = new HttpHost(fixieHost, fixiePort);

//        CredentialsProvider credsProvider = new BasicCredentialsProvider();
//        UsernamePasswordCredentials credentials
//            = new UsernamePasswordCredentials("Authorization", "55c2c173-7bb3-4528-b8df-4b2ff778cdc4");
//        credsProvider.setCredentials(AuthScope.ANY, credentials);


        try (CloseableHttpClient client = HttpClients.createDefault()) {
//            .setDefaultCredentialsProvider(credsProvider).build();) {

            RequestConfig requestConfig = RequestConfig.custom()
//                .setProxy(proxy)
                .setSocketTimeout(socketTimeOut)
                .setConnectTimeout(connectionTimeOut)
                .build();
            HttpGet get = new HttpGet(url + uri);

            get.setConfig(requestConfig);
            get.setHeader("Accept-Charset", "utf-8");
            get.setHeader("Content-Type", "application/json;charset=UTF-8");

            get.setHeader("Authorization", "Basic " + Base64Utils
                .encodeToString((apiKey + ":").getBytes(UTF_8)));

            logger.info("final url from get data: {}", get.getURI());
            CloseableHttpResponse response = client.execute(get);
            logger.info("Response status is {}", response.getStatusLine().getStatusCode());
            HttpEntity entity = response.getEntity();

            if (response.getStatusLine().getStatusCode() == HttpStatus.SC_OK) {
                data = EntityUtils.toString(entity);
            }
//            logger.debug("data----->{}", data);
            return data;
        } catch (SocketTimeoutException ex) {
            logger.warn("Remote server could not respond in {} milliseconds, Error Message:{}", socketTimeOut, ex.getMessage());
        } catch (Throwable ex) {
            logger.error("Could not connect to kardia pro server : {}", ex.getMessage(), ex);
        }
        return data;
    }

    public ApiKeyDto postAuth(String name, String password) {
        String uri = "apikey";
        String data = postData(uri, name, password);
        Type type = new TypeToken<ApiKeyDto>() {
        }.getType();
        Gson gson = new Gson();
        ApiKeyDto apiKeyDto = new ApiKeyDto();
        if (StringUtils.hasLength(data)) {
            apiKeyDto = gson.fromJson(data, type);
        }

        return apiKeyDto;

    }

    private String postData(String uri, String name, String password) {
        String data = null;
        try (CloseableHttpClient client = HttpClients.createDefault()) {
//            .setDefaultCredentialsProvider(credsProvider).build();) {

            RequestConfig requestConfig = RequestConfig.custom()
//                .setProxy(proxy)
                .setSocketTimeout(socketTimeOut)
                .setConnectTimeout(connectionTimeOut)
                .build();
            HttpPost post = new HttpPost(url + uri);

            post.setConfig(requestConfig);
            post.setHeader("Accept-Charset", "utf-8");
//            post.setHeader("Content-Type", "application/json;charset=UTF-8");

//            postData postData = new postData(name, password);
//            logger.info("post data : {}", postData.toString());
//            StringEntity stringEntity = new StringEntity(String.valueOf(postData), "UTF-8");

            List<NameValuePair> urlParameters = new ArrayList<>();
            urlParameters.add(new BasicNameValuePair("email", name));
            urlParameters.add(new BasicNameValuePair("password", password));
            post.setEntity(new UrlEncodedFormEntity(urlParameters));

//            stringEntity.setContentType("application/json");
//            post.setEntity(stringEntity);

            logger.info("final url from get data: {}", post.getURI());
            CloseableHttpResponse response = client.execute(post);
            logger.info("Response status is {}", response.getStatusLine().getStatusCode());
            HttpEntity entity = response.getEntity();

            if (response.getStatusLine().getStatusCode() == HttpStatus.SC_OK) {
                data = EntityUtils.toString(entity);
            }
            logger.debug("Post data----->{}", data);
            return data;
        } catch (SocketTimeoutException ex) {
            logger.warn("Remote server could not respond in {} milliseconds, Error Message:{}", socketTimeOut, ex.getMessage());
        } catch (Throwable ex) {
            logger.error("Could not connect to kardia pro server : {}", ex.getMessage(), ex);
        }
        return data;

    }

    private static class postData {
        String email;
        String password;

        public postData(String email, String password) {
            this.email = email;
            this.password = password;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }

        @Override
        public String toString() {
            return "postData{" +
                "email='" + email + '\'' +
                ", password='" + password + '\'' +
                '}';
        }
    }
}