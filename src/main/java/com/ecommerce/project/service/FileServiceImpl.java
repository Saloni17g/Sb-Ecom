package com.ecommerce.project.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class FileServiceImpl implements FileService{

    @Override
    public String uploadImage(String path, MultipartFile file) throws IOException {
        //get filename of current/original file
        // generate a unique file name
        String originalFilename = file.getOriginalFilename();
        String randomId= UUID.randomUUID().toString();
        String fileName= randomId.concat(originalFilename.substring(originalFilename.lastIndexOf('.')));
        String filePath=path+ File.separator+fileName;

        //check if path is exist and create
        File folder = new File(path);
        if (!folder.exists()) {
            folder.mkdirs();
        }
        folder.setWritable(true);

        //Upload to server
        Files.copy(file.getInputStream(), Paths.get(filePath), StandardCopyOption.REPLACE_EXISTING);
        //returning filename
        return fileName;
    }
}
