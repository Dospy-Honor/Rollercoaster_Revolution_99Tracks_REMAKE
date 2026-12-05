"""Compile/run the desktop verifier using only an existing JDK and Python."""
from pathlib import Path
import os, subprocess, sys, zipfile

root=Path(__file__).resolve().parents[1]
jar=root/'vendor'/'original.jar'
if not jar.is_file():
    raise SystemExit('Import the original game first: python tools/import_game.py PATH_TO_JAR')
build=root/'build'/'desktop'/'classes'
build.mkdir(parents=True,exist_ok=True)
sources=sorted((root/'runtime'/'src'/'main'/'java').rglob('*.java'))+sorted((root/'desktop'/'src'/'main'/'java').rglob('*.java'))
args=root/'build'/'desktop'/'javac.args'
args.write_text('\n'.join('"'+str(p).replace('\\','/')+'"' for p in sources),encoding='utf8')
subprocess.run(['javac','-encoding','UTF-8','--release','8','-d',str(build),'@'+str(args)],cwd=root,check=True)
classpath=os.pathsep.join([str(build),str(jar),str(root/'vendor'/'generated')])
subprocess.run(['java','-cp',classpath,'dev.honor.roller.desktop.DesktopMain',*sys.argv[1:]],cwd=root,check=True)
