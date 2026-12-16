package org.springblade.gateway.dynamic;

import org.junit.jupiter.api.Test;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.cloud.gateway.event.RefreshRoutesEvent;
import org.springframework.context.ApplicationEventPublisher;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DiscoveryRouteRefresherTest {

	@Test
	void publishesRefreshEventOnlyWhenServiceSetChanges() {
		DiscoveryClient discoveryClient = mock(DiscoveryClient.class);
		ApplicationEventPublisher publisher = mock(ApplicationEventPublisher.class);
		DiscoveryRouteRefresher refresher = new DiscoveryRouteRefresher(discoveryClient, publisher);

		when(discoveryClient.getServices()).thenReturn(List.of("blade-auth", "trade-core"));
		refresher.refreshIfServicesChanged();
		verify(publisher, times(1)).publishEvent(any(RefreshRoutesEvent.class));

		// Same services in a different order should not trigger another refresh.
		when(discoveryClient.getServices()).thenReturn(List.of("trade-core", "blade-auth"));
		refresher.refreshIfServicesChanged();
		verify(publisher, times(1)).publishEvent(any(RefreshRoutesEvent.class));

		// Newly registered service should trigger a refresh.
		when(discoveryClient.getServices()).thenReturn(List.of("blade-auth", "trade-core", "trade-crm"));
		refresher.refreshIfServicesChanged();
		verify(publisher, times(2)).publishEvent(any(RefreshRoutesEvent.class));
	}

	@Test
	void ignoresDiscoveryClientErrorsWithoutThrowing() {
		DiscoveryClient discoveryClient = mock(DiscoveryClient.class);
		ApplicationEventPublisher publisher = mock(ApplicationEventPublisher.class);
		DiscoveryRouteRefresher refresher = new DiscoveryRouteRefresher(discoveryClient, publisher);

		when(discoveryClient.getServices()).thenThrow(new RuntimeException("nacos unavailable"));
		refresher.refreshIfServicesChanged();
		verify(publisher, never()).publishEvent(any(RefreshRoutesEvent.class));
	}

}
