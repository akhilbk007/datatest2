package com.alivecor.data.dto.response;

public class MrnPrefixDto {

    private String name;
    private String mrnPrefix;

    public MrnPrefixDto() {
    }

    public MrnPrefixDto(String name, String mrnPrefix) {
        this.name = name;
        this.mrnPrefix = mrnPrefix;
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

    @Override
    public String toString() {
        return "PracticeDto{" +
            "name='" + name + '\'' +
            ", mrnPrefix='" + mrnPrefix + '\'' +
            '}';
    }
}
