package com.cuahangbansach.cuahangbansach_java.Service;

import com.cuahangbansach.cuahangbansach_java.Model.KHACH;
import com.cuahangbansach.cuahangbansach_java.Model.THE;
import com.cuahangbansach.cuahangbansach_java.Repository.CardRepository;
import com.cuahangbansach.cuahangbansach_java.Repository.PromotionRepository;

import com.cuahangbansach.cuahangbansach_java.Model.CHITIETDATHANG;
import com.cuahangbansach.cuahangbansach_java.Model.PHIEUMUAHANG;
import com.cuahangbansach.cuahangbansach_java.Model.SACH;
import com.cuahangbansach.cuahangbansach_java.Repository.DetailSCRepository;
import com.cuahangbansach.cuahangbansach_java.Repository.ShoppingCartRepository;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ShoppingCartService {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private ShoppingCartRepository shoppingCartRepository;

    @Autowired
    private QLSACHService qlsachService;

    @Autowired
    private DetailSCRepository scRepository;

    @Autowired
    private PromotionRepository promotionRepository;

    @Autowired
    private CardRepository cardRepository;

    @Autowired
    EntityManager entityManager;


    public List<PHIEUMUAHANG> GetList() {
        return shoppingCartRepository.findAll();
    }

    public List<CHITIETDATHANG> GetSCList() {return scRepository.findAll();}

    public List<List<Object>> CartRevenue() {
        List<List<Object>> data = new ArrayList<>();
        //List<PHIEUMUAHANG> listDHbyYear = revenueStatisticsRepository.getRevenueStatisticsByYear(2024);
        long Totalcost = 0;
        for (int i =1 ; i<=12; i++) {

            List<Object> sub = new ArrayList<>();

            sub.add(i);
            sub.add(shoppingCartRepository.Revenue(i, 2024).size());
            data.add(sub);
        }

        System.out.println(data);
        return data;
    }

    public List<PHIEUMUAHANG> GetListByGuestId(String guestId) {
        return shoppingCartRepository.GetPMHByGuestId(guestId);
    }

    public List<PHIEUMUAHANG> GetList2(String id) {
        return shoppingCartRepository.GetPMHById2(id);
    }

    public PHIEUMUAHANG GetDH(String id) {
        return shoppingCartRepository.GetDH(id);
    }

    public PHIEUMUAHANG GetSCDetail(String id) {
        PHIEUMUAHANG pmh = shoppingCartRepository.GetPMHById(id);
        if (pmh != null) {
            pmh.dsSach = new ArrayList<SACH>();
            List<CHITIETDATHANG> ctdh = scRepository.GetListDHId(pmh.getMaphieumuahang());

            for(CHITIETDATHANG dh : ctdh) {
                SACH hon = qlsachService.GetSachById(dh.getMasach().getMasach());

                if (hon != null) {
                    hon.setSoluongmua(dh.getSoluongmua());
                    hon.setThanhtien((long) hon.getDongia() * dh.getSoluongmua());
                    pmh.setDHTotal(pmh.getDHTotal());
                    pmh.dsSach.add(hon);
                }
            }
            return pmh;
        }
        return null;
    }

    public PHIEUMUAHANG GetPMHById(String id) {
        return shoppingCartRepository.GetPMHById(id);
    }

    public CHITIETDATHANG GetCHHById(String DHId, String HonId) {
        //return scRepository.GetId(new CHITIETDATHANGKey(DHId, HonId)).orElse(null);
        return scRepository.GetId(DHId, HonId);
    }

    public PHIEUMUAHANG TrackingCart(String id, String email) {
        return shoppingCartRepository.TrackingCart(id, email);
    }

    public PHIEUMUAHANG Create(PHIEUMUAHANG phieumuahang) {

        return shoppingCartRepository.save(phieumuahang);
    }

    //dat so luong cua 1 cuon sach trong don va tinh lai tong tien
    @Transactional
    public void SetBookQuantity(String DHId, String HonId, int sl) {
        if (sl < 1) throw new IllegalArgumentException("So luong mua phai tu 1");
        scRepository.SetQuantity(DHId, HonId, sl);
        shoppingCartRepository.UpdateTotal(DHId);
    }

    public void Delete(PHIEUMUAHANG phieumuahang) {
        shoppingCartRepository.delete(phieumuahang);
    }

    @Transactional
    public void DeleteBook(String DHId, String HonId) {
        scRepository.DeleteBook(DHId, HonId);
        shoppingCartRepository.UpdateTotal(DHId);
    }

    //tinh lai tong tien tu chi tiet don hang (chi ap dung cho don chua xac nhan)
    public void UpdateTotal(String id) {
        shoppingCartRepository.UpdateTotal(id);
    }

    //xac nhan don hang: moi buoc cung thanh cong hoac cung huy
    @Transactional
    public PHIEUMUAHANG ConfirmOrder(PHIEUMUAHANG form, String promoCode) {
        String id = form.getMaphieumuahang();
        shoppingCartRepository.UpdateTotal(id);
        if (shoppingCartRepository.MarkConfirmed(id) == 0) {
            throw new IllegalStateException("Don hang khong ton tai hoac da duoc xac nhan");
        }
        PHIEUMUAHANG dh = GetSCDetail(id);

        //ma khuyen mai
        if (promoCode != null && !promoCode.equals("0")) {
            if (promotionRepository.UsePromotion(promoCode, dh.getDHTotal()) == 0) {
                throw new IllegalStateException("Ma khuyen mai khong hop le hoac da het luot");
            }
            int discount = promotionRepository.findById(promoCode).orElseThrow().getDiscount();
            dh.setDHTotal(dh.getDHTotal() * (100 - discount) / 100);
        }
        dh.setTinhtrangthanhtoan(form.getTinhtrangthanhtoan());

        //thong tin khach hang
        KHACH kyaku = dh.getKhach();
        kyaku.setTenkhachhang(form.getKhach().getTenkhachhang());
        kyaku.setDiachi(form.getKhach().getDiachi());
        kyaku.setSdt(form.getKhach().getSdt());
        kyaku.setEmail(form.getKhach().getEmail());

        //tru kho
        for (SACH sach : dh.getDsSach()) {
            if (qlsachService.ql.TakeFromStock(sach.getMasach(), sach.getSoluongmua()) == 0) {
                throw new IllegalStateException("Khong du so luong sach: " + sach.getMasach());
            }
        }

        //tich diem theo so tien thuc tra
        THE the = cardRepository.findByKHACH(kyaku.getMakhachhang());
        if (the != null) the.setDiemthe(the.getDiemthe() + (int) (dh.getDHTotal() / 100));

        return dh;
    }

    //public boolean

}
