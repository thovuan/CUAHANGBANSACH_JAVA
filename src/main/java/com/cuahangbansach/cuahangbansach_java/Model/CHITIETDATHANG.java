package com.cuahangbansach.cuahangbansach_java.Model;

import com.fasterxml.jackson.annotation.JsonIdentityReference;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

@Entity
@Setter
@Getter
@DynamicInsert
@DynamicUpdate
@IdClass(CHITIETDATHANG.class)
@Table(name = "CHITIETDATHANG")
public class CHITIETDATHANG {

    @Id
    @JoinColumn(name="maphieumuahang", referencedColumnName = "maphieumuahang")
    @ManyToOne(fetch = FetchType.EAGER)
    @JsonIgnoreProperties({"ngaylap", "tinhtrangthanhtoan", "tinhtrang", "chitietDH"})
    @JsonIdentityReference(alwaysAsId = true)
    @JsonProperty("maphieumuahang")
    private PHIEUMUAHANG maphieumuahang;

    @Id
    @JoinColumn(name="masach", referencedColumnName = "masach")
    @ManyToOne(fetch = FetchType.EAGER)
    @JsonIgnoreProperties({"manhanvien"})
    //@JsonIdentityReference(alwaysAsId = true)
    //@JsonProperty("masach")
    private SACH masach;

    @Column(name = "soluongmua")
    @Min(value = 1, message = "Số lượng mua phải từ 1")
    private int soluongmua;

    @Column(name = "tinhtranggiao")
    private String tinhtranggiao;
}
