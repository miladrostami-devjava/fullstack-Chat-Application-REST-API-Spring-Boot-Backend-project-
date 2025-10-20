//package com.onlinechat.exception;
//
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestBody;
//
//public class error_info {
//    @PostMapping("/send")
//    public ResponseEntity<ApiResponse<String>> sendMessage(@RequestBody ChatMessageDto dto) {
//        try {
//            chatService.sendMessage(dto);
//            return ResponseEntity.ok(ApiResponse.success("Message sent successfully"));
//        } catch (UserNotFoundException e) {
//            throw new CustomException(ErrorMessage.RECEIVER_NOT_FOUND, e);
//        } catch (Exception e) {
//            throw new CustomException(ErrorMessage.MESSAGE_SEND_ERROR, e);
//        }
//    }
//
//}
//
//
//{
//        "success": false,
//        "errors": [
//        {
//        "code": "CUSTOM_ERROR",
//        "message": "کاربر گیرنده یافت نشد"
//        }
//        ],
//        "timestamp": "2025-10-17T22:45:21.320"
//        }
//
//
//
