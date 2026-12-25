package org.springblade.common.launch;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationFailedEvent;
import org.springframework.context.ApplicationListener;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.IntConsumer;

/**
 * Ensures the JVM exits with a non-zero code after Spring Boot startup fails,
 * preventing containers from staying alive as zombie processes when non-daemon
 * client threads (such as Redisson, Nacos gRPC, or Sentinel) outlive main().
 */
@Slf4j
public class StartupFailureExitListener implements ApplicationListener<ApplicationFailedEvent> {

	public static final String ENABLED_PROPERTY = "vts.startup.exit-on-failure";
	public static final String ENABLED_ENV = "VTS_STARTUP_EXIT_ON_FAILURE";
	static final long DEFAULT_GRACE_TIMEOUT_MILLIS = 45_000L;
	static final long DEFAULT_HALT_TIMEOUT_MILLIS = 5_000L;
	static final int FAILURE_EXIT_CODE = 1;

	private final String appName;
	private final long graceTimeoutMillis;
	private final long haltTimeoutMillis;
	private final IntConsumer exitAction;
	private final IntConsumer haltAction;
	private final AtomicBoolean triggered = new AtomicBoolean(false);

	public StartupFailureExitListener(String appName) {
		this(
			appName,
			DEFAULT_GRACE_TIMEOUT_MILLIS,
			DEFAULT_HALT_TIMEOUT_MILLIS,
			System::exit,
			code -> Runtime.getRuntime().halt(code)
		);
	}

	StartupFailureExitListener(
		String appName,
		long graceTimeoutMillis,
		long haltTimeoutMillis,
		IntConsumer exitAction,
		IntConsumer haltAction
	) {
		this.appName = appName;
		this.graceTimeoutMillis = graceTimeoutMillis;
		this.haltTimeoutMillis = haltTimeoutMillis;
		this.exitAction = exitAction;
		this.haltAction = haltAction;
	}

	public static boolean isEnabled() {
		String prop = System.getProperty(ENABLED_PROPERTY);
		if (prop != null && !prop.isBlank()) {
			return Boolean.parseBoolean(prop.trim());
		}
		String env = System.getenv(ENABLED_ENV);
		if (env != null && !env.isBlank()) {
			return Boolean.parseBoolean(env.trim());
		}
		return true;
	}

	@Override
	public void onApplicationEvent(ApplicationFailedEvent event) {
		if (!triggered.compareAndSet(false, true)) {
			return;
		}
		Thread failedThread = Thread.currentThread();
		Thread watchdog = new Thread(() -> waitAndForceExit(failedThread), "vts-startup-failure-exit");
		watchdog.setDaemon(true);
		watchdog.start();
	}

	private void waitAndForceExit(Thread failedThread) {
		try {
			failedThread.join(graceTimeoutMillis);
		} catch (InterruptedException ignored) {
			Thread.currentThread().interrupt();
		}

		boolean timedOut = failedThread.isAlive();
		String message = timedOut
			? String.format("[%s] Startup failed and shutdown cleanup exceeded %dms; forcing JVM exit(%d)",
				appName, graceTimeoutMillis, FAILURE_EXIT_CODE)
			: String.format("[%s] Startup failed and non-daemon threads kept JVM alive after main thread exited; forcing JVM exit(%d)",
				appName, FAILURE_EXIT_CODE);
		log.error(message);
		System.err.println(message);

		Thread haltWatchdog = new Thread(() -> {
			try {
				Thread.sleep(haltTimeoutMillis);
			} catch (InterruptedException ignored) {
				Thread.currentThread().interrupt();
				return;
			}
			String haltMessage = String.format("[%s] JVM did not exit within %dms after exit(%d); forcing halt(%d)",
				appName, haltTimeoutMillis, FAILURE_EXIT_CODE, FAILURE_EXIT_CODE);
			System.err.println(haltMessage);
			haltAction.accept(FAILURE_EXIT_CODE);
		}, "vts-startup-failure-halt");
		haltWatchdog.setDaemon(true);
		haltWatchdog.start();

		try {
			exitAction.accept(FAILURE_EXIT_CODE);
		} catch (Throwable t) {
			System.err.println(String.format("[%s] exit(%d) threw %s; forcing halt(%d)",
				appName, FAILURE_EXIT_CODE, t, FAILURE_EXIT_CODE));
			haltAction.accept(FAILURE_EXIT_CODE);
		}
	}

}
