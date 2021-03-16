package com.alivecor.remoteclient;


import com.alivecor.data.dto.MedantaPatientInfoDto;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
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

import java.lang.reflect.Type;
import java.net.SocketTimeoutException;

@Component
public class MedantaGetClient {

    private final Logger logger = LoggerFactory.getLogger(MedantaGetClient.class);

    @Value("${alivecor.http.socketTimeOut:6000}")
    private Integer socketTimeOut;
    @Value("${alivecor.http.connectionTimeOut:10000}")
    private Integer connectionTimeOut;
    @Value("${medanta.userid}")
    private String userId;
    @Value("${medanta.password}")
    private String password;
    @Value("${medanta.url}")
    private String url;

    Type type = new TypeToken<MedantaPatientInfoDto>() {
    }.getType();

    public MedantaPatientInfoDto getPatient(String patientUhid) {

        Gson gson = new Gson();
        String uri = "/Patient/GetPatientBasicInformation";
        String patientData = getData(uri, patientUhid);
        //PatientDto patientDto = gson.fromJson(patientData, type);
        //  logger.info("patientDto : {}", patientDto.toString());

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

    public String getData(String uri, String patientUhid) {
        String data = null;
        try (CloseableHttpClient client = HttpClients.createDefault()) {
//            .setDefaultCredentialsProvider(credsProvider).build();) {

            RequestConfig requestConfig = RequestConfig.custom()
//                .setProxy(proxy)
                .setSocketTimeout(socketTimeOut)
                .setConnectTimeout(connectionTimeOut)
                .build();
            HttpGet get = new HttpGet(url + uri);

            get.setConfig(requestConfig);
            //get.setHeader("Accept-Charset", "utf-8");
            //get.setHeader("Content-Type", "application/json;charset=UTF-8");
            get.setHeader("MedHISAPIRead1", userId);
            get.setHeader("MedHISAPIReadPass1", password);
            get.setHeader("MedUHID", patientUhid);
            //get.setHeader("Content-length", "0");
            get.setHeader("Connection", "keep-alive");
          /*  get.setHeader("Authorization", "Basic " + Base64Utils
                    .encodeToString((apiKey + ":").getBytes(UTF_8)));
*/
            logger.info("final url from get data: {}", get.getURI());

            logger.info("http request : " + get.toString());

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
            logger.error("Could not connect to medanta  server : {}", ex.getMessage(), ex);
        }
        return data;
    }

}
