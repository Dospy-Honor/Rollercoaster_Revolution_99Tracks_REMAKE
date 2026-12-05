"""Validate and stage the user's original JAR without changing its bytes."""
from pathlib import Path
import hashlib,json,shutil,sys,zipfile

EXPECTED='d48d69fbcfcce27be07e67ff830e8d51fe56470d3054a4d832d6baf349d8a7be'
root=Path(__file__).resolve().parents[1]
def main():
    if len(sys.argv)!=2:raise SystemExit('Usage: python tools/import_game.py PATH_TO_ORIGINAL_JAR')
    source=Path(sys.argv[1]).resolve()
    digest=hashlib.sha256(source.read_bytes()).hexdigest()
    if digest!=EXPECTED:raise SystemExit('This port currently targets v1.1.17 S60v5 with SHA-256 '+EXPECTED+'; supplied '+digest)
    with zipfile.ZipFile(source) as jar:
        if jar.testzip() is not None:raise SystemExit('JAR integrity check failed')
        if 'DCRoller.class' not in jar.namelist():raise SystemExit('Missing DCRoller entry point')
        manifest=jar.read('META-INF/MANIFEST.MF')
    destination=root/'vendor'/'original.jar';destination.parent.mkdir(parents=True,exist_ok=True)
    if source!=destination:shutil.copyfile(source,destination)
    generated=root/'vendor'/'generated';generated.mkdir(exist_ok=True)
    (generated/'roller-original.properties').write_bytes(manifest)
    print(json.dumps({'staged':str(destination),'sha256':digest}))
if __name__=='__main__':main()
