package com.cuahangbansach.cuahangbansach_java.Service;

import com.cuahangbansach.cuahangbansach_java.Model.KHACH;
import com.cuahangbansach.cuahangbansach_java.Repository.GuestIdentityRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class GuestIdentityService {
    @Autowired
    private  GuestIdentityRepository guestIdentityRepository;

    public List<KHACH> getList() {
        return guestIdentityRepository.findAll();
    }

    public KHACH FindByGuest(String Username) {
        return guestIdentityRepository.GetByUsername(Username);
    }

    public KHACH Save(KHACH khach) {
        guestIdentityRepository.save(khach);
        return khach;
    }

//    public  boolean login(String Username, String Password) {
//        Optional<KHACH> khach = guestIdentityRepository.findByTendangnhap(Username);
//        // So sánh mật khẩu (cần mã hóa trong sản phẩm thực tế)
//        return khach.map(value -> value.getMatkhau().equals(Password)).orElse(false);
//    }
}
