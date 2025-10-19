# ===== ЭТАП 1: СБОРКА =====
FROM maven:3.9.5-eclipse-temurin-17 AS builder
WORKDIR /app

# 1. Копируем только pom.xml и загружаем зависимости
COPY pom.xml .
RUN mvn dependency:go-offline -B

# 2. Копируем исходники и собираем JAR
COPY src ./src
RUN mvn clean package -DskipTests -B

# ===== ЭТАП 2: РАНТАЙМ =====
FROM eclipse-temurin:17-jre
WORKDIR /app

# 3. Копируем собранный JAR из предыдущего этапа
COPY --from=builder /app/target/*.jar app.jar

# 4. Открываем порт
EXPOSE 8081

# 5. Запускаем приложение
ENTRYPOINT ["java", "-jar", "app.jar"]