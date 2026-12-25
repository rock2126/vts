package org.springblade.common.launch;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.context.event.ApplicationFailedEvent;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StartupFailureExitListenerTest {

	@AfterEach
	void clearProperty() {
		System.clearProperty(StartupFailureExitListener.ENABLED_PROPERTY);
	}

	@Test
	void forcesExitPromptlyAfterFailingThreadFinishes() throws Exception {
		CountDownLatch exitCalled = new CountDownLatch(1);
		AtomicInteger exitCode = new AtomicInteger(-1);
		AtomicInteger exitInvocations = new AtomicInteger(0);
		StartupFailureExitListener listener = new StartupFailureExitListener(
			"blade-auth",
			10_000L,
			10_000L,
			code -> {
				exitInvocations.incrementAndGet();
				exitCode.set(code);
				exitCalled.countDown();
			},
			code -> {
			}
		);

		ApplicationFailedEvent event = new ApplicationFailedEvent(
			new SpringApplication(Object.class),
			new String[0],
			null,
			new RuntimeException("Client not connected, current status:STARTING")
		);

		Thread failingThread = new Thread(() -> {
			listener.onApplicationEvent(event);
			listener.onApplicationEvent(event);
		}, "test-failing-main");
		failingThread.start();
		failingThread.join(2_000L);

		assertTrue(exitCalled.await(2_000L, TimeUnit.MILLISECONDS),
			"Expected exit action to run immediately after failing thread ended");
		assertEquals(1, exitCode.get());
		assertEquals(1, exitInvocations.get(), "Repeated failure events should only trigger exit once");
	}

	@Test
	void forcesExitAfterGraceTimeoutWhenCleanupHangs() throws Exception {
		CountDownLatch exitCalled = new CountDownLatch(1);
		CountDownLatch releaseHangingThread = new CountDownLatch(1);
		AtomicInteger exitCode = new AtomicInteger(-1);
		StartupFailureExitListener listener = new StartupFailureExitListener(
			"blade-auth",
			80L,
			10_000L,
			code -> {
				exitCode.set(code);
				exitCalled.countDown();
			},
			code -> {
			}
		);

		ApplicationFailedEvent event = new ApplicationFailedEvent(
			new SpringApplication(Object.class),
			new String[0],
			null,
			new RuntimeException("startup failure")
		);

		Thread hangingThread = new Thread(() -> {
			listener.onApplicationEvent(event);
			try {
				releaseHangingThread.await(5_000L, TimeUnit.MILLISECONDS);
			} catch (InterruptedException ignored) {
				Thread.currentThread().interrupt();
			}
		}, "test-hanging-main");
		hangingThread.start();

		try {
			assertTrue(exitCalled.await(2_000L, TimeUnit.MILLISECONDS),
				"Expected exit action after grace timeout even when cleanup hangs");
			assertEquals(1, exitCode.get());
		} finally {
			releaseHangingThread.countDown();
			hangingThread.join(2_000L);
		}
	}

	@Test
	void fallsBackToHaltWhenExitActionHangs() throws Exception {
		CountDownLatch haltCalled = new CountDownLatch(1);
		CountDownLatch releaseExit = new CountDownLatch(1);
		AtomicInteger haltCode = new AtomicInteger(-1);
		StartupFailureExitListener listener = new StartupFailureExitListener(
			"blade-auth",
			50L,
			80L,
			code -> {
				try {
					releaseExit.await(5_000L, TimeUnit.MILLISECONDS);
				} catch (InterruptedException ignored) {
					Thread.currentThread().interrupt();
				}
			},
			code -> {
				haltCode.set(code);
				haltCalled.countDown();
			}
		);

		ApplicationFailedEvent event = new ApplicationFailedEvent(
			new SpringApplication(Object.class),
			new String[0],
			null,
			new RuntimeException("startup failure")
		);

		Thread failingThread = new Thread(() -> listener.onApplicationEvent(event), "test-halt-main");
		failingThread.start();
		failingThread.join(2_000L);

		try {
			assertTrue(haltCalled.await(2_000L, TimeUnit.MILLISECONDS),
				"Expected halt fallback when exit action hangs");
			assertEquals(1, haltCode.get());
		} finally {
			releaseExit.countDown();
		}
	}

	@Test
	void launcherServiceRegistersListenerByDefaultAndRespectsDisableFlag() {
		LauncherServiceImpl launcher = new LauncherServiceImpl();

		SpringApplicationBuilder defaultBuilder = new SpringApplicationBuilder(Object.class);
		launcher.launcher(defaultBuilder, "blade-auth", "prod", false);
		assertTrue(
			defaultBuilder.application().getListeners().stream().anyMatch(StartupFailureExitListener.class::isInstance),
			"Expected StartupFailureExitListener to be registered by default"
		);

		System.setProperty(StartupFailureExitListener.ENABLED_PROPERTY, "false");
		assertFalse(StartupFailureExitListener.isEnabled());
		SpringApplicationBuilder disabledBuilder = new SpringApplicationBuilder(Object.class);
		launcher.launcher(disabledBuilder, "blade-auth", "prod", false);
		assertFalse(
			disabledBuilder.application().getListeners().stream().anyMatch(StartupFailureExitListener.class::isInstance),
			"Expected StartupFailureExitListener to be skipped when explicitly disabled"
		);
	}

}
