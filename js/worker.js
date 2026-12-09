import {sort} from './algorithms.js';
// Medición sin trazas ni dibujo, con copias equivalentes y validación.
self.onmessage=({data:{input,repeats,kinds}})=>{const expected=input.slice().sort((a,b)=>a-b);const results=kinds.map(kind=>{let time=0,comparisons=0,moves=0,valid=true;sort(input.slice(0,100),kind);for(let i=0;i<repeats;i++){const r=sort(input,kind);time+=r.time;comparisons+=r.comparisons;moves+=r.moves;valid&&=r.a.every((v,j)=>v===expected[j])}return {kind,time:time/repeats,comparisons:comparisons/repeats,moves:moves/repeats,valid}});self.postMessage(results)};
