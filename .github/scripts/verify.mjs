import fs from 'node:fs';
import path from 'node:path';
import {fileURLToPath} from 'node:url';
import crypto from 'node:crypto';
import assert from 'node:assert/strict';
import {readZip} from './zip.mjs';
const root=fileURLToPath(new URL('../../', import.meta.url));
const props=Object.fromEntries(fs.readFileSync(path.join(root,'gradle.properties'),'utf8').split(/\r?\n/).filter(s=>s.includes('=')&&!s.startsWith('#')).map(s=>[s.slice(0,s.indexOf('=')),s.slice(s.indexOf('=')+1)]));
const jarPath=path.join(root,`build/libs/${props.mod_id}-${props.mod_version}.jar`);
const jar=readZip(jarPath);
const metadata=jar.get('META-INF/neoforge.mods.toml')().toString();
assert.ok(!metadata.includes('${'), 'Unexpanded mod metadata');
assert.ok(metadata.includes(`version="${props.mod_version}"`), 'Metadata version does not match Gradle');
assert.ok(metadata.includes(`displayName="${props.mod_name}"`), 'Metadata name does not match Gradle');
const json=p=>{assert.ok(jar.has(p),'Missing '+p);return JSON.parse(jar.get(p)().toString().replace(/^\uFEFF/,''));};
const names=json('dtalexscaves-legacy-names.json');
const seeds=JSON.parse(fs.readFileSync(path.join(root,'.github/scripts/expected-seeds.json')));
for(const name of ['pewen','thornwood','ancient','mega_ancient']){
 const image='assets/dtalexscaves/textures/item/'+name+'_seed.png';
 assert.equal(crypto.createHash('sha256').update(jar.get(image)()).digest('hex'),seeds[name]);
 assert.equal(json('assets/dtalexscaves/models/item/'+name+'_seed.json').textures.layer0,'dtalexscaves:item/'+name+'_seed');
}
for(const [p,get] of jar){
 assert.ok(!p.startsWith('kubejs/')&&!p.endsWith('.js')&&!p.includes('/validation/'),p);
 if(!p.endsWith('.json'))continue;
 const text=get().toString();const obj=json(p);
 if(p!=='dtalexscaves-legacy-names.json')assert.doesNotMatch(text,/dynamictrees:(?:[^"\s]*\/)?(?:stripped_)?ac_|(?:block|item|species)\.dynamictrees\.ac_/,p);
 assert.doesNotMatch(text,/(botania|forbidden_arcanus|nomansland|modernfoundry|architects_palette|dtaddon_lib|dynamictreesplus|kubejs):/,p);
 if(p.startsWith('trees/dtalexscaves/species/')){
  for(const key of ['family','leaves_properties','mega_species','seed']){
   const value=obj[key];if(typeof value!=='string'||!value.startsWith('dtalexscaves:'))continue;
   const id=value.split(':')[1];const category={family:'families',leaves_properties:'leaves_properties',mega_species:'species'}[key];
   if(category)json(`trees/dtalexscaves/${category}/${id}.json`);
   else json(`assets/dtalexscaves/models/item/${id}.json`);
  }
 }
 if(p.startsWith('assets/')){
  const model=id=>{if(typeof id==='string'&&id.startsWith('dtalexscaves:'))json('assets/dtalexscaves/models/'+id.split(':')[1]+'.json');};
  if(p.includes('/models/')){
   model(obj.parent);
   for(const id of Object.values(obj.textures??{}))if(id.startsWith('dtalexscaves:'))assert.ok(jar.has('assets/dtalexscaves/textures/'+id.split(':')[1]+'.png'),'Missing texture '+id);
  }
  const visit=o=>{if(!o||typeof o!=='object')return;if(o.model)model(o.model);Object.values(o).forEach(visit);};if(p.includes('/blockstates/'))visit(obj);
 }
}
for(const [from,to] of Object.entries(names.blocks))json('assets/dtalexscaves/blockstates/'+to.split(':')[1]+'.json');
for(const [from,to] of Object.entries(names.items))json('assets/dtalexscaves/models/item/'+to.split(':')[1]+'.json');
for(const [from,to] of Object.entries(names.species))json('trees/dtalexscaves/species/'+to.split(':')[1]+'.json');
for(const name of ['ancient','worldgen/ancient']){
 const s=json('trees/dtalexscaves/species/'+name+'.json');assert.equal(s.soil_longevity,5);assert.equal(s.signal_energy,18);assert.equal(s.lowest_branch_height,3);
}
assert.equal(json('trees/dtalexscaves/species/ancient.json').mega_species,'dtalexscaves:mega_ancient');
for(const name of ['mega_ancient','worldgen/mega_ancient']){
 const s=json('trees/dtalexscaves/species/'+name+'.json');assert.equal(s.soil_longevity,8);assert.equal(s.signal_energy,25);assert.equal(s.lowest_branch_height,6);
}
for(const name of ['pewen_tree','ancient_tree','giant_ancient_tree','thornwood_tree','thornwood_tree_with_branches','thornwood_roots'])assert.equal(json(`data/alexscaves/worldgen/configured_feature/${name}.json`).type,`dtalexscaves:${name}`);
assert.equal(json('trees/dtalexscaves/species/hanging_thornwood.json').type,'dtalexscaves:hanging_thornwood');
assert.equal(json('trees/dtalexscaves/soil_properties/hanging_thornwood.json').type,'dtalexscaves:hanging');
json('assets/dtalexscaves/blockstates/rooty_hanging_thornwood.json');
assert.ok(jar.has('trees/dtalexscaves/jo_codes/hanging_thornwood.txt'));
for(const name of ['pewen','ancient','mega_ancient'])assert.equal(json(`trees/dtalexscaves/leaves_properties/${name}.json`).light_requirement,0);
for(const cls of ['DynamicTreesAlexsCaves','init/DTAlexsCavesRegistries','init/DTAlexsCavesClient','init/DTAlexsCavesWorldGen','growthlogic/DTAlexsCavesGrowthLogicKits','genfeature/DTAlexsCavesGenFeatures','compat/LegacyNames']){
 const p='maxhyper/dtalexscaves/'+cls+'.class';assert.ok(jar.has(p));assert.equal(jar.get(p)().readUInt16BE(6),65);
}
assert.ok(![...jar.keys()].some(p=>/^trees\/dynamictrees\//.test(p)));
const report={passed:true,checked_at:new Date().toISOString(),jar_sha256:crypto.createHash('sha256').update(fs.readFileSync(jarPath)).digest('hex'),namespace:'dtalexscaves',seed_textures:4,legacy_block_aliases:Object.keys(names.blocks).length,legacy_item_aliases:Object.keys(names.items).length,legacy_species_mappings:Object.keys(names.species).length,worldgen_features:6,cave_leaf_light_requirement:0,resources:[...jar.keys()].filter(p=>p.endsWith('.json')).length};
fs.writeFileSync(path.join(root,'build/verification.json'),JSON.stringify(report,null,2));console.log(JSON.stringify(report));
