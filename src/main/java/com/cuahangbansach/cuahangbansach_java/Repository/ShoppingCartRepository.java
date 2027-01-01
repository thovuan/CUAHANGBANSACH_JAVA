package com.cuahangbansach.cuahangbansach_java.Repository;


import com.cuahangbansach.cuahangbansach_java.Model.PHIEUMUAHANG;

import com.cuahangbansach.cuahangbansach_java.Model.SACH;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ShoppingCartRepository extends JpaRepository<PHIEUMUAHANG, String> {
    @Query(value="select * from PHIEUMUAHANG where maphieumuahang = :id", nativeQuery = true)
    public PHIEUMUAHANG GetPMHById(String id);

    @Query(value="select * from PHIEUMUAHANG where lower(maphieumuahang) like lower(concat('%', :id, '%'))", nativeQuery = true)
    public List<PHIEUMUAHANG> GetPMHById2(String id);

    @Query(value="select * from PHIEUMUAHANG where tinhtrang = 'Chưa xác nhận' and makhachhang = :id limit 1", nativeQuery = true)
    public PHIEUMUAHANG GetDH(String id);

    @Query(value="select * from PHIEUMUAHANG where makhachhang = :id", nativeQuery = true)
    public List<PHIEUMUAHANG> GetPMHByGuestId(String id);

    @Query(value="select pmh.* from PHIEUMUAHANG pmh inner join KHACH guest on pmh.makhachhang = guest.makhachhang where lower(pmh.maphieumuahang) = lower(:id) and lower(guest.email) = lower(:email)", nativeQuery = true)
    public PHIEUMUAHANG TrackingCart(String id, String email);

    @Query(value = "select * from PHIEUMUAHANG where extract(year from ngaylap)  = :years  and extract(month from ngaylap)  = :months", nativeQuery = true)
    public List<PHIEUMUAHANG> Revenue(int months, int years);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Transactional
    @Query(value = """
        update PHIEUMUAHANG set cost = coalesce((
            select sum(ct.soluongmua * cast(s.dongia as bigint))
            from CHITIETDATHANG ct join SACH s on ct.masach = s.masach
            where ct.maphieumuahang = :id), 0)
        where maphieumuahang = :id and tinhtrang = 'Chưa xác nhận'
    """, nativeQuery = true)
    public int UpdateTotal(String id);

    //chi thanh cong 1 lan, tranh xac nhan trung khi khach bam nhieu lan
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Transactional
    @Query(value = "update PHIEUMUAHANG set tinhtrang = 'Xác Nhận' where maphieumuahang = :id and tinhtrang = 'Chưa xác nhận'", nativeQuery = true)
    public int MarkConfirmed(String id);
}
