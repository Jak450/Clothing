package com.software.clothing_advisor.model.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@Table(name = "user")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long userId;

    @Column(name = "age")
    private Integer age;
    
    @Column(name = "gender", length = 10)
    private String gender;

    @Column(name = "avatar")
    private String avatar;

    @Column(name = "is_last_used")
    private Integer isLastUsed;

    @Column(name = "nickname")
    private String nickname;

    @Column(name = "phone_number", unique = true)
    private String phoneNumber;

    @Column(name = "user_photo")
    private String userPhoto;

    @Column(name = "open_id", unique = true)
    private String openId;
}

