function artIlin(){
  let s=`<defs>${grain(50)}<linearGradient id="il1" x2="0" y2="1"><stop offset="0" stop-color="#1b2a38"/><stop offset=".28" stop-color="#3c5666"/><stop offset=".42" stop-color="#c9924e"/><stop offset=".48" stop-color="#f1bf62"/><stop offset=".56" stop-color="#2a3440"/><stop offset="1" stop-color="#131c26"/></linearGradient>
  <radialGradient id="il2"><stop offset="0" stop-color="#ffdf8a" stop-opacity=".9"/><stop offset=".45" stop-color="#ff9a3a" stop-opacity=".4"/><stop offset="1" stop-color="#ff7a2a" stop-opacity="0"/></radialGradient>
  <linearGradient id="il3" x2="0" y2="1"><stop offset="0" stop-color="#8fa9b7"/><stop offset=".5" stop-color="#5a7484"/><stop offset="1" stop-color="#2c4150"/></linearGradient>
  <linearGradient id="il4" x2="0" y2="1"><stop offset="0" stop-color="#5f7888"/><stop offset=".6" stop-color="#34495a"/><stop offset="1" stop-color="#1e2f3d"/></linearGradient>
  <linearGradient id="il5" x2="0" y2="1"><stop offset="0" stop-color="#fff3bd"/><stop offset=".5" stop-color="#f3bd4b"/><stop offset="1" stop-color="#b9731c"/></linearGradient>
  <linearGradient id="il6" x2="1"><stop offset="0" stop-color="#ff6a1f" stop-opacity="0"/><stop offset=".45" stop-color="#ff6a24" stop-opacity=".85"/><stop offset="1" stop-color="#ffb23c"/></linearGradient>
  <linearGradient id="il7" x2="1"><stop offset="0" stop-color="#ffd45e" stop-opacity="0"/><stop offset=".6" stop-color="#ffd45e"/><stop offset="1" stop-color="#fff6cc"/></linearGradient>
  <linearGradient id="il8" x2="0" y2="1"><stop offset="0" stop-color="#ffe08a"/><stop offset=".6" stop-color="#d9942f"/><stop offset="1" stop-color="#7c4a18"/></linearGradient>
  <linearGradient id="il9" x2="0" y2="1"><stop offset="0" stop-color="#1c2630" stop-opacity="0"/><stop offset="1" stop-color="#1c2630"/></linearGradient>
  <linearGradient id="il10" x2="0" y2="1"><stop offset="0" stop-color="#c8402a"/><stop offset="1" stop-color="#7a1d1a"/></linearGradient></defs>
  <rect width="540" height="960" fill="url(#il1)"/>`;
  const r=rnd(33);
  // облак от кълба
  const cloud=(x,y,k,f,hl,o=1)=>`<g transform="translate(${x} ${y}) scale(${k} ${Math.abs(k)})" opacity="${o}"><path d="M-150 34C-186 32 -188 -6 -156 -12C-164 -48 -118 -64 -96 -42C-90 -84 -30 -96 -8 -58C10 -88 60 -84 70 -48C96 -70 136 -48 130 -16C164 -18 178 26 144 34Z" fill="url(#${f})"/><path d="M-152 -8C-150 -30 -124 -44 -104 -34M-92 -44C-82 -72 -40 -80 -18 -56M-4 -58C14 -76 48 -72 60 -48M74 -46C94 -58 120 -44 120 -20" stroke="${hl}" stroke-width="5" stroke-linecap="round" fill="none" opacity=".75"/><path d="M-120 10C-100 -4 -76 0 -64 12M-40 -4C-20 -20 10 -14 20 4M52 8C70 -6 96 -2 106 12" stroke="#14222e" stroke-width="5" stroke-linecap="round" fill="none" opacity=".28"/></g>`;
  s+=cloud(70,120,.72,'il4','#8fa9b7',.8)+cloud(480,112,-.7,'il4','#8fa9b7',.8);
  s+=`<circle cx="236" cy="206" r="220" fill="url(#il2)"/>`;
  // мълнии
  const bolt=(d,w)=>`<path d="${d}" fill="none" stroke="#ffe9a0" stroke-width="${w*3.4}" stroke-linejoin="round" stroke-linecap="round" opacity=".22"/><path d="${d}" fill="none" stroke="#ffe27a" stroke-width="${w*1.500}" stroke-linejoin="round" stroke-linecap="round"/><path d="${d}" fill="none" stroke="#fffdf0" stroke-width="${w*.7}" stroke-linejoin="round" stroke-linecap="round"/>`;
  s+=bolt('M486 246L452 304L478 308L440 366L464 370L428 428',5.5)+bolt('M478 308L506 336L498 352L522 382',2.6)+bolt('M464 370L486 392L480 408',2.2);
  s+=bolt('M58 330L36 366L56 370L38 412',3.4);
  // жътвата отдолу
  s+=`<path d="M0 404C110 388 210 398 300 394C400 390 470 398 540 388V500H0Z" fill="#d59a3c"/><path d="M0 404C110 388 210 398 300 394C400 390 470 398 540 388" stroke="#ffe39a" stroke-width="3" fill="none"/>`;
  s+=`<g transform="translate(254 200) scale(1.2) translate(-250 -196)">`;
  // пламъците зад колесницата
  s+=`<path d="M320 160C250 128 200 132 158 104C168 128 184 140 200 148C150 146 96 132 44 146C84 154 116 164 146 176C104 182 62 188 28 214C76 208 112 210 150 214C122 226 96 238 80 262C116 250 160 246 196 250C260 262 330 250 340 214Z" fill="url(#il6)"/><path d="M326 170C270 150 226 152 188 138C200 154 214 160 228 166C182 166 140 164 104 172C140 180 166 188 190 196C160 202 134 210 116 224C154 218 186 220 214 224C270 236 320 230 330 204Z" fill="url(#il7)" opacity=".9"/>`;
  // колесницата
  s+=`<path d="M320 222C356 226 380 216 420 188" stroke="#5a2f10" stroke-width="11" fill="none" stroke-linecap="round"/><path d="M320 221C356 225 380 215 420 187" stroke="url(#il5)" stroke-width="7" fill="none" stroke-linecap="round"/>`;
  s+=`<path d="M172 172C204 178 232 172 256 156C284 138 312 128 340 122C352 119 360 128 354 138C346 148 340 168 338 190C336 212 330 228 318 232H186C174 218 168 194 172 172Z" fill="url(#il10)" stroke="#f3bd4b" stroke-width="6" stroke-linejoin="round"/><path d="M184 184C212 188 240 182 262 166C286 150 308 142 332 137C326 152 324 170 323 188C321 206 318 216 312 220H194C187 210 183 198 184 184Z" fill="none" stroke="#ffe08a" stroke-width="1.800" opacity=".8"/><path d="M340 122C356 112 372 122 368 136C364 146 352 144 354 136" fill="none" stroke="#f3bd4b" stroke-width="6" stroke-linecap="round"/>`;
  s+=`<g transform="translate(290 184)">${[0,1,2,3,4,5,6,7].map(i=>`<path d="M0 -10L3.500 -21L-3.500 -21Z" fill="#ffe08a" transform="rotate(${i*45})"/>`).join('')}<circle r="9" fill="#ffe08a"/><circle r="4" fill="#c8402a"/></g><rect x="176" y="226" width="150" height="10" rx="4" fill="url(#il5)" stroke="#7a4210" stroke-width="1.400"/>`;
  const wheel=(x,y,R)=>{let o=`<g transform="translate(${x} ${y})"><circle r="${R+11}" fill="#ff9a35" opacity=".28"/>`;for(let i=0;i<18;i++)o+=`<path d="M-7 ${-R-2}C-9 ${-R-12} -20 ${-R-13} -25 ${-R-9}C-18 ${-R-20} 0 ${-R-20} 8 ${-R-2}Z" fill="${i%2?'#ff7a24':'#ffc24a'}" transform="rotate(${i*20})"/>`;
    o+=`<circle r="${R}" fill="#4a1d14" opacity=".35"/>`;for(let i=0;i<8;i++)o+=`<path d="M-4 -10L-5.500 ${-R*.5}L-3 ${-R+6}H3L5.500 ${-R*.5}L4 -10Z" fill="url(#il5)" stroke="#7a4210" stroke-width="1.400" transform="rotate(${i*45+12})"/>`;
    return o+`<circle r="${R-5}" fill="none" stroke="#7a4210" stroke-width="15"/><circle r="${R-5}" fill="none" stroke="#f3bd4b" stroke-width="11.500"/><circle r="${R-2}" fill="none" stroke="#fff3bd" stroke-width="2.400"/><circle r="${R-5}" fill="none" stroke="#7a4210" stroke-width="4" stroke-dasharray=".1 ${P((R-5)*2*Math.PI/24-.1)}" stroke-linecap="round"/><circle r="14" fill="url(#il5)" stroke="#7a4210" stroke-width="2"/><circle r="5.500" fill="#c8402a"/></g>`;};
  s+=wheel(248,242,60);
  s+='</g>';
  // облаците, по които се носи
  s+=cloud(500,226,-.74,'il3','#ffdf9a')+cloud(40,306,.62,'il3','#ffdf9a')+cloud(352,346,-.5,'il3','#ffe7b4')+cloud(212,354,.7,'il3','#ffe7b4');
  for(let i=0;i<26;i++){const x=30+r()*250,y=112+r()*150;s+=`<circle cx="${P(x)}" cy="${P(y)}" r="${P(1+r()*2)}" fill="${i%2?'#ffd45e':'#ff9a3a'}" opacity="${P(.5+r()*.5)}"/>`;}
  // дъждовни нишки
  for(let i=0;i<34;i++){const x=r()*540,y=322+r()*56;s+=`<path d="M${P(x)} ${P(y)}l-5 ${P(12+r()*10)}" stroke="#e9f3f6" stroke-width="1.400" stroke-linecap="round" opacity="${P(.2+r()*.35)}"/>`;}
  // класовете
  const gr=(n,aw)=>{let g='',w='';for(let k=0;k<n;k++){const v=-k*9;[-1,1].forEach(d=>{g+=`M0 ${v}C${d*9} ${v-1} ${d*11} ${v-10} ${d*5} ${v-17}C${-d} ${v-12} 0 ${v-5} 0 ${v}Z`;w+=`M${d*5} ${v-16}l${d*9} -25`;});}const e=-n*9+5;return aw?w+`M0 ${e-14}v-26`:g+`M0 ${e}C-6 ${e-6} -4 ${e-15} 0 ${e-19}C4 ${e-15} 6 ${e-6} 0 ${e}Z`;};
  const G6=gr(6),A6=gr(6,1),G4=gr(4),A4=gr(4,1);
  const ear=(x,y,h,lean,q)=>`<path d="M${x} ${y}Q${P(x+lean*.2)} ${P(y-h*.6)} ${P(x+lean)} ${P(y-h)}" stroke="#a8691f" stroke-width="${P(3.2*q)}" fill="none"/><g transform="translate(${P(x+lean)} ${P(y-h)}) rotate(${P(Math.atan2(lean*1.5,h)/D)}) scale(${q})"><path d="${q<.7?A4:A6}" stroke="#ffe9ae" stroke-width="1.4" stroke-linecap="round" opacity=".85"/><path d="${q<.7?G4:G6}" fill="url(#il8)" stroke="#8a5218" stroke-width="1.1" stroke-linejoin="round"/></g>`;
  for(let i=0;i<19;i++)s+=ear(P(8+i*29.5+(r()-.5)*10),470,P(34+r()*16),P((r()-.5)*16+5),.62);
  s+=`<rect y="418" width="540" height="82" fill="url(#il9)" opacity=".55"/>`;
  for(let i=0;i<12;i++)s+=ear(P(14+i*46.500+(r()-.5)*14),512,P(58+r()*22),P((r()-.5)*20+6),.94);
  s+=`<rect y="430" width="540" height="74" fill="url(#il9)"/><rect y="503" width="540" height="457" fill="#1c2630"/>`;
  return s+grainRect(50)+bands(["....aaa.....","...aa.......","..aaaa...b..","....aa..bbb.","...aa....b..","..aa........","..a........."],{a:'#f3bd4b',b:'#8fb3c4'});
}
card({
  id: 'ilinden', art: artIlin, top: 508,
  colors: { ink: '#e9eef0', title: '#fff0cf', accent: '#f6c25a', muted: '#c3d0d7', line: 'rgba(246,194,90,.36)', head: '#ffe2a4', seal: '#f0b545', panel: 'rgba(255,255,255,.04)', leaf: '#1c2a36' },
  demo: { h: 'Честит Илинден!', to: 'За Илияна и Илия', w: 'Нека бурите отминават дома ви, а нивите и трапезата ви бъдат пълни!', l: 'Свети Илия е господар на гръмотевиците — щом препусне с колесницата си по небето, гърми. На този ден се колят курбани и не се работи на полето.' },
});
