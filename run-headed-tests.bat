@echo off
echo ========================================
echo Running Selenium Tests in Headed Mode
echo ========================================
echo.
echo This will open Chrome browser windows for each test
echo You will see the automation in action!
echo.
pause

echo.
echo Running: Fixed Network Latency Test
echo.
mvn test -Dtest=FixedNetworkLatencyTest#testUserDataLoadFixed

echo.
echo ========================================
echo Test execution complete!
echo ========================================
pause
