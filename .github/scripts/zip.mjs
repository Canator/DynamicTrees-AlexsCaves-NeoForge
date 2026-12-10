import fs from 'node:fs';
import zlib from 'node:zlib';
export function readZip(file){
  const b=fs.readFileSync(file);let e=b.length-22;
  while(e>=Math.max(0,b.length-65558)&&b.readUInt32LE(e)!==0x06054b50)e--;
  if(e<0)throw Error('Missing zip directory '+file);
  let c=b.readUInt32LE(e+16);const count=b.readUInt16LE(e+10),out=new Map();
  for(let i=0;i<count;i++){
    if(b.readUInt32LE(c)!==0x02014b50)throw Error('Invalid zip directory');
    const method=b.readUInt16LE(c+10),size=b.readUInt32LE(c+20),nl=b.readUInt16LE(c+28),xl=b.readUInt16LE(c+30),cl=b.readUInt16LE(c+32),off=b.readUInt32LE(c+42),name=b.subarray(c+46,c+46+nl).toString();
    out.set(name,()=>{const start=off+30+b.readUInt16LE(off+26)+b.readUInt16LE(off+28);const raw=b.subarray(start,start+size);if(method===0)return raw;if(method===8)return zlib.inflateRawSync(raw);throw Error('Unsupported zip method '+method);});c+=46+nl+xl+cl;
  }return out;
}
