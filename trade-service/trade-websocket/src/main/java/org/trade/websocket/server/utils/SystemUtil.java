package org.trade.websocket.server.utils;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import io.jsonwebtoken.Claims;
import org.springblade.core.jwt.JwtUtil;
import org.springblade.core.launch.constant.TokenConstant;
import org.springblade.core.redis.cache.BladeRedis;
import org.springblade.core.secure.BladeUser;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.constant.BladeConstant;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.SpringUtil;
import org.springblade.core.tool.utils.StringUtil;
import org.trade.websocket.enmus.MoreClientSet;
import org.trade.websocket.enmus.OnlineStatus;
import org.trade.websocket.enmus.SessionKey;
import org.trade.websocket.entity.ClientInfo;
import org.trade.websocket.server.session.Session;
import org.trade.websocket.service.IClientInfoService;
import org.springblade.system.cache.ParamCache;

import java.util.List;

import static org.trade.websocket.constant.AppConst.PARAM_CACHE_KEY_SETTING_MORE_CLIENT_CONNECTION;

/**
 * 系统模块 工具类
 */
public class SystemUtil {

	/**
	 * Redis连接
	 */
	private static BladeRedis bladeRedis;

	public static BladeRedis getBladeRedis() {
		if (bladeRedis == null) {
			bladeRedis = SpringUtil.getBean(BladeRedis.class);
		}
		return bladeRedis;
	}

	private static IClientInfoService clientInfoService;

	public static IClientInfoService getClientInfoService() {
		if (clientInfoService == null) {
			clientInfoService = SpringUtil.getBean(IClientInfoService.class);
		}
		return clientInfoService;
	}

	/**
	 * 校验token是否有效
	 *
	 * @param token
	 * @return
	 */
	public record Login(BladeUser user, long expiresAtMillis) {}

	public static Login userLoginAuth(String token) {
		String localToken = JwtUtil.getToken(TokenConstant.BEARER + " " + token);
		if (StringUtil.isBlank(localToken)) return null;
		Claims claims = AuthUtil.parseJWT(localToken);
		if (claims == null || claims.getExpiration() == null) return null;
		long expiresAt = claims.getExpiration().getTime();
		if (expiresAt <= System.currentTimeMillis()) return null;
		BladeUser user = AuthUtil.getUser(claims);
		if (user.getUserId() == null || user.getUserId() <= 0 || StringUtil.isBlank(user.getTenantId())) return null;
		user.setUserName(Func.toStr(claims.get(TokenConstant.REAL_NAME)));
		return new Login(user, expiresAt);
	}

	/**
	 * 是否禁止多客户端连接
	 *
	 * @param tenantId
	 * @return true禁止，false允许
	 */
	public static boolean isForbidMoreClientConnection(String tenantId) {
		// 获取租户级别设置（1禁止，2允许）
		Integer tenantSetting = getBladeRedis().get(String.format("%s.%s", tenantId, PARAM_CACHE_KEY_SETTING_MORE_CLIENT_CONNECTION));
		if (Func.isEmpty(tenantSetting)) {
			// 获取系统默认设置
			Integer defaultSetting = Func.toInt(ParamCache.getValue(PARAM_CACHE_KEY_SETTING_MORE_CLIENT_CONNECTION), MoreClientSet.ALLOW_CONNECTION.getType());
			return MoreClientSet.FORBID_CONNECTION.getType() == defaultSetting;
		}

		return MoreClientSet.FORBID_CONNECTION.getType() == tenantSetting;
	}

	/**
	 * 更新用户连接信息
	 *
	 * @param session
	 * @param sessionNum 会话数量，为0时，默认客户端离线
	 * @return
	 */
	public static boolean updateClientInfo(Session session, int sessionNum) {
		List<ClientInfo> clientInfoList = getClientInfoService().list(Wrappers.<ClientInfo>lambdaQuery()
				.eq(ClientInfo::getIsDeleted, BladeConstant.DB_NOT_DELETED)
				.eq(ClientInfo::getTenantId, session.getTenantId())
				.eq(ClientInfo::getUserId, session.getUserId()));
		// 列表为空，并且上线时插入数据
		if (Func.isNotEmpty(clientInfoList)) {
			ClientInfo clientInfo = clientInfoList.get(0);
			clientInfo.setUserName(Func.toStr(session.getAttribute(SessionKey.UserName)));
			clientInfo.setStatus(sessionNum> 0 ? OnlineStatus.ONLINE.getCode() : OnlineStatus.OFFLINE.getCode());
			clientInfo.setSessionNum(sessionNum);
			return getClientInfoService().updateById(clientInfo);
		} else {
			ClientInfo clientInfo = new ClientInfo();
			clientInfo.setTenantId(session.getTenantId());
			clientInfo.setUserId(session.getUserId());
			clientInfo.setUserName(Func.toStr(session.getAttribute(SessionKey.UserName)));
			clientInfo.setStatus(sessionNum> 0 ? OnlineStatus.ONLINE.getCode() : OnlineStatus.OFFLINE.getCode());
			clientInfo.setSessionNum(sessionNum);
			return getClientInfoService().save(clientInfo);
		}
	}

}
