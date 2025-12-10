# Stop and remove existing container if it exists
docker stop henshin-web-editor 2>$null
docker rm henshin-web-editor 2>$null

# Run the new container
docker run -d -p 3000:3000 --name henshin-web-editor henshin-web-model-transformation

# Show container status
Write-Host "Container status:"
docker ps | Select-String "henshin-web-editor"

# Show logs
Write-Host "`nContainer logs:"
docker logs henshin-web-editor

Write-Host "`nThe application should be available at: http://localhost:3000"
