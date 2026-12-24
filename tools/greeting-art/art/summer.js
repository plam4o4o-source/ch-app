(()=>{
const at=(x,y,r,k,inner)=>`<g transform="translate(${P(x)} ${P(y)})${r?` rotate(${P(r)})`:''}${k&&k!==1?` scale(${P(k)})`:''}">${inner}</g>`;
const pol=(cx,cy,R,a)=>[cx+R*Math.cos(a*D),cy+R*Math.sin(a*D)];
const rg=(id,...st)=>`<radialGradient id="${id}">${st.map(([o,c,a])=>`<stop offset="${o}" stop-color="${c}"${a==null?'':` stop-opacity="${a}"`}/>`).join('')}</radialGradient>`;
const rgAt=(id,cx,cy,r,...st)=>rg(id,...st).replace('<radialGradient',`<radialGradient cx="${cx}" cy="${cy}" r="${r}"`);
const lg=(id,...st)=>`<linearGradient id="${id}" x2="0" y2="1">${st.map(([o,c,a])=>`<stop offset="${o}" stop-color="${c}"${a==null?'':` stop-opacity="${a}"`}/>`).join('')}</linearGradient>`;
const dots=(pts,w,c,o)=>`<path d="${pts.map(([x,y])=>`M${P(x)} ${P(y)}h.1`).join('')}" stroke="${c}" stroke-width="${w}" stroke-linecap="round" fill="none"${o?` opacity="${o}"`:''}/>`;
// по-лек запис: един знак след запетаята и общ заоблен край на линиите
const slim=s=>{const n=(t,q)=>t.replace(/-?\d*\.\d+/g,v=>String(Math.round(v*q)/q).replace(/^(-?)0\./,'$1.'));return '<g stroke-linecap="round">'+s.replace(/ stroke-linecap="round"/g,'').replace(/ d="([^"]*)"/g,(m,d)=>` d="${n(d,10).replace(/ +(?=[-A-Za-z])/g,'').replace(/([A-Za-z]) +/g,'$1')}"`).replace(/translate\([^)]*\)/g,m=>n(m,10))+'</g>';};
// лентите горе и долу: всеки ред клетки е къса дебела черта — много по-кратък път от квадратчета
const ribbon=(m,c1,c2,cell=3)=>[[10,c1],[950-m.length*cell,c2||c1]].map(([y,c])=>{const o={};m.forEach((row,j)=>{const w=row.length;for(let i=0,N=540/cell;i<N;){const ch=row[i%w];let k=i;while(k<N&&row[k%w]===ch)k++;if(ch!=='.')(o[ch]=o[ch]||[]).push(`M${i*cell} ${y+(j+.5)*cell}h${(k-i)*cell}`);i=k;}});return Object.entries(o).map(([k,v])=>`<path d="${v.join('')}" stroke="${c[k]}" stroke-width="${cell}" fill="none"/>`).join('');}).join('');
const N_sun=["....a.......",".a..a..a....","..abbba...c.","aaabcbaaaccc","..abbba...c.",".a..a..a....","....a......."];
// Първи ден на лятото: слънчоглед над полето
function artSummer(){
  let s=`<defs>${grain(12)}${lg('suA',[0,'#1f7fc4'],[.3,'#5bb4e4'],[.47,'#c3e6f2'],[.52,'#fff0b8'],[1,'#ffe9a0'])}${rgAt('suB',.5,1,1,[0,'#e07a12'],[.45,'#f8b21c'],[1,'#ffd945'])}${rgAt('suC',.5,1,1,[0,'#c8600c'],[.5,'#ee9a14'],[1,'#f9bf2b'])}${rg('suD',[0,'#6b4420'],[.55,'#4a2a14'],[1,'#2e180c'])}${lg('suE',[0,'#6fae3f'],[1,'#3f7d2c'])}${lg('suF',[0,'#f3c93a'],[1,'#d99f1e'])}${lg('suG',[0,'#fff1bd'],[1,'#ffe9a4'])}${rg('suH',[0,'#fff',.55],[1,'#fff',0])}</defs>
  <rect width="540" height="960" fill="url(#suA)"/><circle cx="270" cy="250" r="260" fill="url(#suH)"/>`;
  const cloud=(x,y,k,o)=>at(x,y,0,k,`<path d="M-58 14C-72 14-72-4-56-5C-52-20-32-22-25-11C-17-27 12-26 15-8C28-17 46-9 43 3C58 2 60 14 48 14Z" fill="#fff" opacity="${o}"/>`);
  s+=cloud(64,176,1.05,.9)+cloud(486,130,.95,.9)+cloud(502,300,.7,.75)+cloud(34,318,.6,.7);
  s+=`<path d="M0 382C70 352 130 356 200 374C280 346 350 350 410 368C470 346 510 346 540 352V480H0Z" fill="#6fa86a"/><path d="M0 396C130 376 400 376 540 394V500H0Z" fill="url(#suF)"/>`;
  // редове слънчогледи в далечината
  for(let j=0;j<5;j++){const y=396+j*13+j*j*.9,w=4.5+j*3,A=[],B=[],G=[];for(let x=-(j%2)*w*.8+4;x<545;x+=w*1.75){const yy=y+8*Math.pow((x-270)/270,2)*-.4+Math.sin(x*3.1)*1.4;A.push([x,yy]);B.push([x,yy]);G.push([x,yy+w*.75]);}
    s+=dots(G,w*1.15,j%2?'#4d8a34':'#5b9a3c')+dots(A,w,j%2?'#ffd23a':'#fbc22a')+dots(B,w*.44,'#5a3314');}
  // стъблото и листата
  s+=`<path d="M272 300C280 360 262 420 270 520" stroke="url(#suE)" stroke-width="17" fill="none"/><path d="M267 300C275 360 257 420 265 520" stroke="#8cc653" stroke-width="3.5" fill="none"/>`;
  const L=(a,b,v)=>`<path d="M0 0C10-40 50-66 92-60C112-58 132-46 150-34C130-10 104 14 66 18C38 22 12 14 0 0Z" fill="${a}"/><path d="M0 0C40-16 100-30 150-34C130-10 104 14 66 18C38 22 12 14 0 0Z" fill="${b}"/><path d="M0 0C40-16 100-30 142-34M40-14C46-30 58-44 72-52M70-22C78-36 92-46 106-50M52-18C64-8 76 4 82 12M84-26C96-18 106-10 110-2" stroke="${v}" stroke-width="2" fill="none" stroke-linecap="round"/>`;
  s+=at(272,440,8,.92,L('#5fa33a','#3f7f2c','#a9d572'))+`<g transform="translate(266 452) scale(-.9 .9) rotate(4)">${L('#6bb043','#4a8b31','#b6de80')}</g>`;
  // цветът
  const pt=(w,h)=>`M0-50C${-w} ${P(-h*.62)} ${P(-w*.8)} ${P(-h*.86)} 0 ${-h}C${P(w*.8)} ${P(-h*.86)} ${w} ${P(-h*.62)} 0-50Z`;
  let f=`<circle cx="6" cy="10" r="118" fill="#1a5c8a" opacity=".12"/><circle cx="4" cy="6" r="104" fill="#1a5c8a" opacity=".12"/>`;
  for(let k=0;k<21;k++)f+=`<path d="${pt(21,146+(k%3)*6)}" fill="url(#suC)" stroke="#b8600c" stroke-width=".8" transform="rotate(${P(k*360/21+8)})"/>`;
  for(let k=0;k<21;k++)f+=`<g transform="rotate(${P(k*360/21)})"><path d="${pt(20,132+(k*5%4)*4)}" fill="url(#suB)" stroke="#cf7d10" stroke-width=".8"/><path d="M-3-66C-4-84-3-100-1-114M4-66C5-80 4-92 3-102" stroke="#d98412" stroke-width="1.2" fill="none" stroke-linecap="round"/></g>`;
  f+=`<circle r="66" fill="#7d4a18"/><circle r="61" fill="url(#suD)"/>`;
  const R=[[],[],[]];for(let k=2;k<330;k++){const q=3.25*Math.sqrt(k),p=pol(0,0,q,k*137.508);R[q<25?0:q<44?1:2].push(p);}
  f+=dots(R[0],3.6,'#8f8a34')+dots(R[1],3.8,'#8a5522')+dots(R[2],4.4,'#e0901c')+dots(R[2].filter((_,i)=>i%2),2.2,'#ffd65a')+dots(R[1].filter((_,i)=>i%3===0),2,'#c98a3c');
  s+=at(270,246,-6,1,f);
  // пчела
  s+=at(396,172,-28,1.15,`<ellipse cx="-3" cy="-13" rx="8" ry="14" fill="#fff" opacity=".8" stroke="#8fb6c9" stroke-width=".8" transform="rotate(-24)"/><ellipse cx="8" cy="-12" rx="6.5" ry="11" fill="#fff" opacity=".7" stroke="#8fb6c9" stroke-width=".8" transform="rotate(12)"/><ellipse cx="6" rx="17" ry="9.5" fill="#f2ae1f"/><path d="M2-9.2V9.2M9-9.2V9.2M16-7V7" stroke="#2c1a10" stroke-width="3.6"/><circle cx="-11" r="7" fill="#3a2413"/><path d="M-15-5C-18-11-22-12-25-11M-12-6C-13-13-17-15-20-16" stroke="#2c1a10" stroke-width="1.3" fill="none" stroke-linecap="round"/><path d="M22 0L27 1" stroke="#2c1a10" stroke-width="1.8" stroke-linecap="round"/>`);
  s+=`<path d="M414 184C446 196 452 226 434 232C418 236 418 214 440 214C466 214 486 234 498 248" stroke="#fff" stroke-width="1.6" stroke-dasharray="1 7" stroke-linecap="round" fill="none"/>`;
  s+=`<path d="M0 476C120 456 210 474 300 470C400 464 470 470 540 460V960H0Z" fill="url(#suG)"/>`;
  return slim(s)+grainRect(12,.12)+ribbon(N_sun,{a:'#ffd64a',b:'#fff3c0',c:'#fff'},{a:'#d98a12',b:'#a5530e',c:'#1f7fc4'});
}
card({
  id: 'summer', art: artSummer, top: 488,
  colors: { ink: '#4a3414', title: '#7a3d08', accent: '#a5530e', muted: '#6b5220', line: 'rgba(122,61,8,.26)', head: '#ffffff', seal: '#a5530e', panel: 'rgba(255,255,255,.5)', leaf: '#ffe27a' },
  demo: { h: 'Честит първи ден<br>на лятото!', w: 'Нека лятото ви донесе топли вечери, узрели плодове и време за хората, които обичате!', l: 'Лятното слънцестоене е най-дългият ден в годината. От него нататък денят бавно започва да намалява, а в народния календар иде Еньовден.' },
});
})();
