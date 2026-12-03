const { getDefaultConfig } = require('expo/metro-config')
const path = require('path')
const config = getDefaultConfig(__dirname)
config.watchFolders = [
    ...(config.watchFolders || []),
    path.resolve(__dirname, '../packages'),
    path.resolve(__dirname, '../vts-client/src/utils'),
]
module.exports = config
