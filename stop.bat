@echo off
echo Stopping all CampusEats services...
taskkill /f /im java.exe 2>nul
taskkill /f /im node.exe 2>nul
echo Done.
pause
