from pathlib import Path
import plistlib
import xml.etree.ElementTree as ET

root = Path(__file__).resolve().parents[1]

# The resolved Android lifecycle plugin requires API 35 even with Flutter 3.24.
android_build = root / 'android/app/build.gradle'
if android_build.exists():
    android_build.write_text(android_build.read_text().replace(
        'compileSdk = flutter.compileSdkVersion', 'compileSdk = 35'))

android = root / 'android/app/src/main/AndroidManifest.xml'
if android.exists():
    ns = 'http://schemas.android.com/apk/res/android'
    ET.register_namespace('android', ns)
    tree = ET.parse(android)
    manifest = tree.getroot()
    for permission in ('android.permission.INTERNET', 'android.permission.POST_NOTIFICATIONS'):
        if not any(item.get(f'{{{ns}}}name') == permission for item in manifest.findall('uses-permission')):
            ET.SubElement(manifest, 'uses-permission', {f'{{{ns}}}name': permission})
    application = manifest.find('application')
    if application is None:
        raise SystemExit('Android application element is missing')
    # Reuse the same product mark as the web client and Flutter sign-in.
    logo = root / 'assets/baygold.png'
    icon = android.parent / 'res/drawable-nodpi/baygold.png'
    icon.parent.mkdir(parents=True, exist_ok=True)
    icon.write_bytes(logo.read_bytes())
    application.set(f'{{{ns}}}label', 'BayGold')
    application.set(f'{{{ns}}}icon', '@drawable/baygold')
    # Embedded TradingView serves bundled assets from an ephemeral loopback port.
    application.set(f'{{{ns}}}networkSecurityConfig', '@xml/vts_network_security')
    network = android.parent / 'res/xml/vts_network_security.xml'
    network.parent.mkdir(parents=True, exist_ok=True)
    network.write_text("""<?xml version="1.0" encoding="utf-8"?>
<network-security-config>
    <base-config cleartextTrafficPermitted="false" />
    <domain-config cleartextTrafficPermitted="true">
        <domain>127.0.0.1</domain>
        <domain>localhost</domain>
    </domain-config>
</network-security-config>
""")
    activity = None
    for candidate in application.findall('activity'):
        if candidate.get(f'{{{ns}}}name') == '.MainActivity':
            activity = candidate
            break
    if activity is None:
        raise SystemExit('Android MainActivity is missing')
    exists = any(filter_node.get(f'{{{ns}}}scheme') == 'vtsapp' for intent in activity.findall('intent-filter') for filter_node in intent.findall('data'))
    if not exists:
        intent = ET.SubElement(activity, 'intent-filter')
        ET.SubElement(intent, 'action', {f'{{{ns}}}name': 'android.intent.action.VIEW'})
        ET.SubElement(intent, 'category', {f'{{{ns}}}name': 'android.intent.category.DEFAULT'})
        ET.SubElement(intent, 'category', {f'{{{ns}}}name': 'android.intent.category.BROWSABLE'})
        ET.SubElement(intent, 'data', {f'{{{ns}}}scheme': 'vtsapp', f'{{{ns}}}host': 'kyc-result'})
    tree.write(android, encoding='utf-8', xml_declaration=True)

ios_info = root / 'ios/Runner/Info.plist'
if ios_info.exists():
    with ios_info.open('rb') as handle:
        info = plistlib.load(handle)
    info['CFBundleDisplayName'] = 'BayGold'
    entries = info.setdefault('CFBundleURLTypes', [])
    if not any('vtsapp' in item.get('CFBundleURLSchemes', []) for item in entries):
        entries.append({'CFBundleTypeRole': 'Editor', 'CFBundleURLName': 'com.vts.vts_app', 'CFBundleURLSchemes': ['vtsapp']})
    with ios_info.open('wb') as handle:
        plistlib.dump(info, handle, sort_keys=False)
