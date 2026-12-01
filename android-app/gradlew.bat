@echo off
setlocal
set "APP_HOME=%~dp0"
if exist "%APP_HOME%gradle\wrapper\gradle-wrapper.jar" goto run
 echo Falta gradle\wrapper\gradle-wrapper.jar. Lee README.md para copiarlo desde Android Studio.
 exit /b 1
:run
if defined JAVA_HOME (
 set "JAVACMD=%JAVA_HOME%\bin\java.exe"
) else (
 set "JAVACMD=java.exe"
)
"%JAVACMD%" -Dorg.gradle.appname=gradlew -classpath "%APP_HOME%gradle\wrapper\gradle-wrapper.jar" org.gradle.wrapper.GradleWrapperMain %*
endlocal
