package com.vumundzuku.entity;

import com.vumundzuku.Enum.Gender;
import com.vumundzuku.Enum.RoleType;
import jakarta.persistence.*;
import lombok.*;

import java.util.Date;


@Entity
@Table(name =  "users")
@Getter
@Setter
@AllArgsConstructor @NoArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id", nullable = false)
    private Long id;

   @Column(name ="first_name" , nullable = false)
   private String firstName;

   @Column(name="last_name", nullable = false)
   private String lastName;

   @Column(name = "id_number", nullable = false, unique = true, length = 13)
    private String idNumber;

   @Column(name = "date_of_birth", nullable = false)
   private Date dateOfBirth;

   @Column(name = "email", nullable = false, unique = true)
   private String email;

   @Column(name = "password", nullable = false )
    private String password;

   @Column(name = "phone_number", nullable = false, length = 20)
    private String phoneNumber;

    @Column(name ="gender" )
   @Enumerated(EnumType.STRING)
    private Gender gender;

    @Column(name = "role", nullable = false)
   @Enumerated(EnumType.STRING)
    private RoleType role;
}

