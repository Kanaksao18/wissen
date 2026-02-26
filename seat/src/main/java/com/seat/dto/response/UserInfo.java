package com.seat.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserInfo {

    private Long id;
    private String email;
    private String fullName;
    private String employeeId;
    private String batchName;
    private Boolean isAdmin;
}
