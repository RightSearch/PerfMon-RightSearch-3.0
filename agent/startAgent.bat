@echo off
setlocal
set "AGENT_DIR=%~dp0"
set "JAVA_EXE=%AGENT_DIR%runtime\bin\java.exe"
if not exist "%JAVA_EXE%" set "JAVA_EXE=java"
"%JAVA_EXE%" -jar "%AGENT_DIR%CMDRunner.jar" --tool PerfMonAgent %*
exit /b %ERRORLEVEL%
