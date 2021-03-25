package com.alivecor.utils;

public enum PlanStatus {
    Active, Expire, Future;
    static
    {
        Active.value = "Active";
        Expire.value = "Expire";
        Future.value = "Future";
    }
    private String value;
    public String getValue() {
        return value;
    }

  }