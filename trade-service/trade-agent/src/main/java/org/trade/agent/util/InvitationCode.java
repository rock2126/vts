package org.trade.agent.util;

import org.trade.agent.constant.Constants;

import java.util.Random;

public class InvitationCode {

	private static final int CODE_LENGTH = 6;
	public static  String generateInvitationCode() {
		Random random = new Random();
		StringBuilder invitationCode = new StringBuilder(CODE_LENGTH);
		for (int i = 0; i < CODE_LENGTH; i++) {
			int index = random.nextInt(Constants.CHARACTERS.length());
			invitationCode.append(Constants.CHARACTERS.charAt(index));
		}
		return invitationCode.toString();
	}

}
