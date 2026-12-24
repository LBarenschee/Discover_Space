package de.neuefische.backend.service;

import com.cloudinary.Cloudinary;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;


import java.io.File;
import java.io.IOException;
import java.util.Map;
@Service
public class CloudinaryService {

   private final Cloudinary cloudinary;

   public CloudinaryService(@Value("${CLOUDINARY_URL:}") String cloudinaryUrl) {
      this.cloudinary = cloudinaryUrl.isBlank() ? new Cloudinary() : new Cloudinary(cloudinaryUrl);
   }

   public String uploadImage(File image) throws IOException {
      Map response = cloudinary.uploader().upload(image, Map.of());
      return response.get("url").toString();
   }

}
