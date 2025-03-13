package com.renacer.renacer.util.cloudinary;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.cloudinary.Cloudinary;
import com.renacer.renacer.error.exceptions.FileUploadException;

@Service
public class CloudinaryService {

    @Autowired
    Cloudinary cloudinary;

    public String uploadFile(MultipartFile file) {
        try {
            final Map<String, String> params = new HashMap<>();
            params.put("public_id", FileUploadUtil.getFileName(file.getOriginalFilename()));
            final Map uploadResult = cloudinary.uploader().upload(file.getBytes(), params);
            return (String) uploadResult.get("url");
        } catch (Exception e) {
            throw new FileUploadException(
                    "Error uploading file: " + FileUploadUtil.getFileName(file.getOriginalFilename()));
        }
    }
}
