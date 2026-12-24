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
// овощен цвят, r≈21
function blossom(g,ln='#efb9c4',st='#e38a9c'){
  let s='';for(let k=0;k<5;k++)s+=`<path d="M0-2C-10-6-12-19-4.5-21C-2-21.5-1-20 0-19C1-20 2-21.5 4.5-21C12-19 10-6 0-2Z" fill="${g}" transform="rotate(${k*72})"/>`;
  s=`<g stroke="${ln}" stroke-width=".7">${s}</g>`;let q='';const t=[];for(let k=0;k<10;k++){const [x,y]=pol(0,0,k%2?10.5:7.5,k*36+6);q+=`M0 0L${P(x)} ${P(y)}`;t.push([x,y]);}
  return s+`<path d="${q}" stroke="${st}" stroke-width=".8"/>`+dots(t,2.5,'#f2b02f')+`<circle r="2.6" fill="#b8c95a"/>`;
}
const N_tulip=["a.a.a.....",".aaa......","..a...b.b.","b.a.b..b..",".bab...c..","..b...ccc.","..b....c.."];
// Първа пролет: щъркелът се е върнал в гнездото над селото
function artSpring(){
  let s=`<defs>${grain(11)}${lg('spA',[0,'#8fd0da'],[.42,'#d3ecdf'],[1,'#f3f6dc'])}${rg('spB',[0,'#fff6d8'],[.75,'#ffdf9d'],[1,'#ffc98a'])}${rg('spC',[0,'#fff4cf',.95],[.5,'#ffe9b4',.45],[1,'#ffe9b4',0])}${lg('spD',[0,'#ffffff'],[.65,'#f7f5ef'],[1,'#d3d6d4'])}${lg('spE',[0,'#3c4048'],[1,'#14161b'])}${lg('spF',[0,'#f2703f'],[1,'#c93c22'])}${lg('spG',[0,'#a5764a'],[1,'#6a4527'])}${lg('spH',[0,'#d0603f'],[1,'#a23f2a'])}${lg('spI',[0,'#a9cf7d'],[1,'#7fb267'])}${lg('spJ',[0,'#e6f1c3'],[1,'#eef5d8'])}${lg('spK',[0,'#fdf8ee'],[1,'#d9ccb6'])}${rgAt('spL',.5,1,1,[0,'#ffd0dc'],[.6,'#fff'],[1,'#fff'])}</defs>
  <rect width="540" height="960" fill="url(#spA)"/><circle cx="270" cy="236" r="250" fill="url(#spC)"/><circle cx="270" cy="236" r="134" fill="url(#spB)"/>`;
  // облаци
  const cloud=(x,y,k,o)=>at(x,y,0,k,`<path d="M-58 14C-72 14-72-4-56-5C-52-20-32-22-25-11C-17-27 12-26 15-8C28-17 46-9 43 3C58 2 60 14 48 14Z" fill="#fff" opacity="${o}"/>`);
  s+=cloud(62,196,.95,.85)+cloud(470,206,.85,.8)+cloud(440,112,.5,.6);
  // хълмове
  s+=`<path d="M0 372C70 336 130 350 196 372C270 340 330 346 392 366C450 334 500 338 540 352V520H0Z" fill="#a9d3b0"/><path d="M0 412C90 372 170 392 250 410C340 380 440 384 540 402V520H0Z" fill="url(#spI)"/>`;
  // цъфнали дръвчета
  const tree=(x,y,k)=>{const r=rnd(Math.round(x*7+3)),A=[],B=[],C=[];for(let i=0;i<34;i++){const q=Math.sqrt(r())*26,t=r()*360,[u,v]=pol(0,-46,q,t);(i%3?A:B).push([u,v*1]);if(i%2)C.push([u+2,v-2]);}
    return at(x,y,0,k,`<path d="M0 0V-34M0-20L-11-36M0-24L10-40" stroke="#6b4a36" stroke-width="4.5" stroke-linecap="round" fill="none"/><circle cy="-45" r="27" fill="#eea9ba"/>${dots(A,15,'#f8cdd8')}${dots(B,12,'#fff')}${dots(C,4,'#fff')}`);};
  s+=tree(52,424,1)+tree(118,414,.72)+tree(486,416,1.05)+tree(420,408,.7);
  // къщата с комина
  s+=`<rect x="168" y="440" width="204" height="60" fill="url(#spK)"/><rect x="236" y="378" width="68" height="62" fill="url(#spK)"/><rect x="280" y="378" width="24" height="62" fill="#c9b99e" opacity=".55"/><rect x="226" y="372" width="88" height="10" rx="2" fill="#b9a488"/>
  <path d="M178 412H362L402 462H138Z" fill="url(#spH)"/>`;
  let t='';for(let j=0;j<4;j++){const y=424+j*12,x0=178-(y-412)*.8,x1=362+(y-412)*.8,n=16;for(let i=0;i<n;i++){const w=(x1-x0)/n;t+=`M${P(x0+i*w)} ${y-3}q${P(w/2)} 7 ${P(w)} 0`;}}
  s+=`<path d="${t}" stroke="#7f2e1e" stroke-width="1.6" stroke-opacity=".6" fill="none"/><path d="M178 412H362" stroke="#e58a63" stroke-width="5" stroke-linecap="round"/>`;
  // гнездото
  const r=rnd(5);let n1='',n2='',n3='';for(let i=0;i<74;i++){const x=(r()*2-1)*88,y=r()*30,L=24+r()*28,a=(r()-.5)*.7,seg=`M${P(270+x-L*.6)} ${P(346+y-(1-Math.abs(x)/110)*0-L*.6*a)}L${P(270+x+L*.6)} ${P(346+y+L*.6*a)}`;i%3?(i%3>1?n1+=seg:n2+=seg):n3+=seg;}
  s+=`<path d="M158 344C180 336 360 336 382 344C378 364 344 378 270 379C196 378 162 364 158 344Z" fill="#5f3f26"/>`;
  // щъркелът
  s+=at(272,348,0,1,`<path d="M4-78L6-40L2-2M20-76L26-40L24-2" stroke="#b93420" stroke-width="5.5" stroke-linecap="round" stroke-linejoin="round" fill="none"/><path d="M5-42L7-38M25-42L27-38" stroke="#e8674a" stroke-width="6" stroke-linecap="round"/>
   <path d="M52-108C74-98 92-82 104-60C86-62 66-68 46-80Z" fill="url(#spE)"/>
   <path d="M-44-228C-30-234-20-224-23-210C-27-190-18-172 2-160C36-154 70-132 84-100C66-80 36-70 10-72C-18-74-36-92-40-118C-43-140-44-158-49-184C-56-198-60-220-44-228Z" fill="url(#spD)" stroke="#c9ccca" stroke-width=".8"/>
   <path d="M-36-140C-32-120-22-104-8-94M-28-150C-24-132-14-116 0-106M-36-122C-32-106-24-96-14-88" stroke="#c3c8c8" stroke-width="1.6" fill="none" stroke-linecap="round"/>
   <path d="M4-144C34-150 66-130 82-102C94-88 102-74 108-58C86-62 62-70 44-82C22-90 4-112 4-144Z" fill="url(#spE)"/><path d="M4-144C34-150 64-132 80-104C62-98 40-100 26-108C12-116 4-128 4-144Z" fill="#fff"/><path d="M14-134C32-134 50-126 64-112M22-122C36-120 48-116 58-108" stroke="#c9cdcd" stroke-width="1.6" fill="none" stroke-linecap="round"/><path d="M50-92C68-84 84-74 98-64M42-96C58-84 76-74 92-68" stroke="#6b717c" stroke-width="1.2" fill="none"/>
   <path d="M-52-220C-84-212-112-202-136-190C-112-194-82-200-50-206Z" fill="url(#spF)"/><path d="M-136-190C-112-198-82-206-52-212" stroke="#8f2a18" stroke-width="1" fill="none"/>
   <path d="M-52-218C-46-222-38-220-37-216C-40-211-48-211-52-214Z" fill="#22252b"/><circle cx="-43" cy="-216.5" r="1" fill="#fff"/>`);
  s+=`<path d="${n2}" stroke="#7a5232" stroke-width="4" stroke-linecap="round"/><path d="${n1}" stroke="#9a6c42" stroke-width="3.2" stroke-linecap="round"/><path d="${n3}" stroke="#c99b64" stroke-width="2.2" stroke-linecap="round"/>`;
  // летящ щъркел в далечината
  s+=at(430,162,-6,.62,`<path d="M-8 0C-28-24-60-34-92-30C-70-20-44-6-22 8Z" fill="#fff"/><path d="M-92-30C-70-20-44-6-22 8L-14 6C-40-14-64-26-92-30Z" fill="#23262d"/><path d="M6 0C26-24 58-36 92-34C70-22 44-6 22 8Z" fill="#fff"/><path d="M92-34C70-22 44-6 22 8L12 7C38-14 64-28 92-34Z" fill="#23262d"/><path d="M-46 8C-34 2-14-4 4-3C18-2 28 4 34 10C20 14-4 14-20 11C-30 10-40 10-46 8Z" fill="#fff"/><path d="M-46 8L-72 12L-46 11Z" fill="#d6492b"/><path d="M32 10L64 14" stroke="#c23f26" stroke-width="3" stroke-linecap="round"/>`);
  // цъфнала клонка отпред
  s+=`<path d="M-10 288C30 280 60 262 92 222M44 268C64 276 84 274 100 266" stroke="#6b4a36" stroke-width="6" stroke-linecap="round" fill="none"/>`+[[92,222,.95,0],[66,252,1.1,20],[100,268,.85,40],[26,284,1.2,10],[36,256,.8,30]].map(([x,y,k,a])=>at(x,y,a,k,blossom('url(#spL)'))).join('');
  s+=`<path d="M0 470C110 446 200 452 290 462C390 472 470 456 540 450V960H0Z" fill="url(#spJ)"/>`;
  let g='';const q=rnd(9);for(let i=0;i<60;i++){const x=q()*540,y=468-6*Math.sin(x/90);g+=`M${P(x)} ${P(y)}q${P((q()-.5)*6)} -8 ${P((q()-.5)*12)} ${P(-10-q()*9)}`;}
  s+=`<path d="${g}" stroke="#8fbe62" stroke-width="2.2" stroke-linecap="round" fill="none"/>`;
  return slim(s)+grainRect(11,.12)+ribbon(N_tulip,{a:'#c23b52',b:'#3f8a54',c:'#e08a2a'});
}
card({
  id: 'spring', art: artSpring, top: 488,
  colors: { ink: '#2f4a3c', title: '#1f5a48', accent: '#b8402c', muted: '#4d6555', line: 'rgba(31,90,72,.24)', head: '#1f5a58', seal: '#1f5a48', panel: 'rgba(255,255,255,.55)', leaf: '#ffe2a0' },
  demo: { h: 'Честита<br>първа пролет!', to: 'За цялото семейство', w: 'Щъркелите се връщат, дърветата цъфтят. Нека и у вас влязат светлина, топлина и нови сили!', l: 'Белият щъркел е сред най-обичаните вестители на пролетта: щом хората видят първия, свалят мартениците си и ги връзват на цъфнало дърво.' },
});
})();
