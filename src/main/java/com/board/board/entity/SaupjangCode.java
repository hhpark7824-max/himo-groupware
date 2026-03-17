package com.board.board.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Setter;

import javax.persistence.*;

@Entity
@Table(name = "ERPWCOD3AC")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SaupjangCode {

    @Id
    @Column(name = "SAUPJANG")
    private String saupjang;

    @Column(name = "SAUPJANG_DESC")
    private String saupjangDesc;
}
