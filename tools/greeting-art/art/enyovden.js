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
// лист с тъмна половина и жилка; сочи надясно
const leaf2=(l,w,a,b,v)=>`<path d="${leaf(l,w)}" fill="${a}"/><path d="M0 0C${P(l*.3)} ${w} ${P(l*.7)} ${w} ${l} 0Z" fill="${b}"/>${v?`<path d="M0 0H${P(l*.86)}" stroke="${v}" stroke-width=".9" fill="none"/>`:''}`;
const ringShade=(cx,cy,R,c,o)=>[34,24,14].map(w=>`<circle cx="${cx}" cy="${cy}" r="${R}" fill="none" stroke="${c}" stroke-width="${w}" opacity="${o}"/>`).join('');
// лайка / маргаритка, r≈R
function daisy(R,n=14,line='#a9b3c2',sh='#e1e7ef'){
  const ring=(L,off)=>{let d='';for(let k=0;k<n;k++){const [x,y]=pol(0,0,L,off+k*360/n);d+=`M0 0L${P(x)} ${P(y)}`;}return d;},w=R*.27,L=R-w/2;
  const ln=(d,c,q)=>`<path d="${d}" stroke="${c}" stroke-width="${P(q)}" stroke-linecap="round" fill="none"/>`,a=ring(L*.98,180/n),b=ring(L,0),t=[];for(let k=0;k<12;k++)t.push(pol(-R*.02,-R*.03,R*.06*Math.sqrt(k)*1.25,k*137.5));
  return ln(a,line,w+1.2)+ln(a,sh,w)+ln(b,line,w+.8)+ln(b,'#fff',w-.7)+`<circle r="${P(R*.32)}" cy="${P(R*.03)}" fill="#c98412"/><circle r="${P(R*.29)}" fill="#f6b92b"/>`+dots(t,P(R*.06),'#fde07a');
}
// вързана панделка: g — преливка/цвят, dk — сянка
const bow=(g,dk)=>`<path d="M-3 3C-8 18-20 32-30 50L-18 46L-12 57C-6 40 0 22 4 6Z" fill="${g}"/><path d="M3 3C8 18 20 32 30 50L18 46L12 57C6 40 0 22-4 6Z" fill="${g}"/><path d="M0 0C-20-26-54-22-54-2C-54 18-22 18 0 0Z" fill="${g}"/><path d="M0 0C20-26 54-22 54-2C54 18 22 18 0 0Z" fill="${g}"/><path d="M-6 0C-20-10-38-14-42-4C-36 6-20 6-6 0ZM6 0C20-10 38-14 42-4C36 6 20 6 6 0Z" fill="${dk}" opacity=".55"/><rect x="-8" y="-9" width="16" height="18" rx="6" fill="${g}" stroke="${dk}" stroke-width="1"/>`;
// жълт кантарион, r≈16
function hyper(a,b,ln){let s='';for(let k=0;k<5;k++)s+=`<path d="M0 0C-8-4-8-13-1-17C6-15 8-6 0 0Z" fill="${k%2?a:b}" transform="rotate(${k*72})"/>`;s=`<g stroke="${ln}" stroke-width=".6">${s}</g>`;let q='';const t=[];for(let k=0;k<12;k++){const p=pol(0,0,k%2?10:7,k*30);q+=`M0 0L${P(p[0])} ${P(p[1])}`;t.push(p);}return s+`<path d="${q}" stroke="${ln}" stroke-width=".6"/>`+dots(t,1.7,'#a4570c')+`<circle r="2.4" fill="#8aa33a"/>`;}
// бял равнец: плосък чадър, основа (0,0), нагоре
function yarrow(W,c,sh,gr){const r=rnd(77);let q=`M0 0V-26`;const A=[],B=[],C=[];for(let k=-3;k<=3;k++){const x=k*W/3.4,y=-44+k*k*1.4;q+=`M0-${24-Math.abs(k)*2}Q${P(x*.6)} ${P(y+16)} ${P(x)} ${P(y+5)}`;}
  for(let k=0;k<27;k++){const x=((k%9)/8*2-1)*W+(r()-.5)*4,y=-46+(x/W)*(x/W)*13+(Math.floor(k/9)-1)*6+(r()-.5)*3;(k%3?A:B).push([x,y]);if(k%2)C.push([x,y]);}
  return `<path d="${q}" stroke="${gr}" stroke-width="1.6" fill="none" stroke-linecap="round"/>`+dots(B,10.4,sh)+dots(A,8.8,c)+dots(C,2.8,'#e8c55a');}
// клас с дребни цветчета (мащерка, лавандула, босилек): нагоре
function spike(L,w,a,b,gr){const A=[],B=[];for(let y=L*.3,k=0;y<L;y+=4.4,k++){const q=w*(1-(y/L-.3)*.8);A.push([-q,-y],[q,-y-2]);B.push([(k%2?-1:1)*q*.35,-y-1]);}
  return `<path d="M0 0V${-L}" stroke="${gr}" stroke-width="1.8" stroke-linecap="round"/>`+dots(A,P(w*1.15),a)+dots(B,P(w*1.1),b)+dots([[0,-L-1]],P(w*.9),a);}
const N_sun=["....a.......",".a..a..a....","..abbba...c.","aaabcbaaaccc","..abbba...c.",".a..a..a....","....a......."];
// Еньовден: голям венец от билки, през който изгрява слънцето, и роса
function artEnyo(){
  let s=`<defs>${grain(18)}${lg('enA',[0,'#3d2466'],[.16,'#7a3478'],[.3,'#d45a72'],[.41,'#ff9f62'],[.47,'#ffd98a'],[.52,'#2c2148'],[1,'#1c1534'])}${rg('enB',[0,'#fffbe0'],[.55,'#ffe68a'],[1,'#ffb347'])}${rg('enC',[0,'#fff0a8',.95],[.4,'#ffd27a',.45],[1,'#ffb05a',0])}${lg('enD',[0,'#5a3f7a'],[1,'#3a2a5c'])}${lg('enE',[0,'#3a2a5c'],[1,'#241a3e'])}${lg('enH',[0,'#2b2049'],[1,'#1a1330'])}${rgAt('enF',.35,.3,.75,[0,'#fff'],[.5,'#cdeaf7'],[1,'#7fb4d8'])}${lg('enG',[0,'#e8424a'],[1,'#a3172a'])}</defs>
  <rect width="540" height="960" fill="url(#enA)"/><circle cx="270" cy="330" r="280" fill="url(#enC)"/>`;
  let ray='';for(let k=0;k<17;k++){const a=-180+k*11.25,[x,y]=pol(270,340,560,a-1.8),[u,v]=pol(270,340,560,a+1.8);ray+=`M270 340L${P(x)} ${P(y)}L${P(u)} ${P(v)}Z`;}
  s+=`<path d="${ray}" fill="#fff2c0" opacity=".16"/><circle cx="270" cy="318" r="74" fill="url(#enB)"/>`;
  s+=`<path d="M0 366C60 340 110 346 170 362C210 344 240 340 280 352C330 336 380 342 420 358C460 342 510 340 540 350V520H0Z" fill="#a85a86"/><path d="M0 392C80 366 170 372 250 384C340 366 440 372 540 386V520H0Z" fill="url(#enD)"/><path d="M0 432C110 404 220 414 300 424C390 410 470 410 540 422V560H0Z" fill="url(#enE)"/>`;
  // венецът
  const cx=270,cy=268,R=156;
  s+=`<g transform="translate(3 6)">${ringShade(cx,cy,R,'#2a1234',.13)}</g><circle cx="${cx}" cy="${cy}" r="${R}" fill="none" stroke="#3f5a2c" stroke-width="13"/><circle cx="${cx}" cy="${cy}" r="${R-3}" fill="none" stroke="#6b8a42" stroke-width="3"/>`;
  const L=[['#7fb25a','#4f8642'],['#5c9a52','#39713c'],['#a3c56a','#74994a']];
  const lv=(l,w,a,b)=>leaf2(l,w,a,b);
  for(let i=0;i<36;i++){const a=i*10,[x,y]=pol(cx,cy,R,a);s+=at(x,y,a+90+(i%2?44:30),1,lv(42+i%3*5,9,...L[i%3]))+at(x,y,a+90-(i%2?46:28),1,lv(38+i%4*4,8.5,...L[(i+1)%3]));}
  // билките — всички сочат по посока на венеца
  const on=(a,dr,tilt,k,h)=>{const [x,y]=pol(cx,cy,R+dr,a);return at(x,y,a+180+tilt,k,h);};
  const lav=()=>spike(50,5,'#8458c4','#b996ec','#5f8a42'),min=()=>spike(44,4.6,'#d86aa8','#f3a9cf','#5f8a42'),yar=()=>yarrow(21,'#fffdf4','#eadfca','#6b9a4a');
  for(let i=0;i<8;i++){const a=i*45-90;s+=on(a+8,-4,-28,1,lav())+on(a+13,6,14,.95,lav())+on(a+26,2,150,.9,min())+on(a+22,-2,-24,1.08,yar());}
  for(let i=0;i<8;i++){const a=i*45-90;s+=at(...pol(cx,cy,R+2,a),i*20,1.15,hyper('#f7c21f','#ffd84a','#b8740e'))+at(...pol(cx,cy,R+17,a+6),i*50,.8,hyper('#f7c21f','#ffd84a','#b8740e'))+at(...pol(cx,cy,R-15,a-5),i*70,.82,hyper('#f7c21f','#ffd84a','#b8740e'))+at(...pol(cx,cy,R+(i%2?6:-5),a+33),i*30,.78,daisy(24));}
  // червеният конец
  let rd='';for(let i=0;i<8;i++){const a=i*45-90+17;for(const d of [0,2.6]){const [x,y]=pol(cx,cy,R-13,a+d),[u,v]=pol(cx,cy,R+13,a+d+4);rd+=`M${P(x)} ${P(y)}L${P(u)} ${P(v)}`;}}
  s+=`<path d="${rd}" stroke="#d8323c" stroke-width="2.6" stroke-linecap="round"/>`+at(270,cy+R+2,0,.78,bow('url(#enG)','#6b0c1c'));
  // треви и роса
  const r=rnd(41);let g1='',g2='';const dw=[];for(let i=0;i<70;i++){const x=i*7.9+r()*5-4,h=26+r()*40*(Math.abs(x-270)/270*.8+.35),b=(r()-.5)*30;const p=`M${P(x-2)} 484Q${P(x+b*.3)} ${P(484-h*.6)} ${P(x+b)} ${P(484-h)}Q${P(x+b*.3+3)} ${P(484-h*.5)} ${P(x+3)} 484Z`;i%2?g1+=p:g2+=p;if(i%5===2)dw.push([x+b*.62,484-h*.74,2.8+r()*2.4]);}
  s+=`<path d="${g1}" fill="#4f7a4a"/><path d="${g2}" fill="#2f5a40"/>`;
  dw.forEach(([x,y,q])=>s+=`<circle cx="${P(x)}" cy="${P(y)}" r="${P(q)}" fill="url(#enF)"/>`);
  s+=`<path d="M0 478C120 466 240 474 330 472C420 470 480 476 540 470V960H0Z" fill="url(#enH)"/>`;
  dw.filter((_,i)=>i%4===1).forEach(([x,y])=>s+=sparkle(P(x),P(y-1),9,'#fff',.85));
  s+=sparkle(60,110,6,'#ffe9b0',.7)+sparkle(486,96,7,'#ffe9b0',.7)+sparkle(40,214,4,'#fff',.6)+sparkle(506,204,4,'#fff',.6);
  return slim(s)+grainRect(18)+ribbon(N_sun,{a:'#ffd06a',b:'#ff7f6a',c:'#b996ec'});
}
card({
  id: 'enyovden', art: artEnyo, top: 492,
  colors: { ink: '#f3ecfa', title: '#fff6dc', accent: '#ffcf6a', muted: '#d3c8e6', line: 'rgba(255,207,106,.38)', head: '#ffe9b0', seal: '#ffcf6a', panel: 'rgba(255,255,255,.05)', leaf: '#2c2148' },
  demo: { h: 'Честит Еньовден!', to: 'За Биляна и Енчо', w: 'Нека слънцето на Еньовден ви огрее с радост, а билките му ви дарят здраве за цяла година!', l: 'Преди изгрев жените берат билки и вият от тях голям венец. През него всички се провират за здраве, а после чакат слънцето да „заиграе“.' },
});
})();
