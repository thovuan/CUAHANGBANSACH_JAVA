package com.cuahangbansach.cuahangbansach_java.Repository;

import com.cuahangbansach.cuahangbansach_java.Model.BookSales;
import com.cuahangbansach.cuahangbansach_java.Model.CHITIETDATHANG;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DetailSCRepository extends JpaRepository<CHITIETDATHANG, String> {
    @Query(value = "select * from CHITIETDATHANG where maphieumuahang = :DHId and masach = :HonId", nativeQuery = true)
    public CHITIETDATHANG GetId(String DHId, String HonId);

    @Query(value = "select * from CHITIETDATHANG where maphieumuahang = :DHId", nativeQuery = true)
    public CHITIETDATHANG GetDHId(String DHId);

    @Query(value = "select * from CHITIETDATHANG where maphieumuahang = :DHId", nativeQuery = true)
    public List<CHITIETDATHANG> GetListDHId(String DHId);

//    @Query("SELECT BookSales(o.masach, SUM(o.quantity)) " +
//            "FROM CHITIETDATHANG o GROUP BY o.bookId ORDER BY SUM(o.quantity) DESC")
//    List<BookSales> findTopSellingBooks();

    @Query(value = """
        select ctdh.* from CHITIETDATHANG ctdh left join PHIEUMUAHANG pmh on ctdh.maphieumuahang = pmh.maphieumuahang
        where extract(year from pmh.ngaylap) = :yearS and extract(month from pmh.ngaylap) = :monthS

    """, nativeQuery = true)
    public List<CHITIETDATHANG> BookSellerRevenue(int yearS, int monthS);






    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Transactional
    @Query(value = "delete from CHITIETDATHANG where maphieumuahang = :DHId and masach = :HonId", nativeQuery = true)
    public int DeleteBook(String DHId, String HonId);

    //them sach vao don, neu da co thi cap nhat so luong
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Transactional
    @Query(value = """
        insert into CHITIETDATHANG (maphieumuahang, masach, soluongmua, tinhtranggiao)
        values (:DHId, :HonId, :sl, 'Chưa giao')
        on conflict (maphieumuahang, masach) do update set soluongmua = excluded.soluongmua
    """, nativeQuery = true)
    public int SetQuantity(String DHId, String HonId, int sl);
}
