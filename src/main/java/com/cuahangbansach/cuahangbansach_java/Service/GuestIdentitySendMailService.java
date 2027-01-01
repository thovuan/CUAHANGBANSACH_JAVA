package com.cuahangbansach.cuahangbansach_java.Service;

import com.cuahangbansach.cuahangbansach_java.Model.KHACH;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class GuestIdentitySendMailService {
    @Autowired
    private BackgroundMailService backgroundMailService;

    public void Register_ChangePassComplete(String to, String subject, KHACH guest, String view) {
        backgroundMailService.send(to, subject, view, Map.of("guest", guest));
    }
}
