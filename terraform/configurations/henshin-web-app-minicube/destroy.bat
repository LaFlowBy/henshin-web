@echo off
REM Destruction script for Theia Cloud on Minikube (Windows)

echo 🗑️ Starting Theia Cloud cleanup on Minikube...

echo 🔄 Destroying Terraform resources...
terraform destroy -auto-approve
if %ERRORLEVEL% neq 0 (
    echo ❌ Terraform destroy failed.
    exit /b 1
)

echo ✅ Terraform resources destroyed successfully!

REM Ask if user wants to stop minikube
set /p "choice=Do you want to stop Minikube cluster as well? (y/N): "
if /i "%choice%"=="y" (
    echo 🔄 Stopping Minikube cluster...
    minikube stop
    echo ✅ Minikube stopped.
    
    set /p "delete_choice=Do you want to delete the Minikube cluster completely? (y/N): "
    if /i "%delete_choice%"=="y" (
        echo 🗑️ Deleting Minikube cluster...
        minikube delete
        echo ✅ Minikube cluster deleted.
    )
) else (
    echo ℹ️ Minikube cluster left running.
)

echo ✅ Cleanup completed!

pause