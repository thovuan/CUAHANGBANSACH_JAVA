package com.cuahangbansach.cuahangbansach_java.RestAPI;

import com.cuahangbansach.cuahangbansach_java.Exception.ResourceNotFoundException;
import com.cuahangbansach.cuahangbansach_java.Model.CHITIETDATHANG;
import com.cuahangbansach.cuahangbansach_java.Model.PHIEUMUAHANG;
import com.cuahangbansach.cuahangbansach_java.Model.SACH;
import com.cuahangbansach.cuahangbansach_java.Repository.QLSACHRepository;
import com.cuahangbansach.cuahangbansach_java.Service.*;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/v1/QLSACH")
public class QLSACHAPIController {
    @Autowired
    private AccessService accessService;

    @Autowired
    private QLSACHRepository qlsachRepository;

    @Autowired
    private QLSACHService qlsachService;

    @Autowired
    private ShoppingCartService shoppingCartService;

    @Autowired
    private QLTHELOAIService qltheloaiService;

    @Autowired
    private QLNXBService qlnxbService;

    @Autowired
    private QLNVService qlnvService;
    @Autowired
    private HttpSession httpSession;

    @GetMapping
    public List<SACH> getSACHList() {
        return qlsachService.getList();
    }

    @PostMapping("/Create")
    public SACH Add(@RequestBody SACH sach) {
        return qlsachService.Create(sach);
    }

    @GetMapping("/{id}")
    public ResponseEntity<SACH> getSachById(@PathVariable("id") String id) {
        SACH sach = qlsachRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Book's Id Not Found: " + id));
        return ResponseEntity.ok(sach);
    }

    @PutMapping("/{id}")
    public ResponseEntity<SACH> Update(@PathVariable String id, @RequestBody SACH sach) {
        SACH hon = qlsachRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Book's Id Not Found: " + id));
        hon.setTensach(sach.getTensach());
        hon.setSoluonghienco(sach.getSoluonghienco());
        hon.setDacdiem(sach.getDacdiem());
        hon.setDongia(sach.getDongia());
        hon.setDVT(sach.getDVT());
        hon.setMatheloai(sach.getMatheloai());
        hon.setManxb(sach.getManxb());

        SACH book = qlsachService.Create(hon);
        return ResponseEntity.ok(book);
    }

    @PutMapping("/Buy")
    public ResponseEntity<String> Buy(@RequestBody @Valid CHITIETDATHANG ctdh) {
        if (ctdh.getMasach() == null || ctdh.getMaphieumuahang() == null) {
            return ResponseEntity.badRequest().body("Dữ liệu không hợp lệ: Mã sách hoặc mã phiếu mua hàng không tồn tại.");
        }
        SACH hon = qlsachService.GetSachById(ctdh.getMasach().getMasach());
        PHIEUMUAHANG pmh = shoppingCartService.GetPMHById(ctdh.getMaphieumuahang().getMaphieumuahang());
        accessService.requireOrderAccess(pmh);

        if (pmh == null) {
            return ResponseEntity.badRequest().body("Khong tim thay" + pmh);
        }
        if (!"Chưa xác nhận".equals(pmh.getTinhtrang())) {
            return ResponseEntity.badRequest().body("Don hang da duoc xac nhan, khong the them sach");
        }
        //tien hanh them sach vao
        try {
            shoppingCartService.SetBookQuantity(pmh.getMaphieumuahang(), hon.getMasach(), ctdh.getSoluongmua());
            return ResponseEntity.ok("Them sach thanh cong");


        } catch(Exception ex) {
            return ResponseEntity.badRequest().body("Loi");
        }
        //return null;
    }

    @GetMapping("/top8seller")
    public List<SACH> getTop8Seller(){return qlsachService.Top8BookSeller();}
}
