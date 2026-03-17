package com.board.board.dto;

import lombok.AllArgsConstructor;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;


@Getter 
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ConfirmUserDto {

    private String userId;
    private String userName;

}
