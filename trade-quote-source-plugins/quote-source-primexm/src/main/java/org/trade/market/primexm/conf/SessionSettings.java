package org.trade.market.primexm.conf;

import quickfix.FixVersions;
import quickfix.SessionID;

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

    public SessionSettings(String quoteSource, String host, int port, String username, String password, String senderCompId, String targetCompId, String resetOnLogon, String ssl) {
		this.quoteSource = quoteSource;
        this.host = host;
        this.port = port;
        this.username = username;
        this.password = password;
        this.senderCompId = targetCompId;
        this.targetCompId = senderCompId;
        this.resetOnLogon = resetOnLogon;
        this.ssl = ssl;
        settings.setString("ConnectionType", "initiator");
        settings.setString("BeginString", "FIX.4.4");
        settings.setString("StartTime", "00:00:00");
        settings.setString("EndTime", "00:00:00");
        settings.setLong("HeartBtInt", 30);
        settings.setLong("ReconnectInterval", 30);
        settings.setString("SenderCompID", targetCompId);
        settings.setString("SocketUseSSL", ssl);
        settings.setString("UseDataDictionary", "Y");
        settings.setString("DataDictionary","FIX44-1.7.xml");
        settings.setString("ResetOnLogon", resetOnLogon);

        SessionID sessionId = new SessionID(FixVersions.BEGINSTRING_FIX44, targetCompId, senderCompId);
        settings.setString(sessionId, "SocketConnectHost", host);
        settings.setLong(sessionId, "SocketConnectPort", port);

      	settings.setString(sessionId, "FileStorePath", "/logs/fix/session/" + senderCompId);
		settings.setString("FileLogPath", "/logs/fix/session");

//		settings.setString(sessionId, "FileStorePath", "/logs/fix/session/" + senderCompId);
//		settings.setString("FileLogPath", "/logs/fix/session");
//		settings.setString(sessionId, "FileStorePath", System.getProperty("user.dir") + "/trade-quote-source-plugins/quote-source-primexm/Files/session/" + senderCompId);
//		settings.setString("FileLogPath", System.getProperty("user.dir") + "/trade-quote-source-plugins/quote-source-primexm/Files/session");

    }
}
