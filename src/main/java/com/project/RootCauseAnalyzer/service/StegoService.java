package com.project.RootCauseAnalyzer.service;


import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

@Service
public class  StegoService {

    public void insertingMsg(BufferedImage image ,  byte[] msg)throws IOException {

        int bitSize = msg.length * 8 ;
        int bitIndex = 0 ;

        for(int i = 0 ; i < image.getHeight() && bitIndex < bitSize ; i++){
            for(int j =0 ; j < image.getWidth() && bitIndex < bitSize ; j++){
                int rgb = image.getRGB(j , i);

                int r = (rgb >> 16) & 0xFF ;
                int g = (rgb >> 8) & 0xFF ;
                int b = rgb & 0xFF ;

                if(bitIndex < bitSize ){

                    int byteIndex = bitIndex / 8 ;

                    int bitposition = 7 - (bitIndex % 8);
                    int bit = (msg[byteIndex] >> bitposition) & 1 ;

                    r = setLSB(r , bit);

                    bitIndex++;

                }

                if(bitIndex < bitSize ){

                    int byteIndex = bitIndex / 8 ;

                    int bitposition = 7 - (bitIndex % 8);
                    int bit = (msg[byteIndex] >> bitposition) & 1 ;

                    g = setLSB(g , bit);

                    bitIndex++;

                }
                if(bitIndex < bitSize ){

                    int byteIndex = bitIndex / 8 ;

                    int bitposition = 7 - (bitIndex % 8);
                    int bit = (msg[byteIndex] >> bitposition) & 1 ;

                    b =setLSB(b , bit);

                    bitIndex++;

                }


                int newRgb =
                        (rgb & 0xFF000000)
                                | (r << 16)
                                | (g << 8)
                                | b;

                image.setRGB(j, i, newRgb);
            }


        }

        ImageIO.write(image, "png", new File("src/main/java/com/project/RootCauseAnalyzer/outPutFiles/outputMain.png"));
        System.out.println("The msg in inserted successfully");

    }

    private int setLSB(int value, int bit) {

        return (value & ~1) | bit ;
    }

}
