"""Install downloaded Firebase client configs into generated Flutter projects.

Run after flutter create. Missing/mismatched config is a hard error.
Client config files are kept out of git; CI restores them from repository secrets.
"""
import json
import plistlib
import re
import shutil
from pathlib import Path

root = Path(__file__).resolve().parents[1]
source = root / 'config/firebase'
android = json.loads((source / 'google-services.json').read_text())
ios = plistlib.loads((source / 'GoogleService-Info.plist').read_bytes())
packages = [c['client_info']['android_client_info']['package_name']
            for c in android['client']]
if 'com.vts.vts_app' not in packages or ios['BUNDLE_ID'] != 'com.vts.vtsApp':
    raise SystemExit('Firebase application IDs do not match the VTS platform IDs')
if android['project_info']['project_id'] != ios['PROJECT_ID']:
    raise SystemExit('Android and iOS must use the same Firebase project')

if (root / 'android').exists():
    settings = root / 'android/settings.gradle'
    app = root / 'android/app/build.gradle'
    text = settings.read_text()
    if 'com.google.gms.google-services' not in text:
        text, count = re.subn(r'(id "dev.flutter.flutter-plugin-loader" version "1.0.0")',
                             r'\1\n    id "com.google.gms.google-services" version "4.4.2" apply false', text)
        if count != 1:
            raise SystemExit('Unsupported Android Gradle template')
        settings.write_text(text)
    text = app.read_text()
    if 'com.google.gms.google-services' not in text:
        app.write_text(text.replace('id "dev.flutter.flutter-gradle-plugin"', 'id "dev.flutter.flutter-gradle-plugin"\n    id "com.google.gms.google-services"', 1))
    shutil.copy2(source / 'google-services.json', root / 'android/app/google-services.json')

if (root / 'ios').exists():
    shutil.copy2(source / 'GoogleService-Info.plist', root / 'ios/Runner/GoogleService-Info.plist')
    project = root / 'ios/Runner.xcodeproj/project.pbxproj'
    text = project.read_text()
    if 'GoogleService-Info.plist in Resources' not in text:
        # Stable unique IDs; inserting twice is prevented by the resource check.
        text = text.replace('/* Begin PBXBuildFile section */',
            '/* Begin PBXBuildFile section */\n'
            '\t\tFC0000000000000000000001 /* GoogleService-Info.plist in Resources */ = {isa = PBXBuildFile; fileRef = FC0000000000000000000002 /* GoogleService-Info.plist */; };')
        text = text.replace('/* Begin PBXFileReference section */',
            '/* Begin PBXFileReference section */\n'
            '\t\tFC0000000000000000000002 /* GoogleService-Info.plist */ = {isa = PBXFileReference; lastKnownFileType = text.plist.xml; path = "GoogleService-Info.plist"; sourceTree = "<group>"; };')
        text, group_count = re.subn(r'(/\* Runner \*/ = \{\s*isa = PBXGroup;\s*children = \()',
            r'\1\n\t\t\t\tFC0000000000000000000002 /* GoogleService-Info.plist */,', text)
        text, resource_count = re.subn(r'(isa = PBXResourcesBuildPhase;\s*buildActionMask = \d+;\s*files = \(\s*)([^;]*?/\* LaunchScreen.storyboard in Resources \*/,)',
            r'\1FC0000000000000000000001 /* GoogleService-Info.plist in Resources */,\n\t\t\t\t\2', text)
        if group_count != 1 or resource_count != 1:
            raise SystemExit('Unsupported iOS project template; Firebase resource not installed')
        project.write_text(text)

print('Installed Firebase client configs for project ' + ios['PROJECT_ID'])
