package com.project.RootCauseAnalyzer.controller;


import com.project.RootCauseAnalyzer.service.StegoService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;

@RestController
@RequestMapping("/upload")
public class StegoController {

    @Autowired
    private StegoService service ;

    public void StegoService(StegoService service){
        this.service = service ;
    }

    @PostMapping
    public ResponseEntity<String> EncrytMsg(@RequestParam("image")MultipartFile image , @RequestParam String msg){

        try{
            BufferedImage bufferedImage = ImageIO.read(image.getInputStream());
            byte[] msgByte = msg.getBytes();
            service.insertingMsg(bufferedImage , msgByte);
            return  ResponseEntity.status(HttpStatus.OK).body("Message is Encrypted Successfully");

        } catch (IOException e) {
            throw new RuntimeException("Enter Only PNG image");
        }





    }
}
