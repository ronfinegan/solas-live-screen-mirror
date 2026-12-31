#!/usr/bin/env python3
"""Apply the Solas Live presentation to the existing, prepared PTV Mirror receiver."""
from pathlib import Path
import argparse
import re
import shutil
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]
DEFAULT_RECEIVER = Path.home() / '.cache/ptv-fire-tv/mirror-source/receiver'
ANDROID = 'http://schemas.android.com/apk/res/android'
ET.register_namespace('android', ANDROID)
A = '{' + ANDROID + '}'

def apply(receiver):
    receiver = receiver.expanduser().resolve()
    build = receiver / 'app/build.gradle.kts'
    manifest = receiver / 'app/src/main/AndroidManifest.xml'
    theme = receiver / 'app/src/main/kotlin/io/github/jqssun/airplay/ui/theme/Theme.kt'
    screen = receiver / 'app/src/main/kotlin/io/github/jqssun/airplay/ui/MainScreen.kt'
    code = build.read_text()
    if 'applicationId = "com.ptv.mirror"' not in code:
        raise SystemExit('Expected the prepared PTV Mirror receiver; no source was changed.')
    version = re.search(r'versionCode = (\d+)', code)
    if not version or int(version.group(1)) not in (15, 16, 17, 18, 19):
        raise SystemExit('Expected PTV Mirror 0.8.2–0.8.6. Review the current version before applying.')
    generated = ROOT / 'generated'
    for name in ('icon', 'foreground', 'banner', 'mark'):
        if not (generated / f'solas_mirror_{name}.png').is_file():
            raise SystemExit('Run npm ci and npm run render in fire-tv/mirror first.')

    # Keep a private local rollback copy of the exact source we are changing.
    backup = Path.home() / '.cache/ptv-fire-tv/solas-brand-backup'
    for p in (build, manifest, theme, screen):
        out = backup / p.relative_to(receiver)
        if not out.exists():
            out.parent.mkdir(parents=True, exist_ok=True)
            shutil.copy2(p, out)

    main = receiver / 'app/src/main'
    res = main / 'res'
    for directory in ('drawable-nodpi', 'mipmap-nodpi', 'mipmap-anydpi-v26', 'values'):
        (res / directory).mkdir(exist_ok=True)
    shutil.copyfile(generated / 'solas_mirror_icon.png', res / 'mipmap-nodpi/solas_mirror.png')
    for name in ('icon', 'foreground', 'banner', 'mark'):
        shutil.copyfile(generated / f'solas_mirror_{name}.png', res / f'drawable-nodpi/solas_mirror_{name}.png')
    (res / 'mipmap-anydpi-v26/solas_mirror.xml').write_text('''<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@color/solas_navy" />
    <foreground android:drawable="@drawable/solas_mirror_foreground" />
</adaptive-icon>
''')
    (res / 'values/solas_brand.xml').write_text('''<resources>
    <color name="solas_navy">#0B1424</color>
</resources>
''')
    tree = ET.parse(manifest)
    app = tree.getroot().find('application')
    if app is None:
        raise SystemExit('Application manifest is missing.')
    app.set(A + 'icon', '@drawable/solas_mirror_icon')
    app.set(A + 'roundIcon', '@drawable/solas_mirror_icon')
    app.set(A + 'banner', '@drawable/solas_mirror_banner')
    for activity in app.findall('activity'):
        if activity.get(A + 'name') == '.MainActivity':
            activity.set(A + 'icon', '@drawable/solas_mirror_icon')
            activity.set(A + 'banner', '@drawable/solas_mirror_banner')
    ET.indent(tree, space='    ')
    tree.write(manifest, encoding='utf-8', xml_declaration=True)
    for p in res.glob('values*/themes.xml'):
        tree = ET.parse(p)
        for style in tree.getroot().findall('style'):
            if style.get('name') == 'Theme.AirPlayServer':
                item = next((i for i in style.findall('item') if i.get('name') == 'android:windowBackground'), None)
                if item is None:
                    item = ET.SubElement(style, 'item', {'name': 'android:windowBackground'})
                item.text = '@color/solas_navy'
        ET.indent(tree, space='    ')
        tree.write(p, encoding='utf-8', xml_declaration=True)
    shutil.copyfile(ROOT / 'branding/SolasTheme.kt', theme)
    code = re.sub(r'versionCode = \d+', 'versionCode = 19', code, count=1)
    code = re.sub(r'versionName = "[^"]+"', 'versionName = "0.8.6"', code, count=1)
    build.write_text(code)
    source = screen.read_text()
    if 'R.drawable.solas_mirror_mark' not in source:
        old = '''                        Icon(
                            imageVector = if (audioOnlyMode) Icons.Default.MusicNote else Icons.Default.Cast,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )'''
        new = '''                        if (audioOnlyMode) {
                            Icon(Icons.Default.MusicNote, null, modifier = Modifier.size(48.dp),
                                tint = MaterialTheme.colorScheme.primary)
                        } else {
                            Image(
                                painter = androidx.compose.ui.res.painterResource(R.drawable.solas_mirror_mark),
                                contentDescription = stringResource(R.string.app_name),
                                modifier = Modifier.size(48.dp)
                            )
                        }'''
        if source.count(old) != 1:
            raise SystemExit('Overview branding location changed; review MainScreen.kt before continuing.')
        screen.write_text(source.replace(old, new))
    # Keep the application ID for in-place upgrades; update the visible product name.
    for path in main.rglob('*'):
        if path.suffix in ('.kt', '.xml'):
            text = path.read_text()
            renamed = text.replace('PTV Mirror', 'Screen Mirror').replace('IPTV Mirror', 'Screen Mirror')
            if renamed != text:
                path.write_text(renamed)
    print('Applied Solas Live branding and the Screen Mirror app name (0.8.6).')

if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--receiver', type=Path, default=DEFAULT_RECEIVER)
    apply(parser.parse_args().receiver)
