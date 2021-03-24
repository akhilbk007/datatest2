package com.alivecor.remoteclient;

import com.alivecor.data.dto.PatientDto;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.apache.http.HttpEntity;
import org.apache.http.HttpStatus;
import org.apache.http.NameValuePair;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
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
public class PostClient {

    private final Logger logger = LoggerFactory.getLogger(PostClient.class);

    @Value("${alivecor.http.socketTimeOut:6000}")
    private Integer socketTimeOut;
    @Value("${alivecor.http.connectionTimeOut:7000}")
    private Integer connectionTimeOut;
    @Value("${alivecor.apikey}")
    private String apiKey;
    @Value("${alivecor.fetch.url}")
    private String url;

    public String postData(String uri, List<NameValuePair> paramList) {
        String data = null;
        try (CloseableHttpClient client = HttpClients.createDefault()) {
            RequestConfig requestConfig = RequestConfig.custom()
                .setSocketTimeout(socketTimeOut)
                .setConnectTimeout(connectionTimeOut)
                .build();

            HttpPost httpPost = new HttpPost(url + uri);
            httpPost.setConfig(requestConfig);
            httpPost.setHeader("Accept-Charset", "utf-8");
            httpPost.setHeader("Accept", "application/json;charset=UTF-8");
            httpPost.setHeader("Authorization", "Basic " + Base64Utils.encodeToString((apiKey + ":")
                .getBytes(UTF_8)));

            if (paramList != null && paramList.size() > 0) {
                httpPost.setEntity(new UrlEncodedFormEntity(paramList));
            }

            logger.info("final url from post data: {}", httpPost.getURI());

            CloseableHttpResponse response = client.execute(httpPost);
            HttpEntity entity = response.getEntity();

            logger.info("Response --> {}", response.toString());
            logger.info("Status Line --> {}, Status Code --> {}", response.getStatusLine(), response.getStatusLine().
                getStatusCode());

            if (response.getStatusLine().getStatusCode() >= HttpStatus.SC_OK && response.getStatusLine().getStatusCode()
                < HttpStatus.SC_MULTIPLE_CHOICES) {
                data = EntityUtils.toString(entity);
                data = StringUtils.hasLength(data) ? data : "Success";
            }
            logger.debug("data----->{}", data);
            return data;
        } catch (SocketTimeoutException ex) {
            logger.warn("Remote server could not respond in {} milliseconds, Error Message:{}", socketTimeOut, ex.getMessage());
        } catch (Throwable ex) {
            logger.error("Could not connect to kardia pro server : {}", ex.getMessage(), ex);
        }
        return data;
    }

    public PatientDto createKardiaPatient(String mrn, String email, String dob, String firstName, String lastName,
                                          String sex) {
        logger.info("Inside create kardia patient client --->{}, {}, {}, {}, {}, {}", mrn, email, dob, firstName,
            lastName, sex);
        String uri = "patients";
        Type type = new TypeToken<PatientDto>() {
        }.getType();
        Gson gson = new Gson();

        List<NameValuePair> params = new ArrayList<>();
        params.add(new BasicNameValuePair("mrn", mrn));
        params.add(new BasicNameValuePair("dob", dob));
        params.add(new BasicNameValuePair("email", email));
        params.add(new BasicNameValuePair("firstname", firstName));
        params.add(new BasicNameValuePair("lastname", lastName));
        params.add(new BasicNameValuePair("sex", sex));

        logger.info("Inside create kardia patient client --->{}", params);

        String response = postData(uri, params);
        logger.info("Inside create kardia patient client --->{}", response);

        if (StringUtils.hasLength(response)) {
            PatientDto patientDto = gson.fromJson(response, type);
            if (patientDto != null) {
                logger.info("patientDto : {}", patientDto.toString());
                return patientDto;
            } else {
                return null;
            }
        } else {
            return null;
        }
    }

    public String createKardiaMobileUser(String email, String password, String countryCode, String patientId) {
        String uri = "users";
        List<NameValuePair> params = new ArrayList<>();
        params.add(new BasicNameValuePair("email", email));
        params.add(new BasicNameValuePair("password", password));
        params.add(new BasicNameValuePair("countryCode", countryCode));
        params.add(new BasicNameValuePair("patientId", patientId));

        String response = postData(uri, params);

        if (StringUtils.hasLength(response)) {
            logger.info("Kardia's create mobile user Response ---> {}", response);
            return response;
        } else {
            logger.warn("Couldn't create Kardia Mobile User");
            return null;
        }
    }

    public String disconnectPatient(String patientId) {
        String uri = "patients/" + patientId + "/disconnect";
        String response = postData(uri, null);
        if (StringUtils.hasLength(response)) {
            logger.info("Kardia's Disconnect Patient response Response ---> {}", response);
            return response;
        } else {
            logger.warn("Couldn't Disconnect Kardia User");
            return null;
        }
    }
//
//    public String postData(String uri) {
//        String data = null;
//
//        try (CloseableHttpClient client = HttpClients.createDefault()) {
//            RequestConfig requestConfig = RequestConfig.custom()
////                .setProxy(proxy)
//                .setSocketTimeout(socketTimeOut)
//                .setConnectTimeout(connectionTimeOut)
//                .build();
//            HttpPost httpPost = new HttpPost(url + uri);
//
//            httpPost.setConfig(requestConfig);
//            httpPost.setHeader("Accept-Charset", "utf-8");
//            httpPost.setHeader("Accept", "application/json;charset=UTF-8");
//
//            httpPost.setHeader("Authorization", "Basic " + Base64Utils
//                .encodeToString((apiKey + ":").getBytes(UTF_8)));
//
//            logger.info("final url from post data: {}", httpPost.getURI());
//
//            CloseableHttpResponse response = client.execute(httpPost);
//            HttpEntity entity = response.getEntity();
//
//            logger.info("Response --> {}", response.toString());
//            logger.info("Status Line --> {}", response.getStatusLine());
//            logger.info("Status Code --> {}", response.getStatusLine().getStatusCode());
//
//            if (response.getStatusLine().getStatusCode() >= HttpStatus.SC_OK || response.getStatusLine().getStatusCode()
//                < HttpStatus.SC_MULTIPLE_CHOICES) {
//                logger.info("Inside if");
//                data = EntityUtils.toString(entity);
//            }
//            logger.debug("data----->{}", data);
//            return data;
//        } catch (SocketTimeoutException ex) {
//            logger.warn("Remote server could not respond in {} milliseconds, Error Message:{}", socketTimeOut, ex.getMessage());
//        } catch (Throwable ex) {
//            logger.error("Could not connect to kardia pro server : {}", ex.getMessage(), ex);
//        }
//        return data;
//    }
}