package com.alivecor.data.db.model;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "practice")
public class Practice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String mrnPrefix;
    private String emergencyNumber;
    private String helplineNumber;
    private String apiKey;
    private String teamId;
    private String bccEmails;
    private boolean isBccEnabled;
    private String secondarySmsPhone;

    public Practice() {
    }

    public Practice(Long id, String name, String mrnPrefix, String emergencyNumber,
                    String helplineNumber, String apiKey, String teamId, String bccEmails,
                    boolean isBccEnabled, String secondarySmsPhone) {
        this.id = id;
        this.name = name;
        this.mrnPrefix = mrnPrefix;
        this.emergencyNumber = emergencyNumber;
        this.helplineNumber = helplineNumber;
        this.apiKey = apiKey;
        this.teamId = teamId;
        this.bccEmails = bccEmails;
        this.isBccEnabled = isBccEnabled;
        this.secondarySmsPhone = secondarySmsPhone;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getMrnPrefix() {
        return mrnPrefix;
    }

    public void setMrnPrefix(String mrnPrefix) {
        this.mrnPrefix = mrnPrefix;
    }

    public String getEmergencyNumber() {
        return emergencyNumber;
    }

    public void setEmergencyNumber(String emergencyNumber) {
        this.emergencyNumber = emergencyNumber;
    }

    public String getHelplineNumber() {
        return helplineNumber;
    }

    public void setHelplineNumber(String helplineNumber) {
        this.helplineNumber = helplineNumber;
    }

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public String getTeamId() {
        return teamId;
    }

    public void setTeamId(String teamId) {
        this.teamId = teamId;
    }

    public String getBccEmails() {
        return bccEmails;
    }

    public void setBccEmails(String bccEmails) {
        this.bccEmails = bccEmails;
    }

    public boolean isBccEnabled() {
        return isBccEnabled;
    }

    public void setBccEnabled(boolean bccEnabled) {
        isBccEnabled = bccEnabled;
    }

    public String getSecondarySmsPhone() {
        return secondarySmsPhone;
    }

    public void setSecondarySmsPhone(String secondarySmsPhone) {
        this.secondarySmsPhone = secondarySmsPhone;
    }

    @Override
    public String toString() {
        return "Practice{" +
            "id=" + id +
            ", name='" + name + '\'' +
            ", mrnPrefix='" + mrnPrefix + '\'' +
            ", emergencyNumber='" + emergencyNumber + '\'' +
            ", helplineNumber='" + helplineNumber + '\'' +
            ", apiKey='" + apiKey + '\'' +
            ", teamId='" + teamId + '\'' +
            ", bccEmails='" + bccEmails + '\'' +
            ", isBccEnabled=" + isBccEnabled +
            ", secondarySmsPhone='" + secondarySmsPhone + '\'' +
            '}';
    }
}
