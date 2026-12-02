package org.trade.market.onezero.market;

import lombok.extern.slf4j.Slf4j;
import org.springblade.core.redis.cache.BladeRedis;
import org.springblade.core.tool.utils.SpringUtil;
import org.trade.market.onezero.conf.SessionSettings;
import quickfix.*;

import static java.lang.Thread.sleep;

@Slf4j
public class Stream {

    public StreamInitiator initiator;
    public Initiator session;

	/**
	 * Redis 连接
	 */
	private BladeRedis bladeRedis;
	private synchronized BladeRedis getBladeRedis() {
		if (bladeRedis == null)  bladeRedis = SpringUtil.getBean(BladeRedis.class);
		return bladeRedis;
	}

    public Stream(SessionSettings sessionSettings) {
		try {
			MessageStoreFactory storeFactory = new FileStoreFactory(sessionSettings.settings);
			LogFactory logFactory = new FileLogFactory(sessionSettings.settings);
			MessageFactory messageFactory = new DefaultMessageFactory();
			this.initiator = new StreamInitiator(sessionSettings.quoteSource, sessionSettings.username, sessionSettings.password, sessionSettings.senderCompId, sessionSettings.targetCompId);
			Initiator acceptor = new ThreadedSocketInitiator(initiator, storeFactory, sessionSettings.settings, logFactory, messageFactory);
			this.session = acceptor;
		} catch (Exception e) {
			log.error("异常 Exception: ", e);
		}
	}

    private void waitSession() {
        int k = 0;
        while (!session.isLoggedOn()) {
            if (k == 30) {
                session.stop();
                break;
            } else {
				try {
					sleep(100);
				} catch (InterruptedException e) {
					log.error("异常 Exception: ", e);
				}
				k++;
            }
        }
    }

	/**
	 * 建立连接
	 */
    public Boolean connect() {
		MarketBookInfo.clearAll();
		try {
			session.start();
			waitSession();
			return session.isLoggedOn();
		} catch (ConfigError e) {
			log.error("异常 Exception: ", e);
			return false;
		}
    }

	/**
	 * 断开连接
	 */
    public void disconnect(){
        if (session.isLoggedOn()) {
			MarketBookInfo.clearAll();
            session.stop();
        }
    }
}
