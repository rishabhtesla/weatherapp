package com.example.weather.service;

import com.example.weather.client.WeatherProvider;
import com.example.weather.model.WeatherResponse;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class WeatherServiceTest {

    @Test
    public void testPrimaryProviderSuccess() {
        WeatherProvider primary = Mockito.mock(WeatherProvider.class);
        WeatherProvider secondary = Mockito.mock(WeatherProvider.class);

        WeatherResponse expected = new WeatherResponse(25.0, 15.0);
        Mockito.when(primary.fetch()).thenReturn(expected);

        WeatherService service = new WeatherService(List.of(primary, secondary));
        WeatherResponse result = service.getWeather();

        assertEquals(expected.getTemperature_degrees(), result.getTemperature_degrees());
        assertEquals(expected.getWind_speed(), result.getWind_speed());
    }

    @Test
    public void testFailoverToSecondary() {
        WeatherProvider primary = Mockito.mock(WeatherProvider.class);
        WeatherProvider secondary = Mockito.mock(WeatherProvider.class);

        Mockito.when(primary.fetch()).thenThrow(new RuntimeException("Primary failed"));
        WeatherResponse expected = new WeatherResponse(20.0, 10.0);
        Mockito.when(secondary.fetch()).thenReturn(expected);

        WeatherService service = new WeatherService(List.of(primary, secondary));
        WeatherResponse result = service.getWeather();

        assertEquals(expected.getTemperature_degrees(), result.getTemperature_degrees());
        assertEquals(expected.getWind_speed(), result.getWind_speed());
    }

    @Test
    public void testBothProvidersFailReturnsCacheIfAvailable() {
        WeatherProvider primary = Mockito.mock(WeatherProvider.class);
        WeatherProvider secondary = Mockito.mock(WeatherProvider.class);

        Mockito.when(primary.fetch()).thenThrow(new RuntimeException("Primary failed"));
        Mockito.when(secondary.fetch()).thenThrow(new RuntimeException("Secondary failed"));

        WeatherService service = new WeatherService(List.of(primary, secondary));

        WeatherResponse cached = new WeatherResponse(30.0, 5.0);
        setPrivateCache(service, cached);

        WeatherResponse result = service.getWeather();
        assertEquals(cached.getTemperature_degrees(), result.getTemperature_degrees());
        assertEquals(cached.getWind_speed(), result.getWind_speed());
    }

    @Test
    public void testBothProvidersFailWithoutCacheThrowsException() {
        WeatherProvider primary = Mockito.mock(WeatherProvider.class);
        WeatherProvider secondary = Mockito.mock(WeatherProvider.class);

        Mockito.when(primary.fetch()).thenThrow(new RuntimeException("fail1"));
        Mockito.when(secondary.fetch()).thenThrow(new RuntimeException("fail2"));

        WeatherService service = new WeatherService(List.of(primary, secondary));

        RuntimeException ex = assertThrows(RuntimeException.class, service::getWeather);
        assertTrue(ex.getMessage().contains("failed"));
    }

    @Test
    public void testProviderReturnsNull() {
        WeatherProvider primary = Mockito.mock(WeatherProvider.class);
        WeatherProvider secondary = Mockito.mock(WeatherProvider.class);

        Mockito.when(primary.fetch()).thenReturn(null); // bad provider
        WeatherResponse expected = new WeatherResponse(28.0, 12.0);
        Mockito.when(secondary.fetch()).thenReturn(expected);

        WeatherService service = new WeatherService(List.of(primary, secondary));
        WeatherResponse result = service.getWeather();

        assertEquals(expected.getTemperature_degrees(), result.getTemperature_degrees());
    }

    @Test
    public void testMultipleProvidersWithFirstTwoFailing() {
        WeatherProvider first = Mockito.mock(WeatherProvider.class);
        WeatherProvider second = Mockito.mock(WeatherProvider.class);
        WeatherProvider third = Mockito.mock(WeatherProvider.class);

        Mockito.when(first.fetch()).thenThrow(new RuntimeException("fail1"));
        Mockito.when(second.fetch()).thenThrow(new RuntimeException("fail2"));
        WeatherResponse expected = new WeatherResponse(21.5, 8.5);
        Mockito.when(third.fetch()).thenReturn(expected);

        WeatherService service = new WeatherService(List.of(first, second, third));
        WeatherResponse result = service.getWeather();

        assertEquals(expected.getTemperature_degrees(), result.getTemperature_degrees());
    }

    @Test
    public void testCacheExpiresAfterTTL() throws InterruptedException {
        WeatherProvider provider = Mockito.mock(WeatherProvider.class);
        WeatherResponse firstResponse = new WeatherResponse(24.0, 10.0);
        WeatherResponse secondResponse = new WeatherResponse(29.0, 13.0);

        Mockito.when(provider.fetch()).thenReturn(firstResponse).thenReturn(secondResponse);

        WeatherService service = new WeatherService(List.of(provider));
        WeatherResponse result1 = service.getWeather();
        assertEquals(24.0, result1.getTemperature_degrees());

        Thread.sleep(3100); // wait more than 3 seconds for cache to expire

        WeatherResponse result2 = service.getWeather();
        assertEquals(29.0, result2.getTemperature_degrees());
    }

    // Utility method to manually inject cache
    private void setPrivateCache(WeatherService service, WeatherResponse cached) {
        try {
            var cacheField = WeatherService.class.getDeclaredField("cache");
            cacheField.setAccessible(true);
            var cache = (com.example.weather.cache.WeatherCache) cacheField.get(service);
            cache.set(cached);
        } catch (Exception e) {
            throw new RuntimeException("Failed to inject cache", e);
        }
    }
}

