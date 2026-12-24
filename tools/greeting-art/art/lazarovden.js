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
const petal=(w,h)=>`M0 0C${-w} ${P(-h*.2)} ${P(-w*1.1)} ${-h} 0 ${-h}C${P(w*1.1)} ${-h} ${w} ${P(-h*.2)} 0 0Z`;
// роза с r≈30: g1…g3 — преливки отвън навътре, ln — линия между листчетата
function rose(g1,g2,g3,ln,core){
  let s='';const ring=(n,w,h,g,off)=>{for(let k=0;k<n;k++)s+=`<path d="${petal(w,h)}" fill="${g}" transform="rotate(${P(off+k*360/n)})"/>`;};
  ring(5,20,31,g1,8);ring(5,16,24,g2,44);ring(4,12,17,g3,20);
  return `<g stroke="${ln}" stroke-width=".8" stroke-opacity=".55">${s}</g>`+`<circle r="8.5" fill="${core}"/><path d="M-8 1C-8-9 7-10 8 0C8 8-4 9-5 2C-5-4 4-5 4 0C4 3-1 4-1 1" fill="none" stroke="${ln}" stroke-width="1.5" stroke-linecap="round"/><path d="M-14 4C-13 14 2 18 10 11M14-4C13-13 2-17-7-13" fill="none" stroke="${ln}" stroke-width="1.2" stroke-opacity=".7" stroke-linecap="round"/>`;
}
// метличина, r≈27
function cornflower(a,b,c){
  const f='M0 0L-3.5-12C-6-17-8-20-9.5-24L-4.6-20.5L-2.6-27L0-21.5L2.6-27L4.6-20.5L9.5-24C8-20 6-17 3.5-12Z';
  let s='';for(let k=0;k<9;k++)s+=`<path d="${f}" fill="${k%2?a:b}" transform="rotate(${k*40})"/>`;
  let q='';for(let k=0;k<14;k++){const [x,y]=pol(0,0,k%2?10.5:7.5,k*25.7);q+=`M0 0L${P(x)} ${P(y)}`;}
  const t=[];for(let k=0;k<14;k++)t.push(pol(0,0,k%2?10.5:7.5,k*25.7));
  return s+`<circle r="7" fill="${c}"/><path d="${q}" stroke="${c}" stroke-width="1.8" stroke-linecap="round"/>`+dots(t,2.2,'#f3d9ff',.9);
}
// лайка / маргаритка, r≈R
function daisy(R,n=14,line='#a9b3c2',sh='#e1e7ef'){
  const ring=(L,off)=>{let d='';for(let k=0;k<n;k++){const [x,y]=pol(0,0,L,off+k*360/n);d+=`M0 0L${P(x)} ${P(y)}`;}return d;},w=R*.27,L=R-w/2;
  const ln=(d,c,q)=>`<path d="${d}" stroke="${c}" stroke-width="${P(q)}" stroke-linecap="round" fill="none"/>`,a=ring(L*.98,180/n),b=ring(L,0),t=[];for(let k=0;k<12;k++)t.push(pol(-R*.02,-R*.03,R*.06*Math.sqrt(k)*1.25,k*137.5));
  return ln(a,line,w+1.2)+ln(a,sh,w)+ln(b,line,w+.8)+ln(b,'#fff',w-.7)+`<circle r="${P(R*.32)}" cy="${P(R*.03)}" fill="#c98412"/><circle r="${P(R*.29)}" fill="#f6b92b"/>`+dots(t,P(R*.06),'#fde07a');
}
// цвят на здравец, r≈15
function geranium(a,b,ln){
  let s='';for(let k=0;k<5;k++)s+=`<path d="M0 0C-9-5-9-15-2.5-15.5C-1-15.5 1-15.5 2.5-15.5C9-15 9-5 0 0Z" fill="${k%2?a:b}" transform="rotate(${k*72})"/>`;
  s=`<g stroke="${ln}" stroke-width=".6">${s}</g>`;let v='';for(let k=0;k<5;k++){for(const u of [-8,8]){const [x,y]=pol(0,0,4,k*72-90),[p,q]=pol(0,0,11,k*72-90+u);v+=`M${P(x)} ${P(y)}L${P(p)} ${P(q)}`;}}
  const t=[];for(let k=0;k<6;k++)t.push(pol(0,0,5.5,k*60+20));
  return s+`<path d="${v}" stroke="${ln}" stroke-width=".7" fill="none"/>`+dots(t,2,'#fff0c4')+`<circle r="2" fill="${ln}"/>`;
}
const tulip=(a,b,c)=>`<path d="M-13-2C-18-18-14-34-10-40C-5-36-2-32 0-28C2-32 5-36 10-40C14-34 18-18 13-2C9 5-9 5-13-2Z" fill="${b}"/><path d="M0 4C-12 2-16-16-10-40C-3-32 0-20 0 4Z" fill="${a}"/><path d="M0 4C12 2 16-16 10-40C3-32 0-20 0 4Z" fill="${a}"/><path d="M0 4C-9-4-9-26 0-38C9-26 9-4 0 4Z" fill="${c}"/>`;
function daffodil(a,b,c){let s='';for(let k=0;k<6;k++)s+=`<path d="${petal(9,25)}" fill="${k%2?a:'#fff4c0'}" stroke="${b}" stroke-width=".7" transform="rotate(${k*60})"/>`;let w='';for(let k=0;k<12;k++){const [x,y]=pol(0,0,k%2?9.2:11,k*30);w+=(k?'L':'M')+P(x)+' '+P(y);}
  return s+`<path d="${w}Z" fill="${c}" stroke="${b}" stroke-width="1" stroke-linejoin="round"/><circle r="6" fill="#c9660f" opacity=".7"/>`+dots([[0,-2.5],[2.4,1],[-2.4,1]],2.4,'#ffe58a');}
const N_rosette=["..aa.aa.....",".a.aaa.a....","aa.aba.aa.b.",".aabbbaa.bbb","aa.aba.aa.b.",".a.aaa.a....","..aa.aa....."];
// Лазаровден: кошничката с яйца и венецът на лазарките
function artLazar(){
  let s=`<defs>${grain(16)}${rgAt('laA',.5,.28,.85,[0,'#2f9c9a'],[.3,'#11666c'],[1,'#083d45'])}${rg('laB',[0,'#fff0b8',.5],[1,'#fff0b8',0])}${lg('laC',[0,'#dba65c'],[1,'#9a622a'])}${lg('laD',[0,'#f4cd8a'],[1,'#c98f48'])}${rgAt('laE',.38,.32,.75,[0,'#fff'],[.6,'#f7ead6'],[1,'#d9c0a0'])}${rgAt('laF',.38,.32,.75,[0,'#f7cfa4'],[.6,'#dc9c66'],[1,'#a86a3c'])}${lg('laG',[0,'#fffdf8'],[1,'#eadfce'])}${rgAt('laH',.5,1,1,[0,'#8f1412'],[.5,'#d3261d'],[1,'#f0523a'])}</defs>
  <rect width="540" height="960" fill="url(#laA)"/><circle cx="270" cy="250" r="240" fill="url(#laB)"/>`;
  s+=`<ellipse cx="270" cy="450" rx="212" ry="20" fill="#06343a" opacity=".4"/><ellipse cx="270" cy="448" rx="170" ry="13" fill="#06343a" opacity=".4"/>`;
  // дръжката
  const hp='M134 318C126 170 178 92 270 92C362 92 414 170 406 318';
  s+=`<path d="${hp}" stroke="#7a4a1e" stroke-width="20" fill="none"/><path d="${hp}" stroke="url(#laD)" stroke-width="15" fill="none"/>`;
  let tw='';for(let i=0;i<=44;i++){const t=i/44,[x,y]=t<.5?((u)=>[(1-u)**3*134+3*(1-u)**2*u*126+3*(1-u)*u*u*178+u**3*270,(1-u)**3*318+3*(1-u)**2*u*170+3*(1-u)*u*u*92+u**3*92])(t*2):((u)=>[(1-u)**3*270+3*(1-u)**2*u*362+3*(1-u)*u*u*414+u**3*406,(1-u)**3*92+3*(1-u)**2*u*92+3*(1-u)*u*u*170+u**3*318])(t*2-1);const a=Math.atan2(y-300,x-270)/D+38,[p,q]=pol(x,y,9,a),[m,n]=pol(x,y,-9,a);tw+=`M${P(m)} ${P(n)}L${P(p)} ${P(q)}`;}
  s+=`<path d="${tw}" stroke="#8f5a26" stroke-width="2.4" stroke-opacity=".8"/>`;
  // върбови клонки зад яйцата
  const tg=(x,y,a,L)=>{let o=`<path d="M0 0V${-L}" stroke="#8a5a2c" stroke-width="3" stroke-linecap="round"/>`;for(let i=2;i<=8;i++){const yy=-L*i/8;o+=`<g transform="translate(0 ${P(yy)}) rotate(${i===8?-90:i%2?-52:-128})">${leaf2(30-i,5,i%2?'#a6d468':'#8cc455','#5f9a3c')}</g>`;}return at(x,y,a,1,o);};
  s+=tg(206,316,-24,138)+tg(236,310,-9,158)+tg(304,310,9,158)+tg(334,316,24,138)+tg(270,306,0,140);
  s+=at(172,252,-26,1.15,tulip('#f3b32a','#c9791a','#ffd76a'))+at(368,252,26,1.15,tulip('#e5486a','#a81f44','#ff8aa4'));
  s+=`<path d="M178 262L196 320M362 262L344 320" stroke="#5f9a3c" stroke-width="4"/>`;
  // яйцата
  const eg=(x,y,a,g,k=1)=>at(x,y,a,k,`<path d="${egg(27,34)}" fill="url(#la${g})" stroke="#8a6238" stroke-width=".8" stroke-opacity=".45"/><ellipse cx="-9" cy="-13" rx="5" ry="9" fill="#fff" opacity=".65" transform="rotate(24 -9 -13)"/>`);
  s+=eg(214,286,-14,'F')+eg(268,276,4,'E',1.05)+eg(322,286,16,'E')+eg(174,306,-30,'E')+eg(366,306,30,'F')+eg(242,302,-8,'E')+eg(298,302,12,'F');
  // кошницата
  s+=`<path d="M128 316C132 392 154 446 176 452H364C386 446 408 392 412 316Z" fill="#7a4a1e"/>`;
  s+=`<clipPath id="laW"><path d="M130 316C134 392 156 444 177 450H363C384 444 406 392 410 316Z"/></clipPath><g clip-path="url(#laW)">`;
  for(let j=0;j<7;j++){const y=333+j*18.5,w=25,n=13;for(let i=0;i<n;i++){const x=270-n*w/2+i*w+(j%2?w*.5:0);if(Math.abs(x+w/2-270)>150-j*6)continue;s+=`<path d="M${P(x+.8)} ${P(y-7)}C${P(x+w*.25)} ${P(y-11)} ${P(x+w*.75)} ${P(y-11)} ${P(x+w-.8)} ${P(y-7)}V${P(y+6)}C${P(x+w*.75)} ${P(y+9)} ${P(x+w*.25)} ${P(y+9)} ${P(x+.8)} ${P(y+6)}Z" fill="url(#la${(i+j)%2?'C':'D'})"/>`;}}
  s+=`<path d="M128 316C132 392 154 446 176 452H204C176 430 164 380 162 316Z" fill="#4a2a0e" opacity=".28"/><path d="M412 316C408 392 386 446 364 452H336C364 430 376 380 378 316Z" fill="#4a2a0e" opacity=".34"/></g>`;
  // кърпата с шевица
  s+=`<path d="M150 312C190 324 350 324 390 312L372 352L334 344L270 414L206 344L168 352Z" fill="#06343a" opacity=".25" transform="translate(2 6)"/><path d="M148 310C190 322 350 322 392 310L374 350L336 342L270 410L204 342L166 350Z" fill="url(#laG)"/>`;
  let r1='',r2='';for(let i=-4;i<=4;i++){const x=270+i*12,y=386-Math.abs(i)*12.6;r1+=`M${x} ${P(y-8)}h4v4h4v4h-4v4h-4v-4h-4v-4h4zM${x} ${P(y-18)}h4v4h-4z`;if(i%2)r2+=`M${x-1} ${P(y-30)}h6v2h-6zM${x+1} ${P(y-32)}h2v6h-2z`;}
  s+=`<path d="${r1}" fill="#c2222e"/><path d="${r2}" fill="#1f6b45"/><path d="M172 344L204 336L270 402L336 336L368 344" stroke="#c2222e" stroke-width="2" fill="none"/>`;
  s+=`<path d="M124 314C170 330 370 330 416 314" stroke="#7a4a1e" stroke-width="15" fill="none" stroke-linecap="round"/><path d="M124 312C170 328 370 328 416 312" stroke="url(#laD)" stroke-width="0" fill="none"/><path d="M124 312C170 328 370 328 416 312" stroke="#e0aa62" stroke-width="10" fill="none" stroke-linecap="round"/><path d="M124 312C170 328 370 328 416 312" stroke="#8f5a26" stroke-width="10" stroke-linecap="butt" stroke-dasharray="2 9" fill="none"/>`;
  // венецът на лазарката
  const cx=404,cy=392,Rx=62;s+=`<circle cx="${cx+4}" cy="${cy+6}" r="${Rx}" fill="none" stroke="#06343a" stroke-width="26" opacity=".3"/><circle cx="${cx}" cy="${cy}" r="${Rx}" fill="none" stroke="#3f7a34" stroke-width="12"/>`;
  for(let i=0;i<24;i++){const a=i*15,[x,y]=pol(cx,cy,Rx,a);s+=at(x,y,a+90+(i%2?38:-38),1,leaf2(27,6.5,i%2?'#7fbd4e':'#5fa242','#3f7a34'));}
  const F=[i=>rose('#e85a78','#d23c60','#b8264c','#7a0f2c','#94183a'),i=>daisy(22),i=>geranium('#f07fb0','#e0609a','#8c1f56'),i=>daffodil('#ffe27a','#d9a32a','#f4941f'),i=>cornflower('#5f7fe8','#3f5cc8','#6a3aa8')];
  for(let i=0;i<14;i++){const [x,y]=pol(cx,cy,Rx+(i%2?3:-2),i*360/14-90),f=[0,1,2,3,1,4,2][i%7];s+=at(x,y,i*40,[.58,.78,.98,.68,.72][f],F[f]());}
  // панделки от венеца
  s+=`<path d="M352 432C340 450 344 462 330 478L342 478L348 486C358 468 354 456 364 440Z" fill="#d3303c"/><path d="M364 440C358 458 366 468 360 486L370 480L380 486C380 468 372 458 376 446Z" fill="#f0c04a"/>`;
  s+=sparkle(70,130,8,'#ffe08a',.8)+sparkle(474,122,7,'#ffe08a',.75)+sparkle(60,330,6,'#fff',.55)+sparkle(490,276,6,'#fff',.55);
  return slim(s)+grainRect(16)+ribbon(N_rosette,{a:'#ffd46a',b:'#ff7a6a'});
}
card({
  id: 'lazarovden', art: artLazar, top: 496,
  colors: { ink: '#eaf6f2', title: '#fffbe8', accent: '#ffd46a', muted: '#cfe6e2', line: 'rgba(255,212,106,.4)', head: '#ffe9ae', seal: '#ffd46a', panel: 'rgba(0,30,34,.2)', leaf: '#0a4a52' },
  demo: { h: 'Честит Лазаровден!', to: 'За Лазар и Лазарина', w: 'Нека лазарската песен донесе здраве на къщата, а пролетта — радост на всички в нея!', l: 'Пременени момичета с венци на главите обикалят домовете, пеят и благославят. Стопанката ги дарява с яйца, които те събират в кошнички.' },
});
})();
