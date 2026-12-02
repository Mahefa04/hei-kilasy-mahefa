package hei.school;

import org.springframework.stereotype.Service;

@Service
public class MockSmsService implements SmsService {
/*
    @Override
    public void send(String phoneNumber, String message) {
        System.out.println("[SMS] " + phoneNumber + " : " + message);
    }
*/
    @Override
    public void send(String phoneNumber, String message) {
        throw new RuntimeException("SMS provider unavailable");
    }
}
