// Offline conversion of the tracked MineColonies Wiki snapshot. See README.md here.
const fs=require('fs'),path=require('path');
const dest=path.resolve(__dirname,'../../src/main/resources/assets/polishedminecolonies/wiki');
const src=path.join(dest,'source');
const check=process.argv.includes('--check');
if(process.argv.slice(2).some(arg=>arg!=='--check'))throw Error('Usage: node tools/wiki/build.cjs [--check]');
const {workers,translations:lang}=JSON.parse(fs.readFileSync(path.join(__dirname,'lookups.json'),'utf8'));
const val=(s,k)=>s.match(new RegExp('^'+k+': (.+)$','m'))?.[1]?.trim().replace(/^['"]|['"]$/g,'')||'';
const data={};for(const f of fs.readdirSync(src).filter(f=>f.endsWith('.mdoc')).sort()){
 const raw=fs.readFileSync(src+'/'+f,'utf8').replace(/\r\n/g,'\n');
 const id=val(raw,'id');if(!id||data[id])throw Error('Missing or duplicate building ID: '+f);
 data[id]={raw,name:val(raw,'name'),plural:val(raw,'plural'),worker:raw.match(/workers:\s*\n\s*- ([^\s]+)/)?.[1]||''};
}
const human=s=>s.split('/').pop().replaceAll('_',' ').replace(/\b\w/g,c=>c.toUpperCase());
const num=s=>s.split('.').map(Number).reduce((v,n,i)=>v+n*[10000,100,1][i],0);
const out={};for(const[id,e]of Object.entries(data)){
 let text=e.raw.replace(/^---[\s\S]*?---\s*/,'').split(/^## Interface\b/m)[0];
 text=text.replace(/{% version range="([^"]+)"[^%]*%}([\s\S]*?){% \/version %}/g,(_,range,body)=>{const[a,z]=range.split('--');return (range.includes('--')?(!a||num(a)<=12101)&&(!z||num(z)>=12101):num(a)===12101)?body:'';});
 text=text.replace(/{%\s*(\w+)\s*([^%]*?)\/%}/g,(_,type,args)=>{const name=args.match(/name="([^"]+)"/)?.[1],plural=args.includes('plural=true');
 if(type==='building'||type==='worker'){const key=name||(type==='building'?id:e.worker),x=(type==='building'?data:workers)[key];return x?(plural?x.plural:x.name):human(key||'worker');}
 if(type==='meta')return '7 blocks wide, 7 blocks long and 2 blocks deep';
 if(type==='research_link')return lang['com.minecolonies.research.'+(name||'').split('/').slice(1).join('.')+'.name']||human(name||'research');
 if(type==='item'){const[ns,key]=(name||'').split('/');return name==='structurize/sceptergold'?'Build Tool':lang['item.'+ns+'.'+key]||lang['block.'+ns+'.'+key]||human(name||'item');}
 return human(name||type);});
 text=text.replace(/!\[[^\]]*\]\([^)]*\)/g,'').replace(/\[([^\]]+)\]\([^)]*\)/g,'$1').replace(/<[^>]+>/g,'').replace(/\*\*([^*]+)\*\*/g,'$1').replace(/\*([^*]+)\*/g,'$1').replace(/`([^`]+)`/g,'$1').replace(/^>\s*/gm,'').replace(/^#+\s*/gm,'').replace(/^\|\s*[:\-\s|]+\|\s*$/gm,'').replace(/^\|(.+)\|\s*$/gm,(_,row)=>row.split('|').map(c=>c.trim()).join('    |    ')).replace(/[ \t]+\n/g,'\n').replace(/\n{3,}/g,'\n\n').trim();
 if(text.includes('{%'))throw Error('Unresolved macro '+id);out[id]=text;
}
const output=JSON.stringify(out,null,2)+'\n';
if(check){
 if(fs.readFileSync(dest+'/introductions.json','utf8')!==output)throw Error('Generated introductions differ from the tracked resource. Review before regeneration.');
}else fs.writeFileSync(dest+'/introductions.json',output);
console.log((check?'Verified ':'Generated ')+Object.keys(out).length+' introductions.');
