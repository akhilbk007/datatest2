package com.alivecor.remoteclient;

import com.alivecor.data.dto.ApiKeyDto;
import com.alivecor.data.dto.DeviceInfoDto;
import com.alivecor.data.dto.EcgDto;
import com.alivecor.data.dto.PatientDto;
import com.alivecor.data.dto.TeamDto;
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

    @Value("${alivecor.http.socketTimeOut:10000}")
    private Integer socketTimeOut;
    @Value("${alivecor.http.connectionTimeOut:11000}")
    private Integer connectionTimeOut;
    @Value("${alivecor.apikey}")
    private String apiKeyGgn;
    @Value("${alivecor.fetch.url}")
    private String url;

    Type type = new TypeToken<PatientDto>() {
    }.getType();

    public PatientDto getPatient(String patientId) {
        Gson gson = new Gson();
        String uri = "patients/" + patientId;
        String patientData = getData(uri, apiKeyGgn);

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


    public DeviceInfoDto getDeviceInfo(String recordingId, String apiKey) {
        Type type = new TypeToken<EcgDto>() {
        }.getType();
        Gson gson = new Gson();
        String uri = "recordings/" + recordingId;
        String ecgData = getData(uri, apiKey);

        if (StringUtils.hasLength(ecgData)) {
            EcgDto ecgDto = gson.fromJson(ecgData, type);
            if (ecgDto != null) {
                return ecgDto.getDeviceInfo() != null ? ecgDto.getDeviceInfo() : null;
            }
            logger.warn("Device info not found in ecg object");
            return null;
        } else {
            logger.warn("recordingId not found in.....{}", recordingId);
            return null;
        }
    }

    public TeamDto getTeam(String apiKey) {
//        Gson gson = new Gson();
//        String uri = "team";
//        String teamData = getData(uri, apiKey);
//
//        if (StringUtils.hasLength(teamData)) {
//            TeamDto teamDto = gson.fromJson(teamData, type);
//            if (teamDto != null) {
//                logger.info("teamDto : {}", teamDto.toString());
//                return teamDto;
//            }
//            return null;
//        } else {
//            logger.warn("teamId not found");
//            return null;
//        }
        return new TeamDto("dGekKZt9C3CvysIjuhC7c8t7j6edux9o", "Medanta");
    }

    public String getData(String uri, String apiKey) {
        String data = null;
        try (CloseableHttpClient client = HttpClients.createDefault()) {

            RequestConfig requestConfig = RequestConfig.custom()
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

            RequestConfig requestConfig = RequestConfig.custom()
                .setSocketTimeout(socketTimeOut)
                .setConnectTimeout(connectionTimeOut)
                .build();
            HttpPost post = new HttpPost(url + uri);

            post.setConfig(requestConfig);
            post.setHeader("Accept-Charset", "utf-8");

            List<NameValuePair> urlParameters = new ArrayList<>();
            urlParameters.add(new BasicNameValuePair("email", name));
            urlParameters.add(new BasicNameValuePair("password", password));
            post.setEntity(new UrlEncodedFormEntity(urlParameters));

            logger.info("final url from get data: {}", post.getURI());
            CloseableHttpResponse response = client.execute(post);
            logger.info("Response status is {}", response.getStatusLine().getStatusCode());
            HttpEntity entity = response.getEntity();

            if (response.getStatusLine().getStatusCode() == HttpStatus.SC_OK) {
                data = EntityUtils.toString(entity);
            }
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