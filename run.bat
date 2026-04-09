@echo off
echo Compilando APK...
call .\gradlew assembleDebug
if %errorlevel% neq 0 (
    echo BUILD FAILED
    pause
    exit /b 1
)

echo Instalando en emulador...
C:\Users\Pc\AppData\Local\Android\Sdk\platform-tools\adb.exe -s 127.0.0.1:21513 install -r app\build\outputs\apk\debug\app-debug.apk

echo Lanzando app...
C:\Users\Pc\AppData\Local\Android\Sdk\platform-tools\adb.exe -s 127.0.0.1:21513 shell am start -n com.robotlimpiadorsonido.blogspot/.MainActivity

echo Listo!
