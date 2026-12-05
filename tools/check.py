"""SDK-free bridge checks, also run by GitHub Actions before Android builds."""
from pathlib import Path
import subprocess,sys

root=Path(__file__).resolve().parents[1]
build=root/'build'/'checks';build.mkdir(parents=True,exist_ok=True)
sources=[]
for path in ['runtime/src/main/java','desktop/src/main/java','desktop/src/test/java']:
    sources.extend(sorted((root/path).rglob('*.java')))
argfile=build/'javac.args';argfile.write_text('\n'.join('"'+str(p).replace('\\','/')+'"' for p in sources),encoding='utf8')
subprocess.run(['javac','-encoding','UTF-8','--release','8','-d',str(build),'@'+str(argfile)],cwd=root,check=True)
subprocess.run(['java','-Djava.awt.headless=true','-cp',str(build),'dev.honor.roller.desktop.BridgeChecks'],cwd=root,check=True)
subprocess.run([sys.executable,'-m','unittest','discover','-s','tools/tests','-v'],cwd=root,check=True)
