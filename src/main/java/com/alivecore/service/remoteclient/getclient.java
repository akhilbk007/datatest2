package com.alivecore.service.remoteclient;

import org.apache.http.HttpEntity;
import org.apache.http.HttpStatus;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.net.SocketTimeoutException;


@Component
public class getclient {

    private final Logger logger = LoggerFactory.getLogger(getclient.class);

    @Value("${alivecor.http.socketTimeOut:6000}")
    private Integer socketTimeOut;
    @Value("${alivecor.http.connectionTimeOut:7000}")
    private Integer connectionTimeOut;
    @Value("${alivecor.fetch.url}")
    private String url;

    private String postingUrl;

    public String getPatient(String patientId) {
        String uri = "patients/" + patientId;
        String patinetData = getData(uri);
        logger.info("Response : {}", patinetData);
        if (!StringUtils.isEmpty(patinetData)) {
            return patinetData;
        } else {
            logger.warn("patientId not found in....{}", patientId);
            return null;
        }
    }

    public String getData(String uri) {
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
            logger.info("final url from get data: {}", get.getURI());
            CloseableHttpResponse response = client.execute(get);
            logger.info("Response status is {}", response.getStatusLine().getStatusCode());
            HttpEntity entity = response.getEntity();

            if (response.getStatusLine().getStatusCode() == HttpStatus.SC_OK) {
                data = EntityUtils.toString(entity);
            }
            logger.debug("data----->{}", data);
            return data;
        } catch (SocketTimeoutException ex) {
            logger.warn("Remote server could not respond in {} milliseconds, Error Message:{}", socketTimeOut, ex.getMessage());
        } catch (Throwable ex) {
            logger.error("Could not connect to GPS error service: {}", ex.getMessage(), ex);
        }
        return data;
    }
}