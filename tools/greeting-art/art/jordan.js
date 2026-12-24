function artJordan(){
  let s=`<defs>${grain(41)}<linearGradient id="jd1" x2="0" y2="1"><stop offset="0" stop-color="#bfe2e6"/><stop offset=".45" stop-color="#e3f3f4"/><stop offset="1" stop-color="#c9e4e8"/></linearGradient>
  <radialGradient id="jd2" cx=".5" cy=".5" r=".62"><stop offset="0" stop-color="#1f8a97"/><stop offset=".5" stop-color="#0d5668"/><stop offset="1" stop-color="#062f40"/></radialGradient>
  <radialGradient id="jd3"><stop offset="0" stop-color="#ffe7a3" stop-opacity=".75"/><stop offset=".5" stop-color="#ffdf8c" stop-opacity=".22"/><stop offset="1" stop-color="#ffdf8c" stop-opacity="0"/></radialGradient>
  <linearGradient id="jd4" x2="1"><stop offset="0" stop-color="#d79a55"/><stop offset=".45" stop-color="#b87539"/><stop offset="1" stop-color="#7f4a20"/></linearGradient>
  <linearGradient id="jd5" x2="0" y2="1"><stop offset="0" stop-color="#d79a55"/><stop offset=".5" stop-color="#b87539"/><stop offset="1" stop-color="#7f4a20"/></linearGradient>
  <linearGradient id="jd6" x2="1" y2="1"><stop offset="0" stop-color="#fff6cf"/><stop offset=".5" stop-color="#e8bd58"/><stop offset="1" stop-color="#a97a22"/></linearGradient>
  <linearGradient id="jd7" x2="1" y2="1"><stop offset="0" stop-color="#ffffff"/><stop offset="1" stop-color="#c2e4e9"/></linearGradient>
  <clipPath id="jdc"><path d="M66 196L118 124L196 104L262 88L352 100L424 122L486 190L500 270L478 352L420 414L330 446L240 440L150 428L82 372L44 286Z"/></clipPath></defs>
  <rect width="540" height="960" fill="url(#jd1)"/>`;
  const hole=[[66,196],[118,124],[196,104],[262,88],[352,100],[424,122],[486,190],[500,270],[478,352],[420,414],[330,446],[240,440],[150,428],[82,372],[44,286]];
  const r=rnd(17),cx=270,cy=272;
  // плочи от лед около водата: всяка с лек оттенък
  hole.forEach((p,i)=>{const q=hole[(i+1)%hole.length],f=(v,k)=>[cx+(v[0]-cx)*k,cy+(v[1]-cy)*k],k=1.55+r()*.35,a=f(p,k),b=f(q,k+.1);
    s+=`<path d="M${p}L${q}L${P(b[0])} ${P(b[1])}L${P(a[0])} ${P(a[1])}Z" fill="${['#fff','#a9d6dd','#eefafa','#8fc7d1'][i%4]}" opacity="${P(.22+r()*.22)}"/>`;
    const m=f(p,1.25+r()*.2),mx=P(m[0]+(r()-.5)*14),my=P(m[1]+(r()-.5)*14);
    s+=`<path d="M${p}L${mx} ${my}L${P(a[0])} ${P(a[1])}M${mx} ${my}l${P((r()-.5)*60)} ${P((r()-.5)*50)}" fill="none" stroke="#5fa8b6" stroke-width="1.5" opacity=".6"/><path d="M${p}L${mx} ${my}L${P(a[0])} ${P(a[1])}" fill="none" stroke="#fff" stroke-width="1.4" opacity=".85" transform="translate(1.6 1.6)"/>`;});
  const hd='M'+hole.map(p=>p.join(' ')).join('L')+'Z';
  // дебелината на леда и водата
  s+=`<path d="${hd}" fill="#fff" stroke="#fff" stroke-width="13" stroke-linejoin="round"/><path d="${hd}" fill="#7cc4cf"/><g clip-path="url(#jdc)"><path d="${hd}" fill="#4a9fb0" transform="translate(0 9)"/><path d="${hd}" fill="url(#jd2)" transform="translate(0 20)"/>`;
  s+=`<path d="M66 196L118 124L196 104L262 88L352 100L424 122L486 190" transform="translate(0 20)" fill="none" stroke="#bfeaf0" stroke-width="2" opacity=".75"/>`;
  s+=`<circle cx="270" cy="262" r="190" fill="url(#jd3)"/>`;
  // вълничките от хвърления кръст
  [[96,58,.55,3],[132,84,.42,2.4],[170,112,.32,2],[208,140,.22,1.7]].forEach(([a,b,o,w],i)=>s+=`<ellipse cx="270" cy="312" rx="${a}" ry="${b}" fill="none" stroke="#c9f3f3" stroke-width="${w}" opacity="${o}" stroke-dasharray="${90+i*30} ${12+i*8} ${40+i*10} ${10+i*6}"/>`);
  for(let i=0;i<26;i++){const x=70+r()*400,y=150+r()*270,l=10+r()*26;s+=`<path d="M${P(x)} ${P(y)}q${P(l/2)} ${P(-3-r()*3)} ${P(l)} 0" fill="none" stroke="${i%3?'#8fdbe0':'#ffe9ae'}" stroke-width="1.8" stroke-linecap="round" opacity="${P(.3+r()*.45)}"/>`;}
  s+=`</g>`;
  // плаващи късове лед
  const floe=(x,y,d,q=1)=>`<g transform="translate(${x} ${y}) scale(${q})"><path d="${d}" fill="#052a38" opacity=".35" transform="translate(3 13)"/><path d="${d}" fill="#6dbccb" transform="translate(0 7)"/><path d="${d}" fill="url(#jd7)"/><path d="${d}" fill="none" stroke="#fff" stroke-width="1.4"/></g>`;
  s+=floe(112,196,'M-30 -8L-6 -24L24 -16L34 4L8 18L-22 14Z')+floe(436,226,'M-26 -14L8 -22L30 -6L22 16L-10 20L-30 6Z',1.05)+floe(112,352,'M-24 -12L6 -18L28 -2L14 16L-18 14Z',.95)+floe(404,376,'M-34 -4L-10 -20L24 -14L32 8L2 20L-26 14Z',1)+floe(396,150,'M-16 -8L6 -12L18 2L4 11L-14 7Z',.9)+floe(84,276,'M-12 -7L6 -9L14 3L0 9Z',1);
  // кръстът с китка босилек
  s+=`<g transform="translate(270 262) rotate(-11)">`;
  const cross='M-15 -132Q-15 -144 0 -144Q15 -144 15 -132L13 -49L72 -51Q84 -51 84 -36Q84 -21 72 -21L13 -23L15 130Q15 142 0 142Q-15 142 -15 130L-13 -23L-72 -21Q-84 -21 -84 -36Q-84 -51 -72 -51L-13 -49Z';
  s+=`<path d="${cross}" fill="#03222f" opacity=".45" transform="translate(9 14)"/>`;
  const G=['#2f7a48','#3f9459','#56ab69','#256a3e'];
  const bleaf=(x,y,a,l,k)=>`<g transform="translate(${P(x)} ${P(y)}) rotate(${P(a)})"><path d="${leaf(l,l*.46)}" fill="${G[k%4]}"/><path d="M0 0C${P(l*.3)} ${P(l*.46)} ${P(l*.7)} ${P(l*.46)} ${l} 0Z" fill="#164a2b" opacity=".35"/><path d="M2 0H${P(l*.86)}" stroke="#a8dba4" stroke-width="1" opacity=".7"/></g>`;
  const sprig=(a,len,fl)=>{let o=`<g transform="translate(0 74) rotate(${a})"><path d="M0 34L0 ${-len}" stroke="#4d8a4c" stroke-width="3" stroke-linecap="round"/>`;const n=4;
    for(let k=0;k<n;k++){const y=-14-k*(len-20)/n,l=31-k*3.4;o+=bleaf(0,y,-28-k*7,l,k)+bleaf(0,y,208+k*7,l,k+1);}
    o+=bleaf(0,-len+6,-90,20,2);
    if(fl)o+=`<path d="M0 ${-len+10}V${-len-26}" stroke="#5f9a58" stroke-width="2"/>`;if(fl)for(let k=0;k<5;k++)o+=`<circle cx="${k%2?4:-4}" cy="${-len-6-k*5}" r="${P(4-k*.4)}" fill="#fff"/><circle cx="${k%2?4:-4}" cy="${-len-5-k*5}" r="1.3" fill="#c9b7e0"/>`;
    return o+`</g>`;};
  s+=sprig(-64,84,1)+sprig(64,84,1)+sprig(-36,82,0)+sprig(36,82,0);
  s+=`<path d="${cross}" fill="url(#jd4)"/><path d="M-13 -49L-72 -51Q-84 -51 -84 -36Q-84 -21 -72 -21L-13 -23ZM13 -49L72 -51Q84 -51 84 -36Q84 -21 72 -21L13 -23Z" fill="url(#jd5)"/>`;
  s+=`<path d="M-6 -120C-9 -96 -4 -80 -7 -56M5 -124C8 -100 3 -84 6 -60M-6 0C-9 30 -3 60 -7 116M6 -4C3 40 9 70 5 124M-66 -41C-50 -44 -36 -39 -20 -42M66 -31C50 -28 36 -33 20 -30M-64 -30C-48 -27 -36 -32 -22 -30M64 -42C48 -45 36 -40 22 -43" fill="none" stroke="#6b3c18" stroke-width="1.2" opacity=".5"/>`;
  // обков по краищата
  s+=`<path d="M-15 -122V-132Q-15 -144 0 -144Q15 -144 15 -132V-122Z" fill="url(#jd6)"/><path d="M-15 122V130Q-15 142 0 142Q15 142 15 130V122Z" fill="url(#jd6)"/><path d="M-66 -51H-72Q-84 -51 -84 -36Q-84 -21 -72 -21H-66Z" fill="url(#jd6)"/><path d="M66 -51H72Q84 -51 84 -36Q84 -21 72 -21H66Z" fill="url(#jd6)"/>`;
  s+=`<path d="M0 -62A26 26 0 1 1 0 -10A26 26 0 1 1 0 -62Z" fill="url(#jd6)"/><circle cy="-36" r="21" fill="none" stroke="#8a5a1a" stroke-width="1.4"/><circle cy="-36" r="16.5" fill="#8f5525"/><path d="M0 -47V-25M-11 -36H11" stroke="#fff1c2" stroke-width="4" stroke-linecap="round"/>`;
  s+=`<path d="M-11 -128V-54M-11 -18V118" stroke="#f3c88b" stroke-width="1.8" opacity=".6"/>`;
  // червеният конец
  s+=[84,90,96,102].map((y,i)=>`<path d="M-17 ${y+(i%2)}C-6 ${y+5} 6 ${y+5} 17 ${y-(i%2)}" stroke="${i%2?'#e2393f':'#b81c28'}" stroke-width="5" fill="none" stroke-linecap="round"/>`).join('');
  s+=`<path d="M10 100C34 104 34 124 22 138M8 102C22 112 20 128 32 146" stroke="#d2262f" stroke-width="3" fill="none" stroke-linecap="round"/><circle cx="12" cy="99" r="5" fill="#e2393f"/></g>`;
  s+=sparkle(270,112,13,'#fff',.95)+sparkle(196,214,8,'#fff3c9',.9)+sparkle(362,300,8,'#fff3c9',.85)+sparkle(48,120,8,'#fff',.9)+sparkle(500,420,8,'#fff',.9)+sparkle(38,432,6,'#fff',.8)+sparkle(494,112,6,'#fff',.9);
  return s+grainRect(41,.1)+bands(["....aa......","...a..a.....","..a....a..aa","aa..cc..aa..","..a....a..aa","...a..a.....","....aa......"],{a:'#0f6173',c:'#c8963a'});
}
card({
  id: 'jordan', art: artJordan, top: 488,
  colors: { ink: '#1d4753', title: '#0a4252', accent: '#8d5f12', muted: '#36606b', line: 'rgba(15,97,115,.3)', head: '#0f5566', seal: '#0f6173', panel: 'rgba(255,255,255,.5)', leaf: '#fff' },
  demo: { h: 'Честит<br>Йордановден!', w: 'Нека светената вода донесе здраве и чистота в дома ви, а годината ви бъде светла и благодатна!', l: 'На Богоявление свещеникът хвърля кръста във водата и мъжете се спускат за него. Ако кръстът замръзне, вярва се, че годината ще е плодородна.' },
});
