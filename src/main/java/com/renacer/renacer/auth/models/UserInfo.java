package com.renacer.renacer.auth.models;

public record UserInfo(String sub, String name, String given_name, String familiy_name, String picture, String email, boolean email_verified, String locale) {

    
}
