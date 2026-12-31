"""Sceptic for server_scripts/31_long_lines.js. No server needed: runs our recipe scripts in node for all four difficulties and lays them over the last recipe dump.
python3 lines_check.py shapes|loops|gates|all     Reads the pack, writes only to /tmp/lines_check"""
import sys,json,re,os,subprocess
sys.dont_write_bytecode=True; os.chdir('.'); sys.path.insert(0,'.'); W='/tmp/lines_check/'; os.makedirs(W,exist_ok=True)
import solver as S
B='bottledsun:'; L=B+'long/'
MOCK=r"""
const fs=require('fs'),vm=require('vm'),D='overrides/kubejs/server_scripts/',out={}
const FILES=fs.readdirSync(D).filter(f=>f.endsWith('.js')&&(f[0]=='0'||/ServerEvents\.recipes/.test(fs.readFileSync(D+f,'utf8')))&&!/^(5|61)/.test(f)).sort()
;['easy','medium','hard','impossible'].forEach((lv,n)=>{
  const R={},removed=[],tags=[],src={}; let auto=0,file=''
  const chain=o=>{let cur='auto:'+(auto++);R[cur]=o;src[cur]=file;const c={id:x=>{if(R[x])console.error('DUPLICATE ID',lv,x);delete R[cur];R[x]=o;src[x]=file;cur=x;return c},keepIngredient:i=>{o.__keep=(o.__keep||[]).concat(i);return c}};return c}
  const st=s=>{if(typeof s!=='string')return s;const m=s.match(/^(\d+)x (.+)$/);return m?{id:m[2],count:+m[1]}:{id:s,count:1}}
  const ing=x=>Array.isArray(x)?x.map(ing):typeof x==='object'?x:x[0]==='#'?{tag:x.slice(1)}:{item:x}
  const ev={custom:j=>chain(JSON.parse(JSON.stringify(j))),remove:f=>removed.push(f.id),forEachRecipe(){},
    shaped:(o,p,k)=>{const key={};for(const a in k)key[a]=ing(k[a]);return chain({type:'minecraft:crafting_shaped',pattern:p,key,result:st(o)})},
    shapeless:(o,l)=>chain({type:'minecraft:crafting_shapeless',ingredients:l.map(ing),result:st(o)}),stonecutting:(o,i)=>chain({type:'minecraft:stonecutting',ingredient:ing(i),result:st(o)}),
    smelting:(o,i)=>chain({type:'minecraft:smelting',ingredient:ing(i),result:st(o)}),blasting:(o,i)=>chain({type:'minecraft:blasting',ingredient:ing(i),result:st(o)})}
  const nop=new Proxy(function(){},{get:(t,k)=>k===Symbol.toPrimitive?()=>'':nop,apply:()=>nop})
  const ctx={console:{info(){},warn(){},error(){},log(){}},JsonIO:{read:()=>({difficulty:lv})},Item:{exists:()=>true},Java:{loadClass:()=>nop},Text:nop,Platform:nop,Fluid:nop,Ingredient:nop}
  ;['BlockEvents','PlayerEvents','EntityEvents','LevelEvents','ItemEvents','CommonEvents','NativeEvents','LootJS','MoreJS'].forEach(k=>ctx[k]=nop)
  ctx.ServerEvents=new Proxy({},{get:(t,k)=>k==='recipes'?f=>f(ev):k==='tags'?(t,f)=>f({add:(a,b)=>[].concat(b).forEach(x=>tags.push([t,a,x])),remove(){},removeAll(){}}):()=>{}})
  vm.createContext(ctx)
  for(const f of FILES){file=f;try{vm.runInContext(fs.readFileSync(D+f,'utf8'),ctx,{filename:f})}catch(e){console.error('SKIPPED',lv,f,String(e).slice(0,120))}}
  out[n]={R,removed,tags,src}
})
fs.writeFileSync('/tmp/lines_check/r.json',JSON.stringify(out))
"""
open(W+'mock.js','w').write(MOCK); subprocess.run(['node',W+'mock.js'],check=True); O=json.load(open(W+'r.json'))
_p=open('overrides/kubejs/startup_scripts/items5.js').read().split("StartupEvents.registry('fluid'"); _f=set(re.findall(r"\bfl\('(\w+)'",_p[1]))
S.ITEMS|={B+x for x in re.findall(r"\b(?:it|bl)\('(\w+)'",'\n'.join(_p))}|{B+x+'_bucket' for x in _f}; S.FLUIDS|={B+x for x in _f}   # newer than the dump
BASE_TAG={k:set(v) for k,v in S.ITAG.items()}
def world(n):
    """the finished recipe list on one difficulty, and the ids that come from file 31"""
    D=O[n]; S.ITAG.clear(); S.ITAG.update({k:set(v) for k,v in BASE_TAG.items()})
    for t,a,b in D['tags']:
        if t=='item': S.ITAG.setdefault(a,set()).add(b) if b[0]!='#' else S.ITAG.setdefault(a,set()).update(S.ITAG.get(b[1:],()))
    R={k:v for k,v in S.R.items() if k not in D['removed'] and not k.startswith(L) and not (k.startswith(B) and v['type'].startswith('createoreexcavation'))}
    R.update(D['R']); mine={k for k in D['R'] if D['src'][k]=='31_long_lines.js'}
    return R,mine
# ------------------------------------------------------------------ 1. shapes: ids, slot limits, tank sizes, and the same fields as the mods' own recipes
LIM={'create:mixing':(64,4,2,2),'create:compacting':(64,4,2,2),'create:crushing':(1,7,0,0),'create:milling':(1,4,0,0),'create:splashing':(1,12,0,0),'create:cutting':(1,4,0,0),'create:filling':(1,1,1,0),'create:deploying':(2,4,0,0),'tfmg:vat_machine_recipe':(4,4,4,4),'tfmg:casting':(0,1,1,0)}
def shapes():
    sample={}
    for k,j in S.R.items():
        if not k.startswith(B): sample.setdefault(j['type'],set()).update(j)
    for n in '0123':
        R,mine=world(n); bad=[]
        for k in sorted(mine):
            j=R[k]; t=j['type']
            if t in sample and set(j)-sample[t]-{'heat_requirement','processing_time','heat_level','__keep','accept_mirrored'}: bad.append((k,'odd field',sorted(set(j)-sample[t])))
            def ids(x):
                if isinstance(x,dict):
                    for a,b in x.items():
                        if a in('item','id') and isinstance(b,str) and b not in S.ITEMS and b not in S.FLUIDS and '/' not in b and b!='mekanism:antimatter': bad.append((k,'no such item',b))
                        elif a=='fluid' and isinstance(b,str) and b not in S.FLUIDS: bad.append((k,'no such fluid',b))
                        elif a=='tag' and not S.ITAG.get(b): bad.append((k,'empty tag',b))
                        elif isinstance(b,(dict,list)): ids(b)
                elif isinstance(x,list): [ids(y) for y in x]
            ids(j); l=LIM.get(t)
            if l:
                fi=[x for x in j['ingredients'] if 'fluid' in x]; ii=[x for x in j['ingredients'] if 'fluid' not in x]; fo=[x for x in j['results'] if 'amount' in x]; io=[x for x in j['results'] if 'amount' not in x]
                if len(ii)>l[0] or len(io)>l[1] or len(fi)>l[2] or len(fo)>l[3]: bad.append((k,'too many slots',len(ii),len(io),len(fi),len(fo)))
                if any(x['amount']>1000 or x['amount']<1 or x['amount']%1 for x in fi+fo): bad.append((k,'tank'))
                if any(x.get('count',1)<1 or x.get('count',1)%1 or not 0<x.get('chance',1)<=1 for x in io): bad.append((k,'odd result'))
                c={}
                for x in ii: q=json.dumps(x); c[q]=c.get(q,0)+1
                if t in('create:mixing','create:compacting') and (max(c.values(),default=0)>16 or len(c)>9): bad.append((k,'a basin slot holds 16'))
                # the casting basin has a 144 mB tank, starts only when it is full and empties all of it (CastingBasinBlockEntity)
                if t=='tfmg:casting' and fi[0]['amount']!=144: bad.append((k,'casting basin holds exactly 144'))
        print('shapes',n,len(mine),'recipes:',bad or 'fine')
# ------------------------------------------------------------------ 2. loops: is there any mix of recipes, using at least one of ours, that makes something from nothing?
FREE={'fluid:minecraft:water','fluid:minecraft:lava','fluid:tfmg:air','fluid:northstar:oxygen','chem:mekanism:oxygen','chem:mekanism:hydrogen'}
def amt(x):
    if isinstance(x,list): return [q for y in x for q in amt(y)]
    a=x.get('count',x.get('amount',1)) if isinstance(x,dict) else 1; a=a if isinstance(a,(int,float)) else 1
    return [(o,a) for o in S.opts(x)]
WOOD=re.compile('wood|plank|slab|stairs|door|fence|sign|_button|boat|pressure_plate|bamboo|ladder|torch|candle|_carpet|_wool|_bed|banner|chest|barrel|casing|wall|bookshelf|_dye|glass|brick')
DECOR={'createdeco','connectedglass','chisel','rechiseled','rechiseledcreate','factory_blocks','industrialdeco','interiors','mcwbridges','mcwdoors','mcwwindows','mcwroofs','mcwpaths','mcwstairs','moreconcrete','urban_decor','bellsandwhistles','copycats','dndecor','supplementaries','biomesoplenty','pretty_in_pink'}
def rows(R):
    out=[]; missed={}
    for k,j in R.items():
        t=j['type']
        if k.split(':')[0] in DECOR or t.startswith(('minecraft:stonecutting','create:item_application','create:sandpaper','create:toolbox','createoreexcavation','farmersdelight','ae2:entropy','ae2:transform')): continue
        need=[];o={}
        try:
            if 'pattern' in j and 'key' in j:
                c={}
                for q in ''.join(j['pattern']): c[q]=c.get(q,0)+1
                need=[[(a,m*c[q]) for a,m in amt(v)] for q,v in j['key'].items() if q in c]
            elif t=='create:sequenced_assembly':
                g=[j['ingredient']]; tr=S.opts(j['transitional_item'])
                for s in j['sequence']:
                    for x in s.get('ingredients',[]):
                        if S.opts(x)&tr or s.get('keep_held_item'): continue
                        g+=[x]*j.get('loops',1)
                need=[amt(x) for x in g]
            else:
                g=[]
                for f in S.INK:
                    if f in j: g.append(j[f])
                h=j.get('ingredients')
                if isinstance(h,dict): h=list(h.values()) if set(h)&{'top','middle','bottom'} else [h]
                g+=h or []
                if j.get('keep_held_item'): g=g[:1]
                need=[amt(x) for x in g]
                if j.get('per_tick_usage'): need=[[(a,m*(200 if a.startswith('chem:') else 1)) for a,m in q] for q in need]
            rs=[]
            for f in S.OUTK:
                if f in j: rs+=j[f] if isinstance(j[f],list) else [j[f]]
            tot=sum(r.get('chance',1) for r in rs) if t=='create:sequenced_assembly' else 1
            for r in rs:
                if isinstance(r,dict) and isinstance(r.get('item'),dict): r={**r,**r['item']}
                q=S.opts({'id':r.get('id') or r.get('item'),**({'amount':r['amount']} if 'amount' in r else {})}) if isinstance(r,dict) else S.opts(r)
                i=next(iter(q)); a=(r.get('count',r.get('amount',1)) if isinstance(r,dict) else 1)*(r.get('chance',1) if isinstance(r,dict) else 1)/tot; o[i]=o.get(i,0)+a
            keep=set(j.get('__keep') or [])
            need=[q for q in need if not any(a in keep for a,_ in q)]
        except Exception as ex: missed[t]=missed.get(t,0)+1; continue
        if not need or any(not q for q in need) or not o: continue
        d=dict(o); v=[]
        for q in need:
            c={}
            for a,m in q: c[a]=max(c.get(a,0),m)
            if len(c)==1: a,m=next(iter(c.items())); d[a]=d.get(a,0)-m
            else: p='any:'+'|'.join(sorted(c)); d[p]=d.get(p,0)-max(c.values()); v.append((p,list(c)))
        out.append((k,d,v))
    return out,missed
def bench(n):
    """the Clean Bench at its very best, as a recipe"""
    a,c=min(90,70+[15,0,-5,-10][n]),max(2,6-[15,0,-5,-10][n]); return (L+'bench',{B+'doped_wafer':-1,B+'chip_a':a/25,B+'chip_b':(100-a-c)/25,B+'chip_c':c/25},[])
def lp(rs,mine):
    import numpy as np
    from scipy.optimize import linprog
    from scipy.sparse import coo_matrix
    V=[];seen=set()
    for k,d,v in rs:
        V.append((k,d))
        for p,c in v:
            if p not in seen: seen.add(p); V+=[('pick',{a:-1,p:1}) for a in c]
    care={i for k,d,_ in rs if k in mine for i in d if not i.startswith('any:')}-FREE
    for k,d,v in rs:
        if k in mine:
            for _,c in v: care|=set(c)-FREE
    it=sorted({i for _,d in V for i in d}-FREE); ix={x:i for i,x in enumerate(it)}; r=[];c=[];q=[]
    for j,(k,d) in enumerate(V):
        for i,a in d.items():
            if i in ix: r.append(ix[i]);c.append(j);q.append(-a)
    A=coo_matrix((q,(r,c)),shape=(len(it),len(V))).tocsr(); w=np.array([(0.001 if x[:5] in('fluid','chem:') else 1.0) if x in care else 0 for x in it])
    res=linprog(A.T@w+1e-6,A_ub=A,b_ub=np.zeros(len(it)),bounds=[(0,1 if k in mine else 2000) for k,_ in V],method='highs')
    assert res.status==0,res.message
    x=res.x; surplus=-(A@x); got=[(it[i],round(float(surplus[i]),4)) for i in np.argsort(-surplus*w) if surplus[i]*w[i]>1e-6]
    return float(surplus@w),[(V[i][0],round(float(x[i]),4)) for i in np.argsort(-x) if x[i]>1e-6 and V[i][0]!='pick'],got
FARM=re.compile(r"wood_chip|chip_wood|compression_molding/stick|soul_|terracotta|bio_fuel|concrete|dye|pigment|painting|sawing/|_slab|_stairs|pressure_plate|trapdoor|torch|magma|sticks|mekanism:paper|gunpowder_pinch")   # wood, dyes and slime: old, harmless and noisy
def loops():
    """Closed test. Nothing but water, lava, air, hydrogen and oxygen is free. Loops that never needed us are broken one recipe at a time, then ours go in and must add nothing"""
    for n in '0123':
        R,mine=world(n); rs,missed=rows(R); rs.append(bench(int(n))); mine=mine|{L+'bench'}; own=[r for r in rs if r[0] in mine]
        theirs=[r for r in rs if r[0] not in mine and not FARM.search(r[0])]; probe={k for k,_,_ in theirs}; old=[]
        for _ in range(60):
            f,x,g=lp(theirs,probe)
            if not g: break
            # break the loop at the recipe that gains most in number of things
            size={k:sum(v for i,v in d.items() if v>0 and i[:5]!='fluid')+sum(v for i,v in d.items() if v<0 and i[:5]!='fluid') for k,d,_ in theirs}
            act=[(k,q) for k,q in x]; worst=max(act,key=lambda q:q[1]*size.get(q[0],0))[0]; old.append((worst,g[0])); theirs=[r for r in theirs if r[0]!=worst]
        f,x,g=lp(theirs+own,mine)
        print('loops',n,'recipes',len(rs),'| not read:',missed or 'none','| loops that never needed us, broken at:',old)
        print('   with ours:','no free output' if not g else ('FREE OUTPUT',g[:6],'| our recipes in it:',[q for q in x if q[0] in mine] or 'none, so it is not our loop'))
        c,_,cg=lp(theirs+own+[(L+'planted',{'tfmg:slag':-3,'fluid:tfmg:molten_slag':500},[])],mine|{L+'planted'}); print('   control, a planted loop (3 slag = 500 mB molten) is caught:',bool(cg),cg[:2],flush=True)
# ------------------------------------------------------------------ 3. gates: what can be reached earlier because of file 31?
def places():
    E=[]; e=lambda n,o,*need:E.append(('world:'+n,[frozenset(x) if isinstance(x,tuple) else frozenset([x]) for x in need],set(o))); P=lambda *a:[B+x for x in a]
    e('deep2',P('manganese_crust','ooze_bed','spore_lamp','abyssal_nodule','vent_crystal'),B+'dive_bell'); e('under2',P('scrap_heap','slag_crust','fulgurite','cinder','lost_machine'),B+'pit_cage'); e('crater2',P('fallout_ash','bloom_bed','glass_bloom','crater_glass','crater_rock'),B+'crater_gate')
    e('bench',P('chip_a','chip_b','chip_c'),B+'clean_bench',B+'doped_wafer'); return E
def gates():
    src=open('gates.py').read(); g={'S':S,'__name__':'x'}; exec(src[src.index('CORES='):src.index('RC=S.build')],g); base,neth,end=S.sources()
    for n in '0123':
        R,mine=world(n)
        for k,p in(('smoker_field','deep'),('bad_air','under'),('buried_works','under')): R.pop(B+'drilling/'+k,None)
        X=[('world:v1',[frozenset(['special:deep']),frozenset(['createoreexcavation:extractor'])],{'fluid:'+B+'smoker_brine'}),('world:v2',[frozenset(['special:under']),frozenset(['createoreexcavation:extractor'])],{'fluid:'+B+'foul_condensate'}),('world:v3',[frozenset(['special:under']),frozenset(['createoreexcavation:drilling_machine'])],{B+'machine_scrap'})]
        ex=S.extra(); A=S.build({k:v for k,v in R.items() if k not in mine})+ex; Z=S.build(R)+ex+places()+X; Aset=A+places()+X
        for h,block in [(c-1,[g['C'](c-1)]) for c in range(2,10)]+[(c-1,[v]) for c,v in g['HOLD'].items()]:
            a=S.solve(Aset,base,neth,end,block=block)[0]; b,why,_=S.solve(Z,base,neth,end,block=block)
            leak=[x for c in range(h+1,14) for x in g['SIG'][c] if x in b and x not in a]
            new=sorted(x for x in b-a if not x.startswith((B,'fluid:'+B,'special','world')))
            if leak or new: print('gates',n,'during chapter',h,'LEAKS' if leak else 'earlier than before:',leak or '',len(new),new[:40])
        full=S.solve(Z,base,neth,end)[0]; print('gates',n,'done. Never reachable from our file:',sorted({x for r in Z if r[0].startswith(L) for x in r[2]}-full))
if __name__=='__main__':
    m=sys.argv[1] if len(sys.argv)>1 else 'all'
    for f in(shapes,loops,gates):
        if m in('all',f.__name__): f()
