package org.yaroslaavl.communicationservice.util;

import lombok.experimental.UtilityClass;
import org.yaroslaavl.eventcontract.avro.Notification;

import java.util.Map;

@UtilityClass
public class NotificationStore {

    public static Notification startChat(String candidateId, String fullName) {
        return Notification.newBuilder()
                .setTargetUserId(candidateId)
                .setEntityType("SYSTEM")
                .setNotificationType("EMAIL")
                .setContent("chat_start")
                .setContentVariables(Map.of(
                        "fullName", fullName))
                .build();
    }

    public static Notification videoPin(String candidateId, String fullName) {
        return Notification.newBuilder()
                .setTargetUserId(candidateId)
                .setEntityType("SYSTEM")
                .setNotificationType("EMAIL")
                .setContent("video_pin")
                .setContentVariables(Map.of(
                        "fullName", fullName))
                .build();
    }
}
