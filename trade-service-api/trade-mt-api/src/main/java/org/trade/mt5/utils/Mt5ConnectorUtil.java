package org.trade.mt5.utils;

import com.alibaba.fastjson.JSONObject;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import javax.net.ssl.*;
import javax.xml.bind.DatatypeConverter;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.KeyManagementException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.cert.X509Certificate;

/**
 * MT5连接器
 */
@Slf4j
public class Mt5ConnectorUtil {

    private final String USER__AGENT = "Mozilla/5.0";
    private final String HTTPS       = "https://";
    private       String m_server;

	/** MT5连接 */
	@Getter
	private static Mt5ConnectorUtil mt5Connector;

	/**
	 * MT5连接认证
	 * 8.208.99.4, 443, 1030, Aa123123!
	 */
	public static Mt5ConnectorUtil connectionAuth() {
		Mt5ConnectorUtil mt5ConnectorNew = new Mt5ConnectorUtil();
		mt5ConnectorNew.initConnection("8.208.99.4:443");
		if (mt5ConnectorNew.sendAuth("1030", "Aa123123!","484","WebManager")) {
			mt5Connector = mt5ConnectorNew;
			return mt5ConnectorNew;
		}
		return mt5Connector;
	}

    //+--------------------------------------------------------------+
    //| 使用不受信任的证书时禁用SSL                |
    //| Disable SSL when using untrusted certificates                |
    //+--------------------------------------------------------------+
    private static void disableSslVerification() {
        try {
            //---
            TrustManager[] trustAllCerts = new TrustManager[] {
				new X509TrustManager() {
					public X509Certificate[] getAcceptedIssuers() {
						return null;
					}
					//---
					public void checkClientTrusted(X509Certificate[] certs, String authType) {
					}
					//---
					public void checkServerTrusted(X509Certificate[] certs, String authType) {
					}
				}
            };
            //---
            SSLContext sc = SSLContext.getInstance("SSL");
            sc.init(null, trustAllCerts, new SecureRandom());
            HttpsURLConnection.setDefaultSSLSocketFactory(sc.getSocketFactory());
            //---
            HostnameVerifier allHostsValid = new HostnameVerifier() {
                public boolean verify(String hostname, SSLSession session) {
                    return true;
                }
            };
            //---
            HttpsURLConnection.setDefaultHostnameVerifier(allHostsValid);
        } catch(NoSuchAlgorithmException e) {
            e.printStackTrace();
        } catch(KeyManagementException e) {
            e.printStackTrace();
        }
    }
    //+--------------------------------------------------------------+
    //| 初始化连接 Initialize connection                                        |
    //+--------------------------------------------------------------+
    public boolean initConnection(String server) {
        disableSslVerification();
        m_server = HTTPS + server;
        return(true);
    }
    //+--------------------------------------------------------------+
    //| 发送身份验证 Authentication                                               |
    //+--------------------------------------------------------------+
    public boolean sendAuth(String login, String password, String build, String agent) {
        String response="";
        if(m_server.isEmpty()) {
            log.error("call initConnection with correct server first");
            return(false);
        }
        //---
        String path = "/api/auth/start?version=" + build + "&agent=" + agent + "&login=" + login + "&type=manager";
        //---
        try {
//			log.info("sendAuth - send Http GET request");
            response=sendGet(path);
        } catch(Exception ex) {
			log.error("/api/auth/start: {}", ex.toString());
        }
        //---
        if(!response.isEmpty()) {
            JSONObject json_obj = JSONObject.parseObject(response);
            String retcode = json_obj.getString("retcode");
            if(retcode.equals("0 Done")) {
                String srv_rand = json_obj.getString("srv_rand");
                byte[] byte_array = DatatypeConverter.parseHexBinary(srv_rand);
                printByteResult(byte_array);
                //---
                byte[] cli_rand_buf = GetRandomHex();
                printByteResult(cli_rand_buf);
                //---
                String cli_rand_string = DatatypeConverter.printHexBinary(cli_rand_buf);
                //---
                String srv_rand_answer = GetHashFromPassword(password, byte_array);
                //---
                String auth_response="/api/auth/answer?srv_rand_answer=" + srv_rand_answer + "&cli_rand=" + cli_rand_string;
                try {
//					log.info("sendAuth - send Http GET request");
                    sendGet(auth_response);
                } catch(Exception ex) {
					log.error("/api/auth/answer: {}", ex.toString());
                }
            }
            return(true);
        } else {
            return(false);
        }
    }
    //+--------------------------------------------------------------+
    //| 发送GET请求 Send GET request                                             |
    //+--------------------------------------------------------------+
    public String sendGet(String path) throws Exception {
        String url = m_server + path;
        //---
        URL obj = new URL(url);
        HttpURLConnection con = (HttpURLConnection) obj.openConnection();
        //---
        con.setRequestMethod("GET");
        //---
        con.setRequestProperty("User-Agent", USER__AGENT);
        //---
        int responseCode = con.getResponseCode();
        //---
//		log.info("\nSending 'GET' request to URL : {} Response Code : {}", url, responseCode);
        //---
        BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream()));
        String inputLine;
        StringBuffer response = new StringBuffer();
        //---
        while((inputLine = in.readLine()) != null) {
            response.append(inputLine);
        }
        in.close();
        return(response.toString());
    }
    //+------------------------------------------------------------------+
    //| 获取随机序列 Get a random sequence                                            |
    //+------------------------------------------------------------------+
    private byte[] GetRandomHex() {
        byte[] base_byte = new byte[] { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15 };
        //---
        SecureRandom random = new SecureRandom();
        random.nextBytes(base_byte);
        //---
        return base_byte;
    }
    //+------------------------------------------------------------------+
    //| 输出结果 Output the result                                                |
    //+------------------------------------------------------------------+
    private void printByteResult(byte[] array_to_print) {
        if(array_to_print!=null) {
            StringBuilder sb_unsigned_bytes = new StringBuilder();
            for(byte b : array_to_print)
                sb_unsigned_bytes.append((b & 0xff));
//			log.info("result array = {}", sb_unsigned_bytes.toString());
        } else {
			log.error("array_to_print is null");
        }
    }
    //+------------------------------------------------------------------+
    //| 以十六进制格式获取结果 Get the result in HEX format                                     |
    //+------------------------------------------------------------------+
    private String getHEXResult(byte[] array_to_print) {
        if(array_to_print!=null) {
            StringBuilder sb = new StringBuilder();
            for(byte b : array_to_print)
                sb.append(String.format("%02X", b));
            return(sb.toString());
        } else {
            log.error("array_to_print is null");
            return null;
        }
    }
    //+------------------------------------------------------------------+
    //| 获取密码哈希值 Get a password hash                                              |
    //+------------------------------------------------------------------+
    private String GetHashFromPassword(String password, byte[] randCode) {
        if(password.isEmpty()||randCode==null)
            return null;
        //---
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] password_bytes_unicode = md.digest(password.getBytes(StandardCharsets.UTF_16LE));
            //---
            printByteResult(password_bytes_unicode);
            //---
            String api_word_str = "WebAPI";
            byte[] apiWord = api_word_str.getBytes(StandardCharsets.UTF_8);
//			log.info("WebAPI byte array = {}", Arrays.toString(apiWord));
            //---
            byte[] hashContains = CopyBuffer(password_bytes_unicode, apiWord);
            //---
            printByteResult(hashContains);
            //---
            byte[] final_hash = md.digest(hashContains);
            printByteResult(final_hash);
            //---
            byte[] final_hash_plus_rand = CopyBuffer(final_hash, randCode);
            byte[] final_hash_plus_rand_md5 = md.digest(final_hash_plus_rand);
            //---
            return getHEXResult(final_hash_plus_rand_md5);
        } catch(Exception ex) {
            log.error(ex.toString());
            return null;
        }
    }
    //+------------------------------------------------------------------+
    //| 复制缓冲区 Copy the buffer                                                  |
    //+------------------------------------------------------------------+
    public static byte[] CopyBuffer(byte[] ar1, byte[] ar2) {
        byte[] result = new byte[ar1.length + ar2.length];
        //---
        try {
            System.arraycopy(ar1, 0, result, 0, ar1.length);
            System.arraycopy(ar2, 0, result, ar1.length, ar2.length);
        } catch(Exception ex) {
            log.error(ex.toString());
            return null;
        }
        //---
        return result;
    }
}
//+------------------------------------------------------------------+
