package com.cuahangbansach.cuahangbansach_java.Model;

import com.fasterxml.jackson.annotation.*;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.List;

@Entity
@Setter
@Getter
@DynamicInsert
@DynamicUpdate
@Table(name = "PHIEUMUAHANG")
@JsonIdentityInfo(
        generator = ObjectIdGenerators.PropertyGenerator.class,
        property = "maphieumuahang")
public class PHIEUMUAHANG {
    @Id
    @Column(name = "maphieumuahang")
    private String maphieumuahang;

    @Column(name = "ngaylap")
    private OffsetDateTime ngaylap;


    @Column(name = "tinhtrangthanhtoan")
    private String tinhtrangthanhtoan;

    @Column(name = "tinhtrang")
    private String tinhtrang;

    @JoinColumn(name="makhachhang", referencedColumnName = "makhachhang")
    @ManyToOne(fetch = FetchType.EAGER)
    @JsonIdentityReference(alwaysAsId = true)
    @JsonIgnoreProperties({"tendangnhap", "matkhau", "avatar", "retypedpass"})
    private KHACH khach;

    @Column(name = "cost")
    private long DHTotal;

    @Transient
    @JsonIgnore
    private Long allofcost;

    @Transient
    @JsonIgnore
    private long costpromo;

    @Transient
    @JsonIgnore
    public List<SACH> dsSach;

    @OneToMany(mappedBy = "maphieumuahang", fetch = FetchType.EAGER, cascade = CascadeType.ALL)

    private List<CHITIETDATHANG> chitietDH;
}
