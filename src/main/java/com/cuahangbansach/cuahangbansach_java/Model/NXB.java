package com.cuahangbansach.cuahangbansach_java.Model;

import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "NXB")
@JsonIdentityInfo(
        generator = ObjectIdGenerators.PropertyGenerator.class,
        property = "manxb")
public class NXB {

    @Id
    @Column(name = "manxb")
    private String manxb;

    @Column(name = "tennxb")
    private String tennxb;

//    @Column(name = "avatar")
//    private String avatar;

    @Transient
    private int Count;
}
