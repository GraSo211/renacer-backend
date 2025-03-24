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

    public String uploadFile(MultipartFile file, String typeOfFile, String folderName) {
        try {
            final Map<String, String> params = new HashMap<>();
            params.put("public_id", FileUploadUtil.getFileName(file.getOriginalFilename()));
            params.put("resource_type", typeOfFile);
            params.put("folder", folderName);
            final Map uploadResult = cloudinary.uploader().upload(file.getBytes(), params);
            return (String) uploadResult.get("url");
        } catch (Exception e) {
            throw new FileUploadException(
                    "Error uploading file: " + FileUploadUtil.getFileName(file.getOriginalFilename()));
        }
    }

    public String deleteFile(String publicId) {
        try {
            final Map deleteResult = cloudinary.uploader().destroy(publicId, new HashMap());
            return (String) deleteResult.get("result");
        } catch (Exception e) {
            throw new FileUploadException("Error deleting file: " + publicId);
        }
    }
}
