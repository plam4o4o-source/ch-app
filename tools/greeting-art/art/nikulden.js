function artNikul(){
  let s=`<defs>${grain(53)}<linearGradient id="nk1" x2="0" y2="1"><stop offset="0" stop-color="#0f3a48"/><stop offset=".12" stop-color="#4b8d8f"/><stop offset=".2" stop-color="#e8c690"/></linearGradient>
  <linearGradient id="nk2" x2="0" y2="1"><stop offset="0" stop-color="#2fa09c"/><stop offset=".14" stop-color="#157a80"/><stop offset=".4" stop-color="#0b4b5a"/><stop offset="1" stop-color="#05212e"/></linearGradient>
  <linearGradient id="nk3" x2="0" y2="1"><stop offset="0" stop-color="#8a5a1c"/><stop offset=".3" stop-color="#d99a35"/><stop offset=".62" stop-color="#f7cf6c"/><stop offset="1" stop-color="#fff0c0"/></linearGradient>
  <linearGradient id="nk4" x2="0" y2="1"><stop offset="0" stop-color="#c26a2c"/><stop offset="1" stop-color="#7a3418"/></linearGradient>
  <linearGradient id="nk5" x2="0" y2="1"><stop offset="0" stop-color="#b9703a"/><stop offset="1" stop-color="#5b2f1a"/></linearGradient>
  <linearGradient id="nk6" x2="0" y2="1"><stop offset="0" stop-color="#d9fff2" stop-opacity=".42"/><stop offset="1" stop-color="#d9fff2" stop-opacity="0"/></linearGradient>
  <radialGradient id="nk7"><stop offset="0" stop-color="#ffe9a8" stop-opacity=".95"/><stop offset=".4" stop-color="#ffd27a" stop-opacity=".4"/><stop offset="1" stop-color="#ffd27a" stop-opacity="0"/></radialGradient>
  <linearGradient id="nk8" x2="1"><stop offset="0" stop-color="#ffe39a"/><stop offset="1" stop-color="#c98a2e"/></linearGradient>
  <clipPath id="nkc"><path d="M-176 14C-160 -22 -118 -62 -52 -74C20 -86 92 -56 142 -14C152 -8 156 8 146 14C96 48 40 72 -28 74C-94 76 -150 50 -176 14Z"/></clipPath></defs>
  <rect width="540" height="960" fill="url(#nk1)"/>`;
  const r=rnd(19);
  s+=`<circle cx="392" cy="168" r="120" fill="url(#nk7)"/><circle cx="392" cy="172" r="22" fill="#fff1c4"/>`;
  s+=`<path d="M60 92C84 84 112 86 130 94M390 88C420 78 460 82 484 92M30 124C52 118 72 120 88 126M440 122C464 116 490 118 512 126" stroke="#f3dcae" stroke-width="5" stroke-linecap="round" fill="none" opacity=".4"/>`;
  s+=`<path d="M112 128q8 -8 14 0q6 -8 14 0M146 104q6 -6 11 0q5 -6 11 0" stroke="#0f3a48" stroke-width="2.600" fill="none" stroke-linecap="round" stroke-linejoin="round"/>`;
  // лодката
  s+=`<g transform="translate(214 176) rotate(-4)"><path d="M6 -4V-88" stroke="#4a2816" stroke-width="6" stroke-linecap="round"/><path d="M12 -84C44 -70 58 -44 60 -14H12Z" fill="#fff3d8"/><path d="M12 -84C28 -66 32 -40 30 -14H12Z" fill="#e6cfa0" opacity=".7"/><path d="M0 -80C-20 -62 -32 -40 -36 -14H0Z" fill="#c8402f"/><path d="M0 -80C-10 -60 -14 -36 -14 -14H0Z" fill="#8f2620" opacity=".55"/><path d="M6 -88L-14 -94L6 -101Z" fill="#e8b34a"/>
   <path d="M-96 -16C-84 14 -60 34 -24 36H42C76 34 98 10 108 -22C76 -8 -50 -4 -96 -16Z" fill="url(#nk5)"/><path d="M-96 -16C-50 -4 76 -8 108 -22" stroke="#f3cd90" stroke-width="5" fill="none" stroke-linecap="round"/><path d="M-86 2C-40 12 62 10 98 -4M-70 18C-30 26 50 24 80 14" stroke="#3a1c10" stroke-width="2" fill="none" opacity=".6"/><circle cx="84" cy="-4" r="4" fill="#f3cd90"/></g>`;
  // водата
  s+=`<path d="M0 204C30 192 56 192 86 204S146 216 176 204S236 192 266 204S326 216 356 204S416 192 446 204S506 216 540 202V960H0Z" fill="url(#nk2)"/><path d="M0 204C30 192 56 192 86 204S146 216 176 204S236 192 266 204S326 216 356 204S416 192 446 204S506 216 540 202" stroke="#e6fff6" stroke-width="4" fill="none" opacity=".9"/><path d="M0 218C30 206 56 206 86 218S146 230 176 218S236 206 266 218S326 230 356 218S416 206 446 218S506 230 540 216" stroke="#8fe0d3" stroke-width="2.400" fill="none" opacity=".5"/>`;
  [[340,46,-60],[392,54,10],[452,44,80],[300,30,-130]].forEach(([x,w,d])=>s+=`<path d="M${x} 214H${x+w}L${x+w+d+40} 500H${x+d-20}Z" fill="url(#nk6)" opacity=".5"/>`);
  s+=`<path d="M128 214C150 236 260 238 304 214" fill="#052a36" opacity=".35"/>`;
  // водорасли
  const weed=(x,h,sw,c)=>{let o=`<path d="M${x} 500C${x-sw} ${500-h*.35} ${x+sw} ${500-h*.65} ${x+sw*.3} ${500-h}" stroke="${c}" stroke-width="4" fill="none" stroke-linecap="round"/>`;for(let i=1;i<8;i++){const t=i/8.4,X=x+Math.sin(t*5)*sw*-.3,Y=500-h*t;o+=`<path d="${leaf(26-i*1.4,5.5)}" fill="${c}" transform="translate(${P(X)} ${P(Y)}) rotate(${i%2?-36:-144})"/>`;}return o;};
  s+=weed(34,150,16,'#1f7a68')+weed(62,104,-12,'#2c9277')+weed(504,164,-16,'#1f7a68')+weed(476,110,12,'#2c9277');
  // шаранът
  const body='M-176 14C-160 -22 -118 -62 -52 -74C20 -86 92 -56 142 -14C152 -8 156 8 146 14C96 48 40 72 -28 74C-94 76 -150 50 -176 14Z';
  const rays=(pts,w=2)=>`<path d="${pts}" stroke="#5f2612" stroke-width="${w}" fill="none" stroke-linecap="round" opacity=".55"/>`;
  s+=`<ellipse cx="280" cy="348" rx="230" ry="130" fill="url(#nk7)" opacity=".45"/><g transform="translate(262 340) rotate(-7)">`;
  s+=`<path d="M134 -10C160 -20 178 -54 214 -66C216 -40 204 -18 184 2C206 18 220 44 216 68C182 60 160 30 134 14Z" fill="url(#nk4)"/>`+rays('M146 -4C168 -14 190 -36 206 -56M150 -1C170 -8 188 -22 202 -36M150 5C172 14 190 34 206 56M152 3C172 8 188 20 200 34');
  s+=`<path d="M-56 -70C-50 -104 -30 -114 -14 -108C10 -106 60 -88 104 -42L96 -36C60 -58 0 -74 -56 -70Z" fill="url(#nk4)"/>`+rays('M-42 -74L-34 -104M-26 -76L-14 -105M-8 -76L6 -101M10 -73L26 -95M28 -69L46 -86M46 -62L64 -76M64 -54L80 -66');
  s+=`<path d="M-18 70C-14 92 -2 108 18 112C26 100 24 82 14 66Z" fill="url(#nk4)"/>`+rays('M-8 74L10 106M2 72L18 102')+`<path d="M76 44C84 62 98 72 116 72C118 58 112 42 100 30Z" fill="url(#nk4)"/>`+rays('M84 46L108 68M92 40L113 60');
  s+=`<path d="${body}" fill="url(#nk3)"/><g clip-path="url(#nkc)">`;
  let a1='',a2='';for(let j=0;j<10;j++)for(let i=0;i<13;i++){const x=-74+i*19+(j%2)*9.5,y=-80+j*17;if(x>150)continue;a1+=`M${x} ${y}C${x+13} ${y+1} ${x+13} ${y+17} ${x} ${y+18}`;if((i+j)%2)a2+=`M${x} ${y}C${x+13} ${y+1} ${x+13} ${y+17} ${x} ${y+18}C${x+5} ${y+12} ${x+5} ${y+6} ${x} ${y}Z`;}
  s+=`<path d="${a2}" fill="#fff3c4" opacity=".45"/><path d="${a1}" fill="none" stroke="#8f5418" stroke-width="1.800" opacity=".8"/><path d="M-70 -6C-10 -14 80 -10 150 0" stroke="#7a4312" stroke-width="2.200" stroke-dasharray="6 7" fill="none" opacity=".7"/><path d="M-180 60C-90 40 60 50 160 10V90H-180Z" fill="#fff" opacity=".18"/><path d="M-176 14C-160 -22 -118 -62 -52 -74C-66 -40 -66 30 -46 80C-110 76 -150 50 -176 14Z" fill="#e0a440"/><path d="M-176 14C-150 26 -100 32 -58 24C-56 44 -52 60 -46 80C-110 76 -150 50 -176 14Z" fill="#fbe0a0" opacity=".75"/></g>`;
  s+=`<path d="M-54 -72C-74 -40 -72 30 -48 73" fill="none" stroke="#7a4312" stroke-width="4" stroke-linecap="round"/><path d="M-82 -48C-94 -20 -92 20 -78 48" fill="none" stroke="#a86a20" stroke-width="2.200" stroke-linecap="round" opacity=".7"/>`;
  s+=`<circle cx="-124" cy="-14" r="11.500" fill="#fff0c0" stroke="#7a4312" stroke-width="2"/><circle cx="-125" cy="-14" r="6.800" fill="#1b1410"/><circle cx="-127.500" cy="-17" r="2.300" fill="#fff"/><path d="M-154 -10l5 -3" stroke="#7a4312" stroke-width="3" stroke-linecap="round"/>`;
  s+=`<path d="M-177 13C-184 16 -184 24 -174 25C-166 26 -158 24 -152 20" fill="#e9a35a" stroke="#7a4312" stroke-width="2.400" stroke-linejoin="round"/><path d="M-160 26C-164 36 -160 44 -152 48M-150 26C-150 34 -144 39 -138 40" stroke="#c98a2e" stroke-width="3.400" fill="none" stroke-linecap="round"/>`;
  s+=`<path d="M-54 26C-26 22 0 40 4 66C-22 72 -50 56 -58 36Z" fill="url(#nk4)" stroke="#7a3418" stroke-width="1.400"/>`+rays('M-48 34C-28 38 -12 50 -2 62M-46 40C-32 46 -22 54 -14 64M-42 31C-22 32 -6 44 2 56')+`<path d="M-148 -18C-128 -42 -104 -56 -78 -61" stroke="#fff3c4" stroke-width="5" stroke-linecap="round" fill="none" opacity=".5"/></g>`;
  // мехурчета
  [[66,300,8],[54,276,5],[74,258,4],[60,238,3],[90,322,4],[470,270,6],[484,248,4],[472,232,3],[118,452,4],[410,446,5],[424,428,3]].forEach(([x,y,q])=>s+=`<circle cx="${x}" cy="${y}" r="${q}" fill="#d9fff2" opacity=".22"/><circle cx="${x}" cy="${y}" r="${q}" fill="none" stroke="#d9fff2" stroke-width="1.400" opacity=".85"/><circle cx="${P(x-q*.35)}" cy="${P(y-q*.35)}" r="${P(q*.25)}" fill="#fff"/>`);
  for(let i=0;i<20;i++)s+=`<circle cx="${P(r()*540)}" cy="${P(240+r()*240)}" r="${P(.8+r()*1.300)}" fill="#d9fff2" opacity="${P(.2+r()*.35)}"/>`;
  return s+grainRect(53)+bands(["...aaa......","..aaaaa..a..",".acaaaaaaa..","aaaaabaaa...",".aaaaaaaaa..","..aaaaa..a..","...aaa......"],{a:'#f0c062',b:'#c8402f',c:'#0c3441'});
}
card({
  id: 'nikulden', art: artNikul, top: 500,
  colors: { ink: '#e2f1ef', title: '#fff2d4', accent: '#f3c869', muted: '#b9d6d6', line: 'rgba(243,200,105,.38)', head: '#fff0c9', seal: '#f0c062', panel: 'rgba(0,0,0,.14)', leaf: '#0a3a48' },
  demo: { h: 'Честит Никулден!', to: 'За Николай и Нина', w: 'Спокойни води, верен курс и богат рибник на трапезата!', l: 'Шаранът е „слуга на свети Никола“: когато вълни пробили лодката му, светецът запушил дупката с шаран и спасил спътниците си.' },
});
