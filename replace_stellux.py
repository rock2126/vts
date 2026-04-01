import os

root = '/Users/jong-un/vts-projects'
skip_dirs = {'.git', 'target', 'node_modules', '.idea'}
skip_exts = {'.class', '.jar', '.png', '.jpg', '.jpeg', '.gif', '.ico', '.zip', '.war', '.webp', '.svg', '.ttf', '.woff', '.woff2', '.eot', '.otf', '.mp4', '.mp3'}

def replace_content(content):
    content = content.replace('VTS', 'VTS')
    content = content.replace('VTS', 'VTS')
    content = content.replace('VTS', 'VTS')
    content = content.replace('vts', 'vts')
    return content

count = 0
for dirpath, dirnames, filenames in os.walk(root):
    dirnames[:] = [d for d in dirnames if d not in skip_dirs]
    for fname in filenames:
        ext = os.path.splitext(fname)[1].lower()
        if ext in skip_exts:
            continue
        fpath = os.path.join(dirpath, fname)
        try:
            with open(fpath, 'r', encoding='utf-8', errors='strict') as f:
                content = f.read()
            if 'vts' in content.lower():
                new_content = replace_content(content)
                if new_content != content:
                    with open(fpath, 'w', encoding='utf-8') as f:
                        f.write(new_content)
                    count += 1
                    print('Updated:', fpath.replace(root + '/', ''))
        except (UnicodeDecodeError, PermissionError, IsADirectoryError):
            pass

print(f'\nTotal files updated: {count}')
