@echo off
chcp 65001 >nul
setlocal
cd /d "%~dp0"

powershell -NoProfile -Command "try { $r = Invoke-WebRequest -UseBasicParsing -Uri 'http://127.0.0.1:8080/login' -TimeoutSec 2; if ($r.StatusCode -eq 200) { exit 0 } else { exit 1 } } catch { exit 1 }"
if not errorlevel 1 (
    echo 系统已经在运行，正在打开浏览器...
    start "" "http://127.0.0.1:8080"
    ping -n 3 127.0.0.1 >nul
    exit /b 0
)

set "JAVA_HOME=C:\Program Files\Java\jdk-25.0.2"

if not exist "%JAVA_HOME%\bin\java.exe" (
    echo [错误] 未找到 JDK 17 以上版本，请修改本文件中的 JAVA_HOME。
    pause
    exit /b 1
)

if not exist "target\company-manage-java.jar" (
    echo [错误] 未找到 target\company-manage-java.jar，请先执行 mvn -DskipTests clean package。
    pause
    exit /b 1
)

powershell -NoProfile -Command "if (Test-NetConnection 127.0.0.1 -Port 3306 -InformationLevel Quiet) { exit 0 } else { exit 1 }"
if errorlevel 1 (
    echo [错误] MySQL 3306 端口未启动，请先启动 MySQL84 服务。
    pause
    exit /b 1
)

echo 正在启动公司员工管理系统，请稍候...
start "Company Manage Java" "%JAVA_HOME%\bin\java.exe" -jar "target\company-manage-java.jar"

powershell -NoProfile -Command "$end=(Get-Date).AddSeconds(45); while ((Get-Date) -lt $end) { try { $r=Invoke-WebRequest -UseBasicParsing -Uri 'http://127.0.0.1:8080/login' -TimeoutSec 2; if ($r.StatusCode -eq 200) { exit 0 } } catch {}; Start-Sleep -Milliseconds 500 }; exit 1"
if errorlevel 1 (
    echo [错误] 系统未能在 8080 端口启动，请查看 Java 窗口中的报错信息。
    pause
    exit /b 1
)

start "" "http://127.0.0.1:8080"
echo 启动成功，浏览器已自动打开：http://127.0.0.1:8080
ping -n 4 127.0.0.1 >nul
exit /b 0
