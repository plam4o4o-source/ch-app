(()=>{
const at=(x,y,r,k,inner)=>`<g transform="translate(${P(x)} ${P(y)})${r?` rotate(${P(r)})`:''}${k&&k!==1?` scale(${P(k)})`:''}">${inner}</g>`;
const rg=(id,...st)=>`<radialGradient id="${id}">${st.map(([o,c,a])=>`<stop offset="${o}" stop-color="${c}"${a==null?'':` stop-opacity="${a}"`}/>`).join('')}</radialGradient>`;
const lg=(id,...st)=>`<linearGradient id="${id}" x2="0" y2="1">${st.map(([o,c,a])=>`<stop offset="${o}" stop-color="${c}"${a==null?'':` stop-opacity="${a}"`}/>`).join('')}</linearGradient>`;
const dots=(pts,w,c,o)=>`<path d="${pts.map(([x,y])=>`M${P(x)} ${P(y)}h.1`).join('')}" stroke="${c}" stroke-width="${w}" stroke-linecap="round" fill="none"${o?` opacity="${o}"`:''}/>`;
// по-лек запис: един знак след запетаята и общ заоблен край на линиите
const slim=s=>{const n=(t,q)=>t.replace(/-?\d*\.\d+/g,v=>String(Math.round(v*q)/q).replace(/^(-?)0\./,'$1.'));return '<g stroke-linecap="round">'+s.replace(/ stroke-linecap="round"/g,'').replace(/ d="([^"]*)"/g,(m,d)=>` d="${n(d,10).replace(/ +(?=[-A-Za-z])/g,'').replace(/([A-Za-z]) +/g,'$1')}"`).replace(/translate\([^)]*\)/g,m=>n(m,10))+'</g>';};
// лентите горе и долу: всеки ред клетки е къса дебела черта — много по-кратък път от квадратчета
const ribbon=(m,c1,c2,cell=3)=>[[10,c1],[950-m.length*cell,c2||c1]].map(([y,c])=>{const o={};m.forEach((row,j)=>{const w=row.length;for(let i=0,N=540/cell;i<N;){const ch=row[i%w];let k=i;while(k<N&&row[k%w]===ch)k++;if(ch!=='.')(o[ch]=o[ch]||[]).push(`M${i*cell} ${y+(j+.5)*cell}h${(k-i)*cell}`);i=k;}});return Object.entries(o).map(([k,v])=>`<path d="${v.join('')}" stroke="${c[k]}" stroke-width="${cell}" fill="none"/>`).join('');}).join('');
const N_flake=["a..a..a.....",".a.a.a...b..","..aaa...bbb.","aaaaaaa.bbb.","..aaa...bbb.",".a.a.a...b..","a..a..a....."];
// Първи ден на зимата: червенушка на заснежен шипков клон
function artWinter(){
  let s=`<defs>${grain(14)}${lg('wiA',[0,'#565c9c'],[.08,'#6d70ab'],[.22,'#b3a5cb'],[.36,'#eebfc4'],[.47,'#fbdcc4'],[1,'#fbdcc4'])}${rg('wiB',[0,'#fffaf0'],[.8,'#ffeccb'],[1,'#ffdcb8'])}${rg('wiC',[0,'#fff0dc',.85],[1,'#fff0dc',0])}${rg('wiD',[0,'#ff8a5e'],[.6,'#e2502f'],[1,'#ab2f22'])}${lg('wiE',[0,'#a9b4c4'],[1,'#6b788e'])}${lg('wiF',[0,'#3b3f55'],[1,'#171926'])}${rg('wiG',[0,'#ff7a55'],[.6,'#cf2f24'],[1,'#85141a'])}${lg('wiH',[0,'#f8f6fc'],[1,'#e7e6f3'])}${lg('wiI',[0,'#fff'],[1,'#ccd2ea'])}</defs>
  <rect width="540" height="960" fill="url(#wiA)"/><circle cx="318" cy="238" r="240" fill="url(#wiC)"/><circle cx="318" cy="238" r="116" fill="url(#wiB)"/>`;
  s+=`<path d="M0 392L60 352L112 376L190 318L250 362L330 306L402 360L462 330L540 372V520H0Z" fill="#a79bc4"/><path d="M190 318L216 338L204 336L192 350L180 336L166 336ZM330 306L358 328L344 326L332 342L318 326L304 326ZM462 330L484 341L474 341L464 350L454 340L446 340Z" fill="#fff" opacity=".85"/><path d="M0 424C80 396 170 402 250 418C340 392 440 396 540 414V520H0Z" fill="#8d88b8"/>`;
  // далечна борова гора
  let t='';const r=rnd(33);for(let x=-6;x<550;x+=13){const h=22+r()*24,y=430+Math.sin(x/60)*4;for(let k=0;k<3;k++){const w=(9-k*2.3)*(h/30),yy=y-k*h*.27;t+=`M${P(x-w)} ${P(yy)}L${P(x)} ${P(yy-h*.45)}L${P(x+w)} ${P(yy)}Z`;}}
  s+=`<path d="${t}" fill="#5f5f96"/>`;
  s+=`<path d="M0 452C120 424 240 440 330 446C420 450 480 440 540 432V960H0Z" fill="url(#wiH)"/><path d="M0 470C120 446 200 462 280 464" stroke="#d3d2e8" stroke-width="3" stroke-linecap="round" fill="none"/>`;
  // клонът
  s+=`<path d="M560 300C470 330 400 336 318 348C230 360 120 352-20 392" stroke="#4a3340" stroke-width="13" fill="none"/><path d="M392 337C400 372 420 392 452 404M196 356C170 324 130 310 96 308M96 366C70 396 62 410 60 428M452 330C470 296 492 280 520 270" stroke="#4a3340" stroke-width="6" fill="none" stroke-linecap="round"/><path d="M300 350L306 338M232 358L224 368M420 334L414 322M140 366L134 356" stroke="#4a3340" stroke-width="4.5" stroke-linecap="round"/>
  <path d="M556 292C470 320 400 326 330 337C326 342 336 344 344 342C420 332 480 328 558 302ZM256 346C190 352 90 350-12 380C40 374 70 364 110 362C160 360 210 360 256 354C264 352 262 346 256 346Z" fill="url(#wiI)"/><path d="M190 346C168 320 132 304 98 302C130 312 160 330 180 350ZM400 366C410 384 428 394 450 398C428 400 410 392 400 380ZM456 316C472 290 492 276 516 266C498 284 480 298 464 320Z" fill="#fff"/>`;
  const hip=(x,y,a,k)=>at(x,y,a,k,`<path d="M0-20V-8" stroke="#6b3a36" stroke-width="2.6" stroke-linecap="round"/><ellipse cy="6" rx="11" ry="15" fill="url(#wiG)"/><path d="M-3 20L-6 28L0 22L6 28L3 20Z" fill="#4a2a24"/><ellipse cx="-4" cy="0" rx="2.2" ry="4.5" fill="#fff" opacity=".7"/><path d="M-9-4C-7-11 7-11 9-4C5-6 2-2 0-4C-3-2-5-6-9-4Z" fill="#fff"/>`);
  s+=hip(96,326,12,1.05)+hip(70,322,30,.9)+hip(60,446,0,1)+hip(84,436,-16,.9)+hip(454,424,-14,1.05)+hip(430,416,8,.95)+hip(520,290,-10,1)+hip(492,304,8,.85)+hip(150,380,0,.9);
  // червенушката
  s+=at(284,250,0,1.12,`<path d="M58 34C82 48 112 74 134 108L118 116L108 108L100 118C82 96 62 74 46 58Z" fill="url(#wiF)"/>
   <path d="M-52-58C-36-78-2-78 16-58C44-40 72-10 78 30C82 60 56 84 22 86C-22 88-56 60-60 22C-64-8-64-40-52-58Z" fill="url(#wiD)"/>
   <path d="M34 66C52 54 66 44 76 32C82 58 60 82 34 85C24 82 24 74 34 66Z" fill="#fbf4f4"/>
   <path d="M2-62C40-54 74-16 86 30C62 34 32 10 18-20C10-34 2-48 2-62Z" fill="url(#wiE)"/>
   <path d="M20-22C48-22 80 14 100 62C76 62 46 46 30 20C22 6 18-8 20-22Z" fill="url(#wiF)"/><path d="M26 8C44 8 62 18 74 34C62 34 42 30 32 20Z" fill="#f2f0f6"/><path d="M50 36C66 42 80 50 92 58M42 34C56 46 72 54 88 60" stroke="#6d7390" stroke-width="1.3" fill="none" stroke-linecap="round"/>
   <path d="M-63-34C-68-62-46-84-20-82C2-80 16-66 16-48C2-56-14-58-30-52C-34-40-46-32-63-34Z" fill="url(#wiF)"/>
   <path d="M-57-54C-72-53-83-45-85-34C-75-34-66-31-55-31C-50-38-50-47-57-54Z" fill="#2a2c3a"/><path d="M-83-37C-74-41-64-42-54-42" stroke="#6d7390" stroke-width="1.2" fill="none"/>
   <circle cx="-34" cy="-62" r="4.6" fill="#0c0d14"/><circle cx="-35.5" cy="-63.5" r="1.5" fill="#fff"/><path d="M-44-20C-46 6-40 32-28 48" stroke="#ffc4a4" stroke-width="7" stroke-opacity=".5" fill="none" stroke-linecap="round"/><path d="M-20-6C-16-2-12-2-8-6M-22 16C-18 20-14 20-10 16M0 6C4 10 8 10 12 6M-6 36C-2 40 2 40 6 36" stroke="#b83a28" stroke-width="1.6" fill="none" stroke-linecap="round"/>
   <path d="M-6 84L-8 92M12 84L12 91M-16 95C-14 89-8 89-6 95M-8 95C-6 89 0 89 2 95M4 94C6 88 12 88 14 94M12 94C14 88 20 88 22 94" stroke="#5a3a40" stroke-width="3.4" stroke-linecap="round" fill="none"/>`);
  const A=[],B=[];for(let i=0;i<96;i++){const x=r()*540,y=76+r()*370;if(Math.abs(x-275)<92&&y>150&&y<370)continue;(i%3?A:B).push([x,y]);}
  s+=dots(A,3,'#fff',.8)+dots(B,5.2,'#fff',.85);
  return slim(s)+grainRect(14,.12)+ribbon(N_flake,{a:'#fff',b:'#ffd9cf'},{a:'#6a64a0',b:'#cf3f2e'});
}
card({
  id: 'winter', art: artWinter, top: 488,
  colors: { ink: '#3d3a5e', title: '#38336a', accent: '#b0352a', muted: '#57547a', line: 'rgba(56,51,106,.22)', head: '#ffffff', seal: '#38336a', panel: 'rgba(255,255,255,.6)', leaf: '#ffd9cf' },
  demo: { h: 'Честит първи ден<br>на зимата!', w: 'Навън е студено, но нека у вас е топло — с книга, чай и хора, на които държите!', l: 'Зимното слънцестоене носи най-късия ден и най-дългата нощ. От него нататък светлината всеки ден печели по малко.' },
});
})();
