package com.onlinechat.logging;

import com.onlinechat.exception.ErrorMessage;

import java.util.ArrayList;
import java.util.List;

public class MessageFactory {
    // input: ["ES.Error1","param2"] or codes
    public static List<BusinessError> get(String[] msgs) {
        List<BusinessError> result = new ArrayList<>();
        if (msgs == null) return result;
        for (String m : msgs) {
            if (m == null || m.isBlank()) continue;
            String code = m.trim();
            String text = ErrorMessage.get(code);
            result.add(new BusinessError(code, text, null));
        }
        return result;
    }
}
