package org.trade.activity.util;

import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.Executor;


@Slf4j
public class ThreadPool {

	public static final String EXECUTOR_PROCESS = "pRrocessExecutor";
	private static ThreadPool instance = new ThreadPool();

	public static ThreadPool instance() {
		return instance;
	}

	public void runProcess(Runnable command) {
		Executor executor = SpringUtils.getBean(EXECUTOR_PROCESS);
		if (executor != null) {
			executor.execute(command);
		}else {
			log.warn("未找到指定线程池，命令未被提交");
		}
	}
}
