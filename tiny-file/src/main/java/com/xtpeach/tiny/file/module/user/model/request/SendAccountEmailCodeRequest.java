package com.xtpeach.tiny.file.module.user.model.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class SendAccountEmailCodeRequest {

    @NotBlank
    @Email
    @Size(max = 320)
    private String email;

}