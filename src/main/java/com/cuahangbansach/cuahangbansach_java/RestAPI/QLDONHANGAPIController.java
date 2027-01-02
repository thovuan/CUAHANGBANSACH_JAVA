package com.cuahangbansach.cuahangbansach_java.RestAPI;

import com.cuahangbansach.cuahangbansach_java.Model.*;
import com.cuahangbansach.cuahangbansach_java.Repository.DetailSCRepository;
import com.cuahangbansach.cuahangbansach_java.Service.*;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/qldonhang")
public class QLDONHANGAPIController {

    @Autowired
    private AccessService accessService;

    @Autowired
    private ShoppingCartService shoppingCartService;

    @Autowired
    private QLKHACHService qlkhachService;

    @Autowired
    private DetailSCRepository detailSCRepository;

    @Autowired
    private QLSACHService qlsachService;

    @Autowired
    private CardService cardService;

    @Autowired
    private HttpSession httpSession;

    @Autowired
    private EmailSenderService mailSenderService;

    @GetMapping
    public List<PHIEUMUAHANG> GetList() {
        return shoppingCartService.GetList();
    }

    @GetMapping("/index")
    public List<PHIEUMUAHANG> Index(Model model) {
        List<PHIEUMUAHANG> list =   shoppingCartService.GetList();
        for (PHIEUMUAHANG dh : list) {
            dh = shoppingCartService.GetSCDetail(dh.getMaphieumuahang());
        }
        return list;
    }

    @GetMapping("/find/{id}")
    public ResponseEntity<PHIEUMUAHANG> find(@PathVariable String id) {
        return ResponseEntity.ok((PHIEUMUAHANG) shoppingCartService.GetList2(id));
    }
    
    @GetMapping("/{id}")
    //tim don hang cua khach
    public List<PHIEUMUAHANG> GuestnoCast(@PathVariable String id) {
        accessService.requireGuestOrRole(id, AccessService.ORDER_MANAGER);
        return shoppingCartService.GetListByGuestId(id);
    }

    @GetMapping("/madakakuninkganai/{id}")
    public ResponseEntity<PHIEUMUAHANG> findMadakakuninkganai(@PathVariable String id) {
        accessService.requireGuestOrRole(id, AccessService.ORDER_MANAGER);
        //lay don hang ma chua xac nhan mua hang
        return ResponseEntity.ok((PHIEUMUAHANG) shoppingCartService.GetDH(id));
    }

    @GetMapping("/finddh/{id}")
    public ResponseEntity<PHIEUMUAHANG> findDH(@PathVariable String id) {
        PHIEUMUAHANG order = shoppingCartService.GetPMHById(id);
        accessService.requireOrderAccess(order);
        return ResponseEntity.ok(order);
    }

    @PostMapping("/addcart/{id}")
    public ResponseEntity<String> addCart(@PathVariable String id) {
        accessService.requireGuestOrRole(id, AccessService.ORDER_MANAGER);
        LocalDateTime dt = LocalDateTime.now();
        PHIEUMUAHANG pmh = new PHIEUMUAHANG();
        pmh.setMaphieumuahang("DH" + dt.getYear() + dt.getMonthValue() + dt.getDayOfMonth() + dt.getHour() + dt.getMinute() + dt.getSecond());
        pmh.setNgaylap(OffsetDateTime.now());
        pmh.setTinhtrangthanhtoan("Chưa thanh toán");
        pmh.setTinhtrang("Chưa xác nhận");
        pmh.setKhach(qlkhachService.getKhachById(id));
        try {
            shoppingCartService.Create(pmh);
            //httpSession.setAttribute("donhang", pmh);
            //return "redirect:/ShoppingCart/Index";
            return ResponseEntity.ok("Tạo Đơn Thành công");

        } catch (Exception ex) {
            //return "Loi";
            System.err.println("Error when creating order: " + ex.getMessage());
            return ResponseEntity.badRequest().body("Lỗi khi tạo đơn hàng: " + ex.getMessage());
        }
    }

    @GetMapping("/detailsc")
    public List<CHITIETDATHANG> getList() {
        return shoppingCartService.GetSCList();
    }

    @PostMapping("/ShoppingCart/Confirm")
    public ResponseEntity<String> CompleteOrder(Model model, @RequestBody @Valid PHIEUMUAHANG pmh) {
        accessService.requireOrderAccess(shoppingCartService.GetPMHById(pmh.getMaphieumuahang()));
        try {
            PHIEUMUAHANG dh = shoppingCartService.ConfirmOrder(pmh, null);
            KHACH kyaku = dh.getKhach();
            mailSenderService.sendCartConfirmMail(kyaku.getEmail(), "Xác nhận đơn hàng #"+dh.getMaphieumuahang(), dh, kyaku, "ShoppingCart/OrderCompleteMail" );

            httpSession.removeAttribute("donhang");
            return ResponseEntity.ok("Thành công");
        } catch (Exception ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }

}
