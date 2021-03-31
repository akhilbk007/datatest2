package com.alivecor.remoteclient;

import com.alivecor.data.dto.InterpretationDto;
import com.alivecor.data.dto.MedantaPatientInfoDto;
import com.alivecor.exception.AlivecorException;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.apache.http.HttpEntity;
import org.apache.http.HttpHost;
import org.apache.http.HttpStatus;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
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
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.lang.reflect.Type;
import java.net.SocketTimeoutException;

@Component
public class MedantaGetClient {

    private final Logger logger = LoggerFactory.getLogger(MedantaGetClient.class);

    @Value("${alivecor.http.socketTimeOut:6000}")
    private Integer socketTimeOut;
    @Value("${alivecor.http.connectionTimeOut:7000}")
    private Integer connectionTimeOut;
    @Value("${medanta.userid}")
    private String userId;
    @Value("${medanta.password}")
    private String password;
    @Value("${medanta.url}")
    private String url;
    @Value("${alivecor.isFixieUsed}")
    boolean isFixieUsed;

    Type type = new TypeToken<InterpretationDto>() {
    }.getType();

    public MedantaPatientInfoDto getPatient(String patientUhid) throws IOException {
        Gson gson = new Gson();
        String uri = "/Patient/GetPatientBasicInformation";
        String patientData = getData(uri, patientUhid);

        if (StringUtils.hasLength(patientData)) {
            MedantaPatientInfoDto medantaPatientInfoDto = gson.fromJson(patientData, type);
            if (medantaPatientInfoDto != null) {
                logger.info("patientDto : {}", medantaPatientInfoDto.toString());
                return medantaPatientInfoDto;
            }
            return null;
        } else {
            logger.warn("patientUhid not found in....{}", patientUhid);
            return null;
        }
    }

    public String getData(String uri, String patientUhid) throws IOException {
        String data = null;
        CloseableHttpClient client = null;
        try {
            RequestConfig config;

            if (isFixieUsed) {
                String fixieUrl = System.getenv("FIXIE_URL");
                logger.info("Medanta web client called with fixie url-> : {}", fixieUrl.toString());

                String[] fixieValues = fixieUrl.split("[/(:\\/@)/]+");
                String fixieUser = fixieValues[1];
                String fixiePassword = fixieValues[2];
                String fixieHost = fixieValues[3];
                int fixiePort = Integer.parseInt(fixieValues[4]);

                CredentialsProvider credsProvider = new BasicCredentialsProvider();
                credsProvider.setCredentials(
                    new AuthScope(fixieHost, fixiePort),
                    new UsernamePasswordCredentials(fixieUser, fixiePassword));
                client = HttpClients.custom()
                    .setDefaultCredentialsProvider(credsProvider).build();
                HttpHost proxy = new HttpHost(fixieHost, fixiePort);
                config = RequestConfig.custom()
                    .setProxy(proxy)
                    .setSocketTimeout(socketTimeOut)
                    .setConnectTimeout(connectionTimeOut)
                    .build();
            } else {
                logger.info("Medanta web client called without fixie ");
                client = HttpClients.createDefault();
                config = RequestConfig.custom()
                    .setSocketTimeout(socketTimeOut)
                    .setConnectTimeout(connectionTimeOut)
                    .build();
            }

            HttpGet get = new HttpGet(url + uri);
            get.setConfig(config);
            get.setHeader("Accept-Charset", "utf-8");
            get.setHeader("Content-Type", "application/json;charset=UTF-8");
            get.setHeader("MedHISAPIRead1", userId);
            get.setHeader("MedHISAPIReadPass1", password);
            get.setHeader("MedUHID", patientUhid);
            get.setHeader("Content-length", "0");

            logger.info("final url from get data: {}", get.getURI());
            CloseableHttpResponse response = client.execute(get);
            logger.info("Response status is {}", response.getStatusLine().getStatusCode());
            HttpEntity entity = response.getEntity();

            if (response.getStatusLine().getStatusCode() >= HttpStatus.SC_OK && response.getStatusLine().getStatusCode()
                < HttpStatus.SC_MULTIPLE_CHOICES) {
                data = EntityUtils.toString(entity);
            } else if (response.getStatusLine().getStatusCode() == HttpStatus.SC_NOT_FOUND) {
                throw new AlivecorException(AlivecorException.Reason.NotFound,
                    "Invalid UHID", "Patient with given uhid does not exist");
            } else if (response.getStatusLine().getStatusCode() == HttpStatus.SC_PROXY_AUTHENTICATION_REQUIRED) {
                throw new AlivecorException(AlivecorException.Reason.ProxyAuthentication,
                    "Proxy Authentication", "Proxy Authentication Required");
            } else {
                throw new RuntimeException("Something went wrong!!");
            }
            logger.debug("data----->{}", data);
            return data;
        } catch (SocketTimeoutException ex) {
            logger.warn("Remote server could not respond in {} milliseconds, Error Message:{}", socketTimeOut, ex.getMessage());
        } /*catch (Throwable ex) {
            logger.error("Could not connect to medanta  server : {}", ex.getMessage(), ex);
        } */ finally {
            client.close();
        }
        return data;
    }
}