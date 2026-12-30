# 多阶段构建：Maven 编译（前端构建产物已在 src/main/resources/static 中），运行时只带 JRE
FROM maven:3.9-eclipse-temurin-11 AS build
WORKDIR /build
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B -q -DskipTests package

FROM eclipse-temurin:11-jre

ENV TZ=Asia/Shanghai \
    JAVA_OPTS="-Xms256m -Xmx512m"

WORKDIR /app

COPY --from=build /build/target/study-room-security-1.0.0.jar /app/app.jar

# 容器内端口由 PORT / SERVER_PORT 环境变量决定，默认 8080
EXPOSE 8080

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/app.jar"]
