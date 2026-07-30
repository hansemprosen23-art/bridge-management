@echo off
if not exist ".mvn\wrapper" mkdir ".mvn\wrapper"
if not exist ".mvn\wrapper\maven-wrapper.jar" (
    powershell -NoProfile -ExecutionPolicy Bypass -Command "Invoke-WebRequest -Uri 'https://repo.maven.apache.org/maven2/org/apache/maven/wrapper/maven-wrapper/3.3.2/maven-wrapper-3.3.2.jar' -OutFile '.mvn\wrapper\maven-wrapper.jar'"
)
