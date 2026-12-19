package com.sky.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;

@Data
public class OrdersRejectionDTO implements Serializable {
    @JsonFormat(shape = JsonFormat.Shape.STRING)

    private Long id;

    //订单拒绝原因
    private String rejectionReason;

}
