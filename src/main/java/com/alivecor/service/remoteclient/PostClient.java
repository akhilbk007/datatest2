package com.alivecor.service.remoteclient;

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

    public String postData(String uri, List<NameValuePair> params) {

        String data = null;

        try (CloseableHttpClient client = HttpClients.createDefault()) {

            RequestConfig requestConfig = RequestConfig.custom()
//                .setProxy(proxy)
                .setSocketTimeout(socketTimeOut)
                .setConnectTimeout(connectionTimeOut)
                .build();
            HttpPost httpPost = new HttpPost(url + uri);

            httpPost.setConfig(requestConfig);
            httpPost.setHeader("Accept-Charset", "utf-8");
            httpPost.setHeader("Accept", "application/json;charset=UTF-8");

            httpPost.setHeader("Authorization", "Basic " + Base64Utils
                .encodeToString((apiKey + ":").getBytes(UTF_8)));

            logger.info("final url from post data: {}", httpPost.getURI());

            httpPost.setEntity(new UrlEncodedFormEntity(params));

            CloseableHttpResponse response = client.execute(httpPost);

            HttpEntity entity = response.getEntity();

            logger.info("Status --> {}", response.getStatusLine().toString());
            logger.info("Response --> {}", response.toString());

            if (response.getStatusLine().getStatusCode() == HttpStatus.SC_OK) {
                data = EntityUtils.toString(entity);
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

    public void createKardiaPatient(String mrn,String mobile,String email,String dob) {

        logger.info("Inside create kardia patient client --->{}", mrn,mobile,email,dob);
        String uri = "patients";
        List<NameValuePair> params = new ArrayList<>();
        params.add(new BasicNameValuePair("mrn", mrn));
        params.add(new BasicNameValuePair("dob", dob));
        params.add(new BasicNameValuePair("email", email));
        params.add(new BasicNameValuePair("phone", mobile));

        logger.info("Inside create kardia patient client --->{}", params);


      /*  params.add(new BasicNameValuePair("firstname", "Test"));
        params.add(new BasicNameValuePair("lastname", "Pat2"));
        params.add(new BasicNameValuePair("sex", "1"));
*/
        String response = postData(uri, params);
        logger.info("Inside create kardia patient client --->{}", response);

        if (StringUtils.hasLength(response)) {
            logger.info("Kardia's Create Patient Response ---> {}", response);
        }
    }

    public void createKardiaMobileUser() {
        String uri = "users";
        List<NameValuePair> params = new ArrayList<>();
        params.add(new BasicNameValuePair("email", "test@gmail.com"));
        params.add(new BasicNameValuePair("password", "12345678"));
        params.add(new BasicNameValuePair("countryCode", "IN"));
        params.add(new BasicNameValuePair("patientId", "Nk3AvUpEUKFh2wymUTT3c9dbsnphtzhh"));

        String response = postData(uri, params);

        if (StringUtils.hasLength(response)) {
            logger.info("Kardia's create mobile user Response ---> {}", response);
        }
    }
//    ################################


    public List<NameValuePair> postDataKpro(String uri, List<NameValuePair> params) {

        List<NameValuePair> data = params;

        try (CloseableHttpClient client = HttpClients.createDefault()) {

            RequestConfig requestConfig = RequestConfig.custom()
//                .setProxy(proxy)
                    .setSocketTimeout(socketTimeOut)
                    .setConnectTimeout(connectionTimeOut)
                    .build();
            HttpPost httpPost = new HttpPost(url + uri);

            httpPost.setConfig(requestConfig);
            httpPost.setHeader("Accept-Charset", "utf-8");
            httpPost.setHeader("Accept", "application/json;charset=UTF-8");

            httpPost.setHeader("Authorization", "Basic " + Base64Utils
                    .encodeToString((apiKey + ":").getBytes(UTF_8)));

            logger.info("final url from post data: {}", httpPost.getURI());

            httpPost.setEntity(new UrlEncodedFormEntity(params));

            CloseableHttpResponse response = client.execute(httpPost);

            HttpEntity entity = response.getEntity();

            logger.info("Status --> {}", response.getStatusLine().toString());
            logger.info("Response --> {}", response.toString());

           /* if (response.getStatusLine().getStatusCode() == HttpStatus.SC_OK) {
                data = EntityUtils.toString(entity);
            }*/
            logger.debug("data----->{}", data);
            return data;
        } catch (SocketTimeoutException ex) {
            logger.warn("Remote server could not respond in {} milliseconds, Error Message:{}", socketTimeOut, ex.getMessage());
        } catch (Throwable ex) {
            logger.error("Could not connect to kardia pro server : {}", ex.getMessage(), ex);
        }
        return data;
    }

    public void createKardiaPatientKpro(String mrn,String mobile,String email,String dob) {

        logger.info("Inside create kardia patient client --->{}", mrn,mobile,email,dob);
        String uri = "patients";
        List<NameValuePair> params = new ArrayList<>();
        params.add(new BasicNameValuePair("mrn", mrn));
        params.add(new BasicNameValuePair("dob", dob));
        params.add(new BasicNameValuePair("email", email));
        params.add(new BasicNameValuePair("phone", mobile));

        logger.info("Inside create kardia patient client --->{}", params);


      /*  params.add(new BasicNameValuePair("firstname", "Test"));
        params.add(new BasicNameValuePair("lastname", "Pat2"));
        params.add(new BasicNameValuePair("sex", "1"));
*/
        List<NameValuePair> response = postDataKpro(uri, params);
        logger.info("Inside create kardia patient client --->{}", response);

        if (StringUtils.hasLength(String.valueOf(response))) {
            logger.info("Kardia's Create Patient Response ---> {}", response);
        }
    }

}
