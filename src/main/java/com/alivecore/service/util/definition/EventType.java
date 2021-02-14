package com.alivecore.service.util.definition;

public enum EventType {


    PARTICIPANT_CONNECTED, PARTICIPANT_DISCONNECTED, NEW_RECORDING, NEW_INTERPRETATION, OTHER,NEW_VENDORSPECIFICINTERPRETATION;


    static {
        PARTICIPANT_CONNECTED.value = "participantConnected";
        PARTICIPANT_DISCONNECTED.value = "participantDisconnected";
        NEW_RECORDING.value = "newRecording";
        NEW_VENDORSPECIFICINTERPRETATION.value = "newVendorSpecificInterpretation";

        OTHER.value = "other";

    }

    private String value;

    public String getValue() {
        return value;
    }

    public static EventType getEnumByValue(String eventTypeValue) {
        switch (eventTypeValue) {
            case "participantConnected":
                return EventType.PARTICIPANT_CONNECTED;
            case "participantDisconnected":
                return EventType.PARTICIPANT_DISCONNECTED;
            case "newRecording":
                return EventType.NEW_RECORDING;
            case "newInterpretation":
                return EventType.NEW_INTERPRETATION;

            case "newVendorSpecificInterpretation":
                return EventType.NEW_VENDORSPECIFICINTERPRETATION;
            default:
                return EventType.OTHER;
        }
    }
}
