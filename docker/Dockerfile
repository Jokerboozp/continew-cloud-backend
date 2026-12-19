# 通用多微服务运行时 Dockerfile（通过构建参数 JAR_FILE 指定目标可执行 JAR）
FROM eclipse-temurin:17-jre-alpine

LABEL maintainer="Jokerboozp"

ARG JAR_FILE=target/*.jar
ENV TZ=Asia/Shanghai \
    JAVA_OPTS="-Xms256m -Xmx512m -XX:+UseG1GC -Djava.security.egd=file:/dev/./urandom"

RUN apk add --no-cache tzdata \
    && ln -snf /usr/share/zoneinfo/$TZ /etc/localtime \
    && echo $TZ > /etc/timezone \
    && addgroup -S app && adduser -S app -G app

WORKDIR /app
COPY ${JAR_FILE} /app/app.jar
RUN chown -R app:app /app

USER app
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]
