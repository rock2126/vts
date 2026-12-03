// Android emulator preview uses the host's published VTS gateway.
const { withAndroidManifest, withDangerousMod } = require('expo/config-plugins')
const fs = require('node:fs/promises')
const path = require('node:path')

module.exports = ({ config }) => {
    if (process.env.EXPO_PUBLIC_VTS_ORIGIN !== 'http://10.0.2.2:8080') return config
    config = withAndroidManifest(config, (mod) => {
        const app = mod.modResults.manifest.application[0]
        app.$['android:networkSecurityConfig'] = '@xml/vts_local_gateway'
        return mod
    })
    return withDangerousMod(config, [
        'android',
        async (mod) => {
            const dir = path.join(mod.modRequest.platformProjectRoot, 'app/src/main/res/xml')
            await fs.mkdir(dir, { recursive: true })
            await fs.writeFile(
                path.join(dir, 'vts_local_gateway.xml'),
                '<network-security-config><base-config cleartextTrafficPermitted="false"/><domain-config cleartextTrafficPermitted="true"><domain includeSubdomains="false">10.0.2.2</domain><domain includeSubdomains="false">127.0.0.1</domain></domain-config></network-security-config>'
            )
            return mod
        },
    ])
}
