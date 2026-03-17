// com.elecapp.appr.service.ApprLineItem.java

package com.elecapp.appr.service; 

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ApprLineItem {
    private String userId;
    private String type; // APPROVAL / COLLABORATOR / REFER
    private Integer order; //프론트에서 넘어온 순서 
}