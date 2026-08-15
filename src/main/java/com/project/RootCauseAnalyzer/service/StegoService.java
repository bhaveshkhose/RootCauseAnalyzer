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

    public String extractMessage(
            BufferedImage image,
            int messageLength
    ) {

        byte[] result = new byte[messageLength];

        int totalBits = messageLength * 8;

        int bitIndex = 0;

        for (int y = 0;
             y < image.getHeight() && bitIndex < totalBits;
             y++) {

            for (int x = 0;
                 x < image.getWidth() && bitIndex < totalBits;
                 x++) {

                int rgb = image.getRGB(x, y);

                int r = (rgb >> 16) & 0xFF;
                int g = (rgb >> 8) & 0xFF;
                int b = rgb & 0xFF;


                // RED
                if (bitIndex < totalBits) {

                    int bit = r & 1;

                    int byteIndex = bitIndex / 8;

                    result[byteIndex] =
                            (byte) ((result[byteIndex] << 1) | bit);

                    bitIndex++;
                }


                // GREEN
                if (bitIndex < totalBits) {

                    int bit = g & 1;

                    int byteIndex = bitIndex / 8;

                    result[byteIndex] =
                            (byte) ((result[byteIndex] << 1) | bit);

                    bitIndex++;
                }


                // BLUE
                if (bitIndex < totalBits) {

                    int bit = b & 1;

                    int byteIndex = bitIndex / 8;

                    result[byteIndex] =
                            (byte) ((result[byteIndex] << 1) | bit);

                    bitIndex++;
                }
            }
        }

        return new String(result);
    }

    private int setLSB(int value, int bit) {

        return (value & ~1) | bit ;
    }

}
