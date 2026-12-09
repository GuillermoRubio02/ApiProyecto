package com.example.apiproyectos.persistance.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "developers")
@Getter
@Setter
@NoArgsConstructor
public class Developer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "dev_id")
    private Integer id;

    @Column(name = "dev_name", nullable = false, length = 45)
    private String name;

    @Column(name = "dev_surname", nullable = false, length = 45)
    private String surname;

    @Column(name = "email", length = 255)
    private String email;

    @Column(name = "linkedin_url", length = 255)
    private String linkedinUrl;

    @Column(name = "github_url", length = 255)
    private String githubUrl;
}
