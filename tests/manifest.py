from pathlib import Path
import os,subprocess,zipfile
root=Path(__file__).resolve().parents[1]
apk=root/'DeskKeys-1.0.apk'
bt=Path(os.environ['BUILD_TOOLS']) if 'BUILD_TOOLS' in os.environ else Path(os.environ['ANDROID_HOME'])/'build-tools'/'35.0.0'
tree=subprocess.check_output([bt/'aapt','dump','xmltree',apk,'AndroidManifest.xml'],text=True)
assert tree.count('E: uses-permission ')==2
assert all(('android.permission.'+x+'"') in tree for x in ('INTERNET','CAPTURE_KEYBOARD'))
assert tree.count('E: activity ')==1
assert not any(('E: '+x+' ') in tree for x in ('service','provider','receiver','activity-alias'))
with zipfile.ZipFile(apk) as z:
    assert z.read('assets/keys.js')==(root/'assets'/'keys.js').read_bytes()
    assert not any(s.endswith('.so') for s in z.namelist())
print('APK manifest and adapter verified')
