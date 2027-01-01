package com.cuahangbansach.cuahangbansach_java.RestAPI;

import com.cuahangbansach.cuahangbansach_java.Exception.ResourceNotFoundException;
import com.cuahangbansach.cuahangbansach_java.Model.PHIEUMUAHANG;
import com.cuahangbansach.cuahangbansach_java.Service.ShoppingCartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tracking")
public class TrackingAPIController {

    @Autowired
    private ShoppingCartService shoppingCartService;

    @GetMapping
    public ResponseEntity<PHIEUMUAHANG> TrackingCart(@RequestParam String id, @RequestParam String email) {
        PHIEUMUAHANG pmh = shoppingCartService.TrackingCart(id, email);

        if (pmh != null) {
            return ResponseEntity.ok(pmh);
        } else throw new ResourceNotFoundException("Data Not Found");
    }
}
