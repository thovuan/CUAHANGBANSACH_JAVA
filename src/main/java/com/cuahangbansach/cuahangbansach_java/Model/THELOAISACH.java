package com.cuahangbansach.cuahangbansach_java.Model;

import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Entity
@Setter
@Getter
@Table(name ="THELOAISACH")
@JsonIdentityInfo(
        generator = ObjectIdGenerators.PropertyGenerator.class,
        property = "matheloai")
public class THELOAISACH {

    @Id
    @Column(name = "matheloai")
    private String matheloai;

    @Column(name = "tentheloai")
    private String tentheloai;

//    @Column(name = "avatar")
//    private String avatar;

    @Transient
    private int Count;
}
