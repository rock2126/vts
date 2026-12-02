package org.trade.market.onezero.conf;

import quickfix.FixVersions;
import quickfix.SessionID;

/**
 * OneZero FIX 4.4 会话配置
 * 注：OneZero 要求 TLSv1.2，SocketUseSSL=Y
 */
public class SessionSettings {

    public quickfix.SessionSettings settings = new quickfix.SessionSettings();
	public String quoteSource;
    public String host;
    public int port;
    public String username;
    public String password;
    public String senderCompId;
    public String targetCompId;
    public String resetOnLogon;
    public String ssl;

    public SessionSettings(String quoteSource, String host, int port, String username, String password,
                           String senderCompId, String targetCompId, String resetOnLogon, String ssl) {
		this.quoteSource = quoteSource;
        this.host = host;
        this.port = port;
        this.username = username;
        this.password = password;
        this.senderCompId = senderCompId;  // our CompID (e.g. Decode_UAT_Q)
        this.targetCompId = targetCompId;  // OZ CompID (e.g. Onezero_UAT_Q)
        this.resetOnLogon = resetOnLogon;
        this.ssl = ssl;

        settings.setString("ConnectionType", "initiator");
        settings.setString("BeginString", "FIX.4.4");
        settings.setString("StartTime", "00:00:00");
        settings.setString("EndTime", "00:00:00");
        settings.setLong("HeartBtInt", 30);
        settings.setLong("ReconnectInterval", 30);
        settings.setString("SenderCompID", senderCompId);
        settings.setString("SocketUseSSL", ssl);
        settings.setString("UseSNI", "Y");
        settings.setString("EnabledProtocols", "TLSv1.2");
        settings.setString("UseDataDictionary", "Y");
        settings.setString("DataDictionary", "FIX44-1.16.3.xml");
        settings.setString("ResetOnLogon", resetOnLogon);

        SessionID sessionId = new SessionID(FixVersions.BEGINSTRING_FIX44, senderCompId, targetCompId);
        settings.setString(sessionId, "SocketConnectHost", host);
        settings.setLong(sessionId, "SocketConnectPort", port);
        settings.setString(sessionId, "FileStorePath", "/logs/fix/session/" + senderCompId);
        settings.setString("FileLogPath", "/logs/fix/session");
    }
}
