#!/bin/bash

# Precision Time Widget - Quick Setup Script
# Инициализация Git репозитория и подготовка к публикации

echo "🚀 Preparing Precision Time Widget for publication..."
echo ""

# Check if git is installed
if ! command -v git &> /dev/null; then
    echo "❌ Git not installed. Installing..."
    apt-get update && apt-get install -y git
fi

# Initialize git repository if not already initialized
if [ ! -d .git ]; then
    echo "📦 Initializing git repository..."
    git init
    git branch -M main
else
    echo "✓ Git repository already initialized"
fi

# Create .gitignore if needed
if [ ! -f .gitignore ]; then
    echo "📝 Creating .gitignore..."
    cat > .gitignore << 'EOF'
# Android build files
.gradle/
.idea/
*.iml
local.properties
build/
captures/
.externalNativeBuild
.cxx
*.apk
*.ap_
*.aab
*.dex
*.class

# Output files
bin/
gen/
out/

# System files
.DS_Store
*.log
*.swp

# Gradle wrapper jar (optional - uncomment to include wrapper jar)
# !gradle/wrapper/gradle-wrapper.jar
EOF
fi

# Stage all files
echo "📋 Staging files..."
git add .

# Show status
echo ""
echo "📊 Repository status:"
git status --short

echo ""
echo "✅ Repository prepared!"
echo ""
echo "📌 Next steps:"
echo "1. Create a repository on GitHub"
echo "2. Run: git remote add origin <your-repo-url>"
echo "3. Run: git commit -m 'Initial commit: Precision Time Widget'"
echo "4. Run: git push -u origin main"
echo ""
echo "🤖 GitHub Actions will automatically build APK on push!"
