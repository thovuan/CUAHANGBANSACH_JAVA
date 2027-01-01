package com.cuahangbansach.cuahangbansach_java.Service;

import com.cuahangbansach.cuahangbansach_java.Model.NHANVIEN;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class StaffIdentitySendMailService {
    @Autowired
    private BackgroundMailService backgroundMailService;

    public void Register_ChangePassComplete(String to, String subject, NHANVIEN nv, String view) {
        backgroundMailService.send(to, subject, view, Map.of("nv", nv));
    }
}
