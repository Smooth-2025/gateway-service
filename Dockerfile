FROM amazoncorretto:21
LABEL description="Smooth-APIgateway"
EXPOSE 8080
COPY build/libs/*.jar /app.jar
CMD ["java", "-jar", "/app.jar"]