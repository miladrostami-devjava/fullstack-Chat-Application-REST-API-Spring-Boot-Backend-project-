package com.onlinechat.exception;

import javax.swing.plaf.PanelUI;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.PropertyResourceBundle;
import java.util.ResourceBundle;

    /**
     * 🔧 ErrorMessage Loader
     *
     * 🇬🇧 Loads error messages from resource file (error_message.properties)
     * 🇮🇷 این کلاس تمام پیام‌های خطا را از فایل error_message.properties می‌خواند
     * و در سطح پروژه قابل دسترسی می‌سازد.
     */
public class ErrorMessage {





        private static final ResourceBundle resourceBundle;



        public static final String INPUT_VALUE_IS_INVALID;













        // 🔹 General Errors
        public static final String INTERNAL_ERROR;
        public static final String INVALID_REQUEST;
        public static final String NOT_FOUND;
        public static final String ACCESS_DENIED;

        // 🔹 Chat Module
        public static final String MESSAGE_SEND_ERROR;
        public static final String RECEIVER_NOT_FOUND;
        public static final String INVALID_CHAT_INPUT;
        public static final String CHAT_SERVER_UNAVAILABLE;

        static {
            resourceBundle = loadMessages();



            // General
            INPUT_VALUE_IS_INVALID= resourceBundle.getString("GE.Error_1");




            INTERNAL_ERROR = resourceBundle.getString("GE.Error1");
            INVALID_REQUEST = resourceBundle.getString("GE.Error2");
            NOT_FOUND = resourceBundle.getString("GE.Error3");
            ACCESS_DENIED = resourceBundle.getString("GE.Error4");

            // Chat
            MESSAGE_SEND_ERROR = resourceBundle.getString("CH.Error1");
            RECEIVER_NOT_FOUND = resourceBundle.getString("CH.Error2");
            INVALID_CHAT_INPUT = resourceBundle.getString("CH.Error3");
            CHAT_SERVER_UNAVAILABLE = resourceBundle.getString("CH.Error4");
        }

        private static ResourceBundle loadMessages() {
            try (InputStream inputStream = ErrorMessage.class.getClassLoader()
                    .getResourceAsStream("error_message.properties")) {
                if (inputStream == null)
                    throw new FileNotFoundException("error_message.properties not found!");
                return new PropertyResourceBundle(
                        new InputStreamReader(inputStream, StandardCharsets.UTF_8)
                );
            } catch (IOException e) {
                throw new RuntimeException("Failed to load error messages.", e);
            }
        }


        public static String get(String key) {
            try {
                return resourceBundle.getString(key);
            } catch (Exception e) {
                return key; // fallback
            }
        }
    }



