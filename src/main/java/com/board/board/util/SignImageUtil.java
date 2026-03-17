package com.board.board.util;

import java.io.File;
import java.io.FileOutputStream;
import java.util.Base64;

public class SignImageUtil {

    /**
     * @param base64DataUrl  canvas.toDataURL("image/png")
     * @param fullPath      /Disuse_order/Sign/YYYY-MM/ODERNO_sign.jpg
     */
    public static void saveBase64Image(String base64DataUrl, String fullPath) throws Exception {

        // data:image/png;base64,xxxx
        String base64 = base64DataUrl.substring(base64DataUrl.indexOf(",") + 1);
        byte[] imageBytes = Base64.getDecoder().decode(base64);

        File file = new File(fullPath);
        File dir = file.getParentFile();
        if (!dir.exists()) dir.mkdirs();

        try (FileOutputStream fos = new FileOutputStream(file)) {
            fos.write(imageBytes);
        }
    }
}
