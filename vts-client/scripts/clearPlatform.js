const fs = require('fs-extra')
const path = require('path')

const dir = path.join(__dirname, '..', 'dist', 'platform')

// Branded builds replace the default assets before copying their own platform.
fs.emptyDirSync(dir)
