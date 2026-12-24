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
// овощен цвят, r≈21
function blossom(g,ln='#efb9c4',st='#e38a9c'){
  let s='';for(let k=0;k<5;k++)s+=`<path d="M0-2C-10-6-12-19-4.5-21C-2-21.5-1-20 0-19C1-20 2-21.5 4.5-21C12-19 10-6 0-2Z" fill="${g}" transform="rotate(${k*72})"/>`;
  s=`<g stroke="${ln}" stroke-width=".7">${s}</g>`;let q='';const t=[];for(let k=0;k<10;k++){const [x,y]=pol(0,0,k%2?10.5:7.5,k*36+6);q+=`M0 0L${P(x)} ${P(y)}`;t.push([x,y]);}
  return s+`<path d="${q}" stroke="${st}" stroke-width=".8"/>`+dots(t,2.5,'#f2b02f')+`<circle r="2.6" fill="#b8c95a"/>`;
}
// лист от здравец (длановиден, назъбен); дръжката излиза надолу
function geraniumLeaf(R,a,b,v){
  const tips=[0,46,-46,92,-92,138,-138],pt=(r,t)=>pol(0,0,r,t-90);let o=[];
  const L=[-138,-92,-46,0,46,92,138],len=t=>R*(1-Math.abs(t)/138*.22);
  let d='';L.forEach((t,i)=>{const q=len(t),p=[[.42,-22],[.82,-15],[.8,-7],[1,0],[.8,7],[.82,15],[.42,22]];p.forEach(([k,u],j)=>{const [x,y]=pt(q*k,t+u);d+=(d?'L':'M')+P(x)+' '+P(y);});});d+=`L0 ${P(R*.1)}Z`;
  let r='';[0,46,92,138].forEach((t,i)=>{const q=len(t),p=i?[[.42,-22],[.82,-15],[.8,-7],[1,0],[.8,7],[.82,15],[.42,22]]:[[1,0],[.8,7],[.82,15],[.42,22]];p.forEach(([k,u])=>{const [x,y]=pt(q*k,t+u);r+=(r?'L':'M')+P(x)+' '+P(y);});});r+=`L0 ${P(R*.1)}Z`;
  let ve='';L.forEach(t=>{const [x,y]=pt(len(t)*.86,t);ve+=`M0 0L${P(x)} ${P(y)}`;});
  return `<path d="M0 0V${P(R*1.2)}" stroke="${b}" stroke-width="2.4" stroke-linecap="round"/><path d="${d}" fill="${a}" stroke="${a}" stroke-width="2" stroke-linejoin="round"/><path d="${r}" fill="${b}" opacity=".5"/><path d="${ve}" stroke="${v}" stroke-width="1" stroke-opacity=".75" fill="none"/>`;
}
// цвят на здравец, r≈15
function geranium(a,b,ln){
  let s='';for(let k=0;k<5;k++)s+=`<path d="M0 0C-9-5-9-15-2.5-15.5C-1-15.5 1-15.5 2.5-15.5C9-15 9-5 0 0Z" fill="${k%2?a:b}" transform="rotate(${k*72})"/>`;
  s=`<g stroke="${ln}" stroke-width=".6">${s}</g>`;let v='';for(let k=0;k<5;k++){for(const u of [-8,8]){const [x,y]=pol(0,0,4,k*72-90),[p,q]=pol(0,0,11,k*72-90+u);v+=`M${P(x)} ${P(y)}L${P(p)} ${P(q)}`;}}
  const t=[];for(let k=0;k<6;k++)t.push(pol(0,0,5.5,k*60+20));
  return s+`<path d="${v}" stroke="${ln}" stroke-width=".7" fill="none"/>`+dots(t,2,'#fff0c4')+`<circle r="2" fill="${ln}"/>`;
}
const N_fern=["a..a..b..a..a..","aa.aa.b.aa.aa.c",".aa.aabaa.aa.cc","..aa.aba.aa...c",".aa.aabaa.aa...","aa.aa.b.aa.aa..","a..a..b..a..a.."];
// Гергьовден: менче с първото мляко, зелен венец и обреден хляб „кошара“
function artGerg(){
  let s=`<defs>${grain(17)}${rgAt('geA',.5,.27,.8,[0,'#7cc04c'],[.2,'#3a8a3c'],[.32,'#226c33'],[1,'#0d3d22'])}${rg('geB',[0,'#fffad0',.75],[1,'#fffad0',0])}${lg('geC',[0,'#f0a268'],[.45,'#c96a35'],[1,'#7d3516'])}${lg('geD',[0,'#ffd0a4'],[1,'#c0673a'])}${rg('geE',[0,'#fff'],[1,'#eef0ea'])}${rg('geF',[0,'#f2c06a'],[.7,'#d9923a'],[1,'#a86222'])}${rgAt('geG',.4,.35,.75,[0,'#ffe3a8'],[1,'#d99a48'])}${rgAt('geH',.5,1,1,[0,'#ffd3dd'],[.6,'#fff'],[1,'#fff'])}</defs>
  <rect width="540" height="960" fill="url(#geA)"/>`;
  let ray='';for(let k=0;k<20;k++){const a=k*18,[x,y]=pol(270,250,520,a-3.5),[u,v]=pol(270,250,520,a+3.5);ray+=`M270 250L${P(x)} ${P(y)}L${P(u)} ${P(v)}Z`;}
  s+=`<path d="${ray}" fill="#fff" opacity=".07"/><circle cx="270" cy="236" r="230" fill="url(#geB)"/>`;
  // венецът от букова шума
  const cx=270,cy=248,R=160;
  s+=`<g transform="translate(4 7)">${ringShade(cx,cy,R,'#0c3a1c',.14)}</g><circle cx="${cx}" cy="${cy}" r="${R}" fill="none" stroke="#5b4326" stroke-width="6"/>`;
  const beech=(l,w,a,b,v)=>{let q='';for(let i=1;i<4;i++)q+=`M${P(l*(i*.22+.12))} ${P(-w*.6)}L${P(l*i*.22)} 0L${P(l*(i*.22+.12))} ${P(w*.6)}`;return leaf2(l,w,a,b)+`<path d="M0 0H${P(l*.9)}${q}" stroke="${v}" stroke-width=".8" fill="none"/>`;};
  const G=[['#a9dd62','#7fbc45','#e8f8bd'],['#7cc04c','#549a38','#cfeea0'],['#5fa842','#3d8433','#b9e08e']];
  for(let i=0;i<32;i++){const a=i*360/32,[x,y]=pol(cx,cy,R,a);s+=at(x,y,a+90+34,1,beech(47,14.5,...G[i%3]))+at(x,y,a+90-36,1,beech(43,13.5,...G[(i+1)%3]));}
  // менчето
  s+=at(270,290,0,1.24,`<path d="M-58-50C-66-132 66-132 58-50" stroke="#5a2a14" stroke-width="6.5" fill="none"/><path d="M-58-50C-66-130 66-130 58-50" stroke="#d98a58" stroke-width="2.6" fill="none"/>
   <path d="M-64-50C-60-40-54-36-52-28C-70-14-76 16-64 40C-56 56-42 62-34 64H34C42 62 56 56 64 40C76 16 70-14 52-28C54-36 60-40 64-50Z" fill="url(#geC)"/><path d="M30 64H34C42 62 56 56 64 40C76 16 70-14 52-28C54-36 60-40 64-50L40-44C36-36 34-32 34-26C52-10 54 30 30 64Z" fill="#5a2210" opacity=".35"/><path d="M-52-8C-60 8-58 28-50 40" stroke="#ffe0c0" stroke-width="7" stroke-opacity=".7" stroke-linecap="round" fill="none"/><path d="M-66 34C-40 46 40 46 66 34M-70 22C-40 34 40 34 70 22" stroke="#7d3516" stroke-width="1.6" fill="none"/>
   <ellipse cy="-50" rx="64" ry="17" fill="url(#geD)"/><ellipse cy="-49" rx="55" ry="12.5" fill="#7d3516"/><ellipse cy="-46" rx="52" ry="10" fill="url(#geE)"/><path d="M-34-46C-16-41 14-41 34-47" stroke="#d5dbd2" stroke-width="1.8" fill="none" stroke-linecap="round"/><circle cx="-60" cy="-50" r="5" fill="#7d3516"/><circle cx="60" cy="-50" r="5" fill="#7d3516"/>`);
  // стрък здравец в млякото и китка около гърлото
  s+=at(294,184,16,1.05,geraniumLeaf(24,'#3f9a4a','#1f6e38','#b9e6a0'))+at(256,178,-16,.92,geraniumLeaf(24,'#58b058','#2f8344','#cdf0b0'))+at(275,166,0,1.15,geranium('#ea5a90','#d43f7a','#8c1746'));
  let nk='';for(let i=0;i<13;i++){const x=-66+i*11,y=8-Math.pow(x/66,2)*8;nk+=at(270+x,253+y,i%2?50:-230,1,leaf2(20,5.5,i%2?'#8fd05a':'#6ab548','#478f38'));}
  s+=nk;[[-52,0],[-34,4],[-16,7],[2,8],[20,7],[38,4],[55,0]].forEach(([x,y],i)=>s+=at(270+x*1.1,255+y,i*30,i%2?.72:.62,i%2?geranium('#e0457e','#cf2f6b','#8c1746'):blossom('url(#geH)')));
  // цветя по венеца
  [[-150,0],[-122,1],[-90,2],[-58,1],[-30,0],[-176,2],[-4,2],[158,1],[22,1],[134,0],[46,0]].forEach(([a,f],i)=>{const [x,y]=pol(cx,cy,R,a);
    if(f===0)s+=at(x,y,i*30,1.05,blossom('url(#geH)'))+at(...pol(cx,cy,R+12,a+9),i*50,.72,blossom('url(#geH)'))+at(...pol(cx,cy,R-10,a-8),i*70,.66,blossom('url(#geH)'));
    else if(f===1)s+=at(x,y,0,1.25,geranium('#f0588e','#dc3a74','#8c1746'))+at(...pol(cx,cy,R-8,a+8),20,.9,geranium('#f0588e','#dc3a74','#8c1746'));
    else s+=at(x,y,0,.95,daisy(22));});
  // хлябът „кошара“
  s+=at(270,404,0,1,`<ellipse cx="3" cy="16" rx="140" ry="52" fill="#0c3a1c" opacity=".35"/><path d="M-134 0C-134 34-74 60 0 60C74 60 134 34 134 0Z" fill="#8f4f1a"/><ellipse rx="134" ry="48" fill="url(#geF)"/>`);
  let br='';for(let k=0;k<30;k++){const a=k*12,[x,y]=[270+118*Math.cos(a*D),402+40*Math.sin(a*D)];br+=`<ellipse cx="${P(x)}" cy="${P(y)}" rx="14" ry="6.5" fill="url(#geG)" stroke="#9a5a20" stroke-width=".9" transform="rotate(${P(Math.atan2(40*Math.cos(a*D),-118*Math.sin(a*D))/D+24)} ${P(x)} ${P(y)})"/>`;}
  const sheep=(x,y,k)=>at(x,y,0,k,`<ellipse cy="1" rx="13" ry="9" fill="url(#geG)" stroke="#9a5a20" stroke-width="1"/><path d="M-8-2a3 3 0 1 1 5 0M-1-3a3 3 0 1 1 5 0M-5 4a3 3 0 1 1 5 0M3 3a3 3 0 1 1 5 0" stroke="#9a5a20" stroke-width="1.1" fill="none"/><ellipse cx="-14" cy="-3" rx="5" ry="4" fill="#f7cd85" stroke="#9a5a20" stroke-width=".9"/><path d="M-6 9V12M5 9V12" stroke="#9a5a20" stroke-width="2.4" stroke-linecap="round"/>`);
  s+=br+sheep(212,388,.95)+sheep(252,380,.85)+sheep(206,410,1.05)+sheep(246,420,1.1)+sheep(346,424,.95)+`<path d="M286 428C296 408 302 392 306 380C310 366 330 366 328 380C326 388 316 386 318 380" stroke="#9a5a20" stroke-width="7.5" fill="none" stroke-linecap="round"/><path d="M286 427C296 407 302 391 306 379C310 366 329 366 328 379C326 387 317 386 318 380" stroke="#ffe0a0" stroke-width="4.6" fill="none" stroke-linecap="round"/>`+sheep(364,402,.9);
  return slim(s)+grainRect(17)+ribbon(N_fern,{a:'#fff3c4',b:'#ff8a6a',c:'#ffd24a'});
}
card({
  id: 'gergyovden', art: artGerg, top: 490,
  colors: { ink: '#f0f8e2', title: '#fffce6', accent: '#ffdf7a', muted: '#d6ebc6', line: 'rgba(255,223,122,.4)', head: '#fff6cc', seal: '#ffdf7a', panel: 'rgba(0,30,12,.2)', leaf: '#124a2a' },
  demo: { h: 'Честит Гергьовден!', to: 'За Гергана и Георги', w: 'Да ви е зелено и берекетно като нивите на Гергьовден, а здравето — чисто като утринната роса!', l: 'Рано сутринта къщите се кичат със зеленина, а съдът за първото мляко — с венец. Домакинята меси обреден хляб с кошара и стадо от тесто.' },
});
})();
