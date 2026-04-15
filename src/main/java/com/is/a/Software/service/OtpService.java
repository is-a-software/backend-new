package com.is.a.Software.service;

import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.is.a.Software.dto.TempUserDto;
import com.is.a.Software.dto.UserDto;

@Service
public class OtpService {

    
    private Map<String, TempUserDto> tempStorage = new HashMap<>();
    
    public void saveTempUser(String email, UserDto userDto, int otp) {
        tempStorage.put(email, new TempUserDto(otp, userDto));
    }

    public TempUserDto getTempUser(String email) {
        return tempStorage.get(email);
    }

    public void removeTempUser(String email) {
        tempStorage.remove(email);
    }

    
//    --------------------Change from profile-----------------------

    private Map<String, Integer> emailOtpStorage = new HashMap<>();

   
    public void saveEmailOtp(String email, int otp) {
        emailOtpStorage.put(email, otp);
    }

    public Integer getEmailOtp(String email) {
        return emailOtpStorage.get(email);
    }

    public void removeEmailOtp(String email) {
        emailOtpStorage.remove(email);
    }
}