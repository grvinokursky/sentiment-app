package ru.mifi.sentiment;

import io.javalin.Javalin;
import io.micrometer.prometheusmetrics.PrometheusConfig;
import io.micrometer.prometheusmetrics.PrometheusMeterRegistry;
import io.micrometer.core.instrument.binder.jvm.JvmMemoryMetrics;
import io.micrometer.core.instrument.binder.jvm.JvmGcMetrics;
import io.micrometer.core.instrument.binder.jvm.JvmThreadMetrics;
import io.micrometer.core.instrument.binder.system.ProcessorMetrics;

public class App {
    public static void main(String[] args) {
        PrometheusMeterRegistry registry = new PrometheusMeterRegistry(PrometheusConfig.DEFAULT);

        new JvmMemoryMetrics().bindTo(registry);
        new JvmGcMetrics().bindTo(registry);
        new JvmThreadMetrics().bindTo(registry);
        new ProcessorMetrics().bindTo(registry);

        Javalin app = Javalin.create(config -> {
            config.showJavalinBanner = false;
        });

        app.get("/api/sentiment", ctx -> {
            String text = ctx.queryParam("text");
            if (text == null || text.isBlank()) {
                ctx.status(400).json("{\"error\":\"параметр text обязателен\"}");
                return;
            }
            String sentiment = mockSentiment(text);
            ctx.json("{\"text\":\"" + escape(text) + "\",\"sentiment\":\"" + sentiment + "\"}");
        });

        app.get("/actuator/prometheus", ctx -> {
            ctx.contentType("text/plain; version=0.0.4; charset=utf-8");
            ctx.result(registry.scrape());
        });

        app.get("/health", ctx -> ctx.result("ok"));

        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        app.start(port);
        System.out.println("Приложение запущено на порту " + port);
    }

    private static String mockSentiment(String text) {
        String lower = text.toLowerCase();
        if (lower.contains("good") || lower.contains("great") || lower.contains("excellent")
                || lower.contains("хорош") || lower.contains("отличн")) {
            return "positive";
        }
        if (lower.contains("bad") || lower.contains("terrible") || lower.contains("awful")
                || lower.contains("плох") || lower.contains("ужасн")) {
            return "negative";
        }
        return "neutral";
    }

    private static String escape(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
