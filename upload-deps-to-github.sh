#!/bin/bash
set -e

# GitHub Packages Maven 发布脚本
# 将 misc/ 目录中的第三方依赖上传到 GitHub Packages

GITHUB_USER="jong-un-1"
GITHUB_REPO="stellux-projects"
GITHUB_TOKEN="${GITHUB_TOKEN:-$(gh auth token)}"

# 创建临时 Maven settings.xml
TEMP_SETTINGS="/tmp/maven-settings-upload-$(date +%s).xml"
cat > "$TEMP_SETTINGS" << EOF
<?xml version="1.0" encoding="UTF-8"?>
<settings xmlns="http://maven.apache.org/SETTINGS/1.0.0"
          xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
          xsi:schemaLocation="http://maven.apache.org/SETTINGS/1.0.0 
          http://maven.apache.org/xsd/settings-1.0.0.xsd">
  <servers>
    <server>
      <id>github</id>
      <username>${GITHUB_USER}</username>
      <password>${GITHUB_TOKEN}</password>
    </server>
  </servers>
</settings>
EOF

echo "======================================"
echo "上传依赖到 GitHub Packages"
echo "Repository: ${GITHUB_USER}/${GITHUB_REPO}"
echo "Settings: $TEMP_SETTINGS"
echo "======================================"

REPO_URL="https://maven.pkg.github.com/${GITHUB_USER}/${GITHUB_REPO}"
cd misc

# 上传 taobao-sdk
echo ""
echo ">>> 上传 taobao-sdk..."
mvn deploy:deploy-file \
  -DgroupId=com.taobao \
  -DartifactId=taobao-sdk \
  -Dversion=20201116 \
  -Dpackaging=jar \
  -Dfile=taobao-sdk-20201116.jar \
  -DpomFile=taobao-sdk-20201116.pom \
  -DrepositoryId=github \
  -Durl="${REPO_URL}" \
  -s "$TEMP_SETTINGS"

# 上传 smsi-sdk
echo ""
echo ">>> 上传 smsi-sdk..."
mvn deploy:deploy-file \
  -DgroupId=org.smsi \
  -DartifactId=smsi-sdk \
  -Dversion=1.0.0 \
  -Dpackaging=jar \
  -Dfile=smsi-sdk-1.0.0.jar \
  -DpomFile=smsi-sdk-1.0.0.pom \
  -DrepositoryId=github \
  -Durl="${REPO_URL}" \
  -s "$TEMP_SETTINGS"

# 上传 cregis-java-sdk (parent pom)
echo ""
echo ">>> 上传 cregis-java-sdk (parent)..."
mvn deploy:deploy-file \
  -DgroupId=com.cregis \
  -DartifactId=cregis-java-sdk \
  -Dversion=3.0.0 \
  -Dpackaging=pom \
  -Dfile=cregis-java-sdk-3.0.0.pom \
  -DpomFile=cregis-java-sdk-3.0.0.pom \
  -DrepositoryId=github \
  -Durl="${REPO_URL}" \
  -s "$TEMP_SETTINGS"

# 上传 cregis-sdk-core
echo ""
echo ">>> 上传 cregis-sdk-core..."
mvn deploy:deploy-file \
  -DgroupId=com.cregis \
  -DartifactId=cregis-sdk-core \
  -Dversion=3.0.0 \
  -Dpackaging=jar \
  -Dfile=cregis-sdk-core-3.0.0.jar \
  -DpomFile=cregis-sdk-core-3.0.0.pom \
  -DrepositoryId=github \
  -Durl="${REPO_URL}" \
  -s "$TEMP_SETTINGS"

# 上传 cregis-sdk-spring-boot-starter
echo ""
echo ">>> 上传 cregis-sdk-spring-boot-starter..."
mvn deploy:deploy-file \
  -DgroupId=com.cregis \
  -DartifactId=cregis-sdk-spring-boot-starter \
  -Dversion=3.0.0 \
  -Dpackaging=jar \
  -Dfile=cregis-sdk-spring-boot-starter-3.0.0.jar \
  -DpomFile=cregis-sdk-spring-boot-starter-3.0.0.pom \
  -DrepositoryId=github \
  -Durl="${REPO_URL}" \
  -s "$TEMP_SETTINGS"

echo ""
echo "======================================"
echo "✓ 所有依赖上传完成！"
echo "======================================"
echo ""
echo "清理临时文件..."
rm -f "$TEMP_SETTINGS"
echo "✓ 完成"
