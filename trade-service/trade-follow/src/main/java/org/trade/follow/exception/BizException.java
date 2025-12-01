package org.trade.follow.exception;

public class BizException extends RuntimeException {
	private final int errorCode;
	private final String errorMessage;

	public BizException(int errorCode, String errorMessage) {
		super(errorMessage);
		this.errorCode = errorCode;
		this.errorMessage = errorMessage;
	}

	public int getErrorCode() {
		return errorCode;
	}

	public String getErrorMessage() {
		return errorMessage;
	}
}
