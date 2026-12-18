@echo off
setlocal EnableExtensions DisableDelayedExpansion
pushd "%~dp0" || exit /b 1
set "JAVA=java.exe"
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\java.exe" set "JAVA=%JAVA_HOME%\bin\java.exe"
echo Can Java 17 x64 va hai tep goc ISEKAI 1.1.1 trong thu muc nay.
"%JAVA%" -Xmx1024m -jar Pack.jar --local
if errorlevel 1 goto failed
echo Da tao xong hai goi. Giu nguyen thu muc server cu.
pause
exit /b 0
:failed
echo Loi. Khong su dung goi dang tao do. Xem THU-NGHIEM.md
pause
exit /b 1
