# Sentiment Analysis App (Java + Kubernetes)

REST-приложение на Java 21 (фреймворк Javalin) с mock-анализом тональности текста. Проект демонстрирует контейнеризацию, развертывание в Kubernetes (Minikube) с тремя репликами, маршрутизацию через Ingress, автомасштабирование (HPA) и мониторинг (Prometheus + Grafana).

## Технологический стек
Java 21, Javalin, Micrometer, Docker, Kubernetes, Minikube, Helm, Prometheus, Grafana.

## Структура проекта
* `src/` — исходный код приложения.
* `k8s/` — YAML-манифесты (Deployment, Service, Ingress, HPA, ServiceMonitor).
* `Dockerfile` — многоступенчатая сборка (итоговый образ ~85 MB).
* `pom.xml` — конфигурация Maven.

## Сборка и локальный запуск
```bash
docker build -t sentiment-app:1.0.0 .
docker run -d -p 8080:8080 sentiment-app:1.0.0
