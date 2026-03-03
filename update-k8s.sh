#!/bin/bash
echo "🛑 Переключаем Docker на Minikube..."
eval $(minikube docker-env)

echo "🏗️  Собираем проект..."
./gradlew clean build

echo "🐳 Собираем Docker образ..."
docker build -t tasktracker:latest .

echo "🚀 Обновляем поды в Kubernetes..."
kubectl rollout restart deployment tasktracker

echo "📊 Статус подов:"
kubectl get pods

echo "✅ Готово! URL:"
minikube service tasktracker-service --url