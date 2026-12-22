@echo off
setlocal
set "ADB=%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe"
set "OLLAMA=%LOCALAPPDATA%\Programs\Ollama\ollama.exe"
if not exist "%OLLAMA%" goto hata
if not exist "%ADB%" goto hata
curl.exe -fsS http://127.0.0.1:11434/api/version >nul 2>nul
if errorlevel 1 (
    start "" /min "%LOCALAPPDATA%\Programs\Ollama\ollama app.exe"
    timeout /t 6 >nul
)
"%OLLAMA%" show qwen3:1.7b >nul || goto hata
"%ADB%" -e reverse tcp:11434 tcp:11434 || goto hata
"%ADB%" -e shell am start -n tr.sorupusulasi/.MainActivity || goto hata
exit /b 0
:hata
echo Tek bir Android emulatorunun acik oldugunu, Ollama ve modelin kurulu oldugunu kontrol et.
pause
exit /b 1
