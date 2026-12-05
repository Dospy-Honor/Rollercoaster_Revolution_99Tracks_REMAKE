"""Read the original resource container and export track control points.

Coordinates are six original logical pixels per stored signed-byte delta.
The original runtime subsequently tessellates/interpolates these control points.
Unknown per-segment flags and remaining bytes are retained rather than guessed.
"""
from pathlib import Path
import argparse,base64,json,struct,zipfile

def unpack_resource(data):
    if len(data)<8:raise ValueError('Truncated resource header')
    size,count=struct.unpack_from('>II',data)
    if size!=len(data) or count>(len(data)-8)//4:raise ValueError('Invalid resource size/count')
    offsets=list(struct.unpack_from('>'+str(count)+'I',data,8))
    if offsets and (offsets[0]!=8+4*count or any(a>=b for a,b in zip(offsets,offsets[1:])) or offsets[-1]>len(data)):raise ValueError('Invalid resource offsets')
    return [data[a:b] for a,b in zip(offsets,offsets[1:]+[len(data)])]

def unpack_track_group(data):
    if not data:raise ValueError('Empty track group')
    count=data[0]
    if len(data)<1+4*count:raise ValueError('Truncated track index')
    offsets=struct.unpack_from('>'+str(count)+'I',data,1)
    starts=[1+4*(i+1)+offset for i,offset in enumerate(offsets)]
    if starts and (starts[0]!=1+4*count or any(a>=b for a,b in zip(starts,starts[1:])) or starts[-1]>=len(data)):raise ValueError('Invalid relative track offsets')
    tracks=[]
    for start,end in zip(starts,starts[1:]+[len(data)]):
        track=data[start:end]
        if len(track)<2:raise ValueError('Truncated track')
        segments=struct.unpack_from('>H',track)[0]
        if len(track)<2+segments*3:raise ValueError('Truncated control points')
        points=[[0,0]];flags=[]
        for i in range(segments):
            flag,dx,dy=struct.unpack_from('>Bbb',track,2+i*3)
            flags.append(flag);points.append([points[-1][0]+dx*6,points[-1][1]+dy*6])
        tracks.append({'points':points,'flags':flags,'tail_base64':base64.b64encode(track[2+segments*3:]).decode('ascii')})
    return tracks

def export(jar_path):
    with zipfile.ZipFile(jar_path) as jar:blocks=unpack_resource(jar.read('r1'))
    tracks=[]
    for group in range(3):
        items=unpack_track_group(blocks[group+1])
        if len(items)!=33:raise ValueError('Expected 33 tracks per theme group')
        for item in items:
            index=len(tracks);tracks.append({'index':index,'area':index//11,'level':index%11,'storage_group':group,**item})
    return {'format':'rollercoaster-control-points-v1','tracks':tracks}

if __name__=='__main__':
    parser=argparse.ArgumentParser();parser.add_argument('jar',type=Path);parser.add_argument('--output',type=Path,default=Path('build/tracks.json'));args=parser.parse_args()
    data=export(args.jar);args.output.parent.mkdir(parents=True,exist_ok=True);args.output.write_text(json.dumps(data,ensure_ascii=False,indent=2),encoding='utf8');print('Exported',len(data['tracks']),'tracks to',args.output)
