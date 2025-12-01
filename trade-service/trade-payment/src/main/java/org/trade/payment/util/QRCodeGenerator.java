package org.trade.payment.util;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;

public class QRCodeGenerator {
	/**
	 * 二维码
	 *
	 * @param text
	 */
	public static String generateQRCodeImage(String text) {
		String base64QRCode = "";
		try {
			// 生成二维码
			QRCodeWriter qrCodeWriter = new QRCodeWriter();
			BitMatrix bitMatrix = qrCodeWriter.encode(text, BarcodeFormat.QR_CODE, 250, 250);
			// 将二维码转换为 BufferedImage
			BufferedImage qrImage = MatrixToImageWriter.toBufferedImage(bitMatrix);
			// 将图像写入输出流并转换为 Base64
			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			ImageIO.write(qrImage, "PNG", baos);
			byte[] qrCodeBytes = baos.toByteArray();
			base64QRCode = Base64.getEncoder().encodeToString(qrCodeBytes);
		} catch (WriterException e) {
			throw new RuntimeException(e);
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
		return base64QRCode;
	}

}
