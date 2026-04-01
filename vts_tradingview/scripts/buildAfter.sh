cd dist

# 重命名，避免在安卓端加载不出来
mv ./_next ./next

# 替换代码中的next为next
grep -rli '_next' * | xargs -I@ sed -i '' 's/_next/next/g' @