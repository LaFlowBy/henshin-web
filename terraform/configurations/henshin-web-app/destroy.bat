@echo off
REM Destruction script for Theia Cloud on GKE (Windows)

echo 🗑️ This will DESTROY all resources created by Terraform
echo ⚠️ This action cannot be undone!
echo.
echo 🤔 Are you sure you want to destroy all resources? (type 'yes' to confirm)
set /p response=
if not "%response%"=="yes" (
    echo ❌ Destruction cancelled
    exit /b 0
)

echo 🔧 Destroying infrastructure...
terraform destroy -auto-approve

if %ERRORLEVEL% equ 0 (
    echo ✅ All resources have been destroyed successfully!
) else (
    echo ❌ Destruction failed. Please check the output above.
    exit /b 1
)
