@echo off
echo 正在构建 JinkraPVPban 插件...

:: 检查是否安装了Maven
where mvn >nul 2>nul
if %errorlevel% neq 0 (
    echo 错误: 未找到Maven。请确保Maven已正确安装并添加到PATH环境变量中。
    pause
    exit /b 1
)

:: 执行Maven构建
mvn clean package

echo.
echo 构建完成！插件JAR文件位于 target/ 目录下。
pause