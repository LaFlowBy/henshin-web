const fs = require('fs');
const path = require('path');

// Create images directory if it doesn't exist
const imagesDir = path.join(__dirname, 'lib', 'frontend', 'images');
if (!fs.existsSync(imagesDir)) {
    fs.mkdirSync(imagesDir, { recursive: true });
}

// Copy images from henshin-glsp images directory
const sourceImagesDir = path.join(__dirname, '..', 'henshin-glsp', 'images');
if (fs.existsSync(sourceImagesDir)) {
    const files = fs.readdirSync(sourceImagesDir);
    files.forEach(file => {
        if (file.match(/\.(png|jpg|jpeg|gif|svg)$/i)) {
            const srcPath = path.join(sourceImagesDir, file);
            const destPath = path.join(imagesDir, file);
            fs.copyFileSync(srcPath, destPath);
        }
    });
}