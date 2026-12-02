module.exports = {
  '*.{ts,tsx}': [() => 'npx tsc --noEmit', 'eslint --fix', 'prettier --write'],
  '*.{md,json}': 'prettier --write',
  '**/src/libs/charting_library/bundles/*.js': (files) => files.map((file) => `node --check "${file}"`),
  '*.{css,scss,less}': ['stylelint --fix --custom-syntax postcss-scss']
}
