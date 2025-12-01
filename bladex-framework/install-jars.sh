#!/bin/bash

# 安装所有预编译的 BladeX JAR 到本地 Maven 仓库

cd "$(dirname "$0")"

# 获取所有 JAR 文件（排除 sources 和 javadoc）
jars=$(find . -path "*/target/*.jar" -type f ! -name "*-sources.jar" ! -name "*-javadoc.jar" | sort)

count=0
success=0
failed=0

for jar in $jars; do
  count=$((count + 1))
  # 获取对应的 pom.xml
  dir=$(dirname "$jar")
  dir=$(dirname "$dir")
  pom="$dir/pom.xml"
  flattened_pom="$dir/.flattened-pom.xml"
  
  if [ -f "$flattened_pom" ]; then
    echo "[$count] 安装: $jar (使用 .flattened-pom.xml)"
    if mvn install:install-file -Dfile="$jar" -DpomFile="$flattened_pom" -q; then
      success=$((success + 1))
      echo "    ✓ 成功"
    else
      failed=$((failed + 1))
      echo "    ✗ 失败"
    fi
  elif [ -f "$pom" ]; then
    echo "[$count] 安装: $jar (使用 pom.xml)"
    if mvn install:install-file -Dfile="$jar" -DpomFile="$pom" -q; then
      success=$((success + 1))
      echo "    ✓ 成功"
    else
      failed=$((failed + 1))
      echo "    ✗ 失败"
    fi
  else
    echo "[$count] 跳过: $jar (找不到 POM 文件)"
    failed=$((failed + 1))
  fi
done

echo ""
echo "========================================"
echo "总计: $count, 成功: $success, 失败: $failed"
echo "========================================"
