package com.project.RootCauseAnalyzer.controller;


import com.project.RootCauseAnalyzer.service.StegoService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ResourceBundle;

@RestController
@RequestMapping("/upload")
public class StegoController {

    @Autowired
    private StegoService service ;

    public void StegoService(StegoService service){
        this.service = service ;
    }

    @PostMapping("/encryptMsg")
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

    @GetMapping("/DecryptMsg/{fileName}/{byteSize}")
    public ResponseEntity<String> getMsg(@PathVariable String fileName , @PathVariable int byteSize) throws IOException {

        final String overallPath = "src/main/java/com/project/RootCauseAnalyzer/outPutFiles";

        Path filePath = Paths.get(overallPath).resolve(fileName);

        BufferedImage image = ImageIO.read(new File(filePath.toFile().toURI()));

        String msg = service.extractMessage(image , byteSize);

        return ResponseEntity.status(HttpStatus.OK).body(msg);

    }
}
