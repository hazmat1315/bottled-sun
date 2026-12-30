import sys, nbtlib
for f in sys.argv[1:]:
    d=nbtlib.load(f); print('==',f.split('ponder/')[-1],[int(x) for x in d['size']], d.get('DataVersion'), len(d['entities']))
    pal=d['palette']
    for b in d['blocks']:
        p=pal[int(b['state'])]
        n=str(p['Name'])
        if 'concrete' in n or 'snow' in n: continue
        print([int(x) for x in b['pos']], n, dict((k,str(v)) for k,v in p.get('Properties',{}).items()), str(b.get('nbt',''))[:420])
