package org.springblade.gateway.dynamic;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.cloud.gateway.event.RefreshRoutesEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Periodically checks the service registry and publishes {@link RefreshRoutesEvent}
 * whenever the set of registered services changes so gateway discovery routes stay
 * up to date regardless of service startup order.
 */
@Slf4j
@Component
public class DiscoveryRouteRefresher {

	private final DiscoveryClient discoveryClient;
	private final ApplicationEventPublisher eventPublisher;
	private final AtomicReference<Set<String>> lastServices = new AtomicReference<>();

	public DiscoveryRouteRefresher(DiscoveryClient discoveryClient, ApplicationEventPublisher eventPublisher) {
		this.discoveryClient = discoveryClient;
		this.eventPublisher = eventPublisher;
	}

	@Scheduled(fixedDelay = 10_000L, initialDelay = 10_000L)
	public void refreshIfServicesChanged() {
		try {
			List<String> services = discoveryClient.getServices();
			Set<String> current = services == null
				? Collections.emptySet()
				: Collections.unmodifiableSet(new TreeSet<>(services));
			Set<String> previous = lastServices.getAndSet(current);
			if (previous == null) {
				if (!current.isEmpty()) {
					eventPublisher.publishEvent(new RefreshRoutesEvent(this));
					log.info("Initialized gateway discovery route snapshot with {} services", current.size());
				}
				return;
			}
			if (!previous.equals(current)) {
				eventPublisher.publishEvent(new RefreshRoutesEvent(this));
				log.info("Detected service registry change ({} -> {} services); refreshed gateway routes",
					previous.size(), current.size());
			}
		} catch (Exception e) {
			log.warn("Failed to poll discovery services for gateway route refresh: {}", e.getMessage());
		}
	}

}
