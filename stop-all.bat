@echo off
taskkill /F /FI "WINDOWTITLE eq eureka-server*" /FI "IMAGENAME eq cmd.exe" >nul 2>&1
for %%S in (eureka-server auth-service category-service expense-service report-service api-gateway) do taskkill /F /FI "WINDOWTITLE eq %%S*" >nul 2>&1
wmic process where "name='java.exe' and commandline like '%%-1.0.0.jar%%'" call terminate >nul 2>&1
echo All SpendWise services stopped.
