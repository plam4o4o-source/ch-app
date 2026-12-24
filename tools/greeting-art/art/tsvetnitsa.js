(()=>{
const at=(x,y,r,k,inner)=>`<g transform="translate(${P(x)} ${P(y)})${r?` rotate(${P(r)})`:''}${k&&k!==1?` scale(${P(k)})`:''}">${inner}</g>`;
const pol=(cx,cy,R,a)=>[cx+R*Math.cos(a*D),cy+R*Math.sin(a*D)];
const rg=(id,...st)=>`<radialGradient id="${id}">${st.map(([o,c,a])=>`<stop offset="${o}" stop-color="${c}"${a==null?'':` stop-opacity="${a}"`}/>`).join('')}</radialGradient>`;
const lg=(id,...st)=>`<linearGradient id="${id}" x2="0" y2="1">${st.map(([o,c,a])=>`<stop offset="${o}" stop-color="${c}"${a==null?'':` stop-opacity="${a}"`}/>`).join('')}</linearGradient>`;
const dots=(pts,w,c,o)=>`<path d="${pts.map(([x,y])=>`M${P(x)} ${P(y)}h.1`).join('')}" stroke="${c}" stroke-width="${w}" stroke-linecap="round" fill="none"${o?` opacity="${o}"`:''}/>`;
// по-лек запис: един знак след запетаята и общ заоблен край на линиите
const slim=s=>{const n=(t,q)=>t.replace(/-?\d*\.\d+/g,v=>String(Math.round(v*q)/q).replace(/^(-?)0\./,'$1.'));return '<g stroke-linecap="round">'+s.replace(/ stroke-linecap="round"/g,'').replace(/ d="([^"]*)"/g,(m,d)=>` d="${n(d,10).replace(/ +(?=[-A-Za-z])/g,'').replace(/([A-Za-z]) +/g,'$1')}"`).replace(/translate\([^)]*\)/g,m=>n(m,10))+'</g>';};
// лентите горе и долу: всеки ред клетки е къса дебела черта — много по-кратък път от квадратчета
const ribbon=(m,c1,c2,cell=3)=>[[10,c1],[950-m.length*cell,c2||c1]].map(([y,c])=>{const o={};m.forEach((row,j)=>{const w=row.length;for(let i=0,N=540/cell;i<N;){const ch=row[i%w];let k=i;while(k<N&&row[k%w]===ch)k++;if(ch!=='.')(o[ch]=o[ch]||[]).push(`M${i*cell} ${y+(j+.5)*cell}h${(k-i)*cell}`);i=k;}});return Object.entries(o).map(([k,v])=>`<path d="${v.join('')}" stroke="${c[k]}" stroke-width="${cell}" fill="none"/>`).join('');}).join('');
// лист с тъмна половина и жилка; сочи надясно
const leaf2=(l,w,a,b,v)=>`<path d="${leaf(l,w)}" fill="${a}"/><path d="M0 0C${P(l*.3)} ${w} ${P(l*.7)} ${w} ${l} 0Z" fill="${b}"/>${v?`<path d="M0 0H${P(l*.86)}" stroke="${v}" stroke-width=".9" fill="none"/>`:''}`;
const petal=(w,h)=>`M0 0C${-w} ${P(-h*.2)} ${P(-w*1.1)} ${-h} 0 ${-h}C${P(w*1.1)} ${-h} ${w} ${P(-h*.2)} 0 0Z`;
// лайка / маргаритка, r≈R
function daisy(R,n=14,line='#a9b3c2',sh='#e1e7ef'){
  const ring=(L,off)=>{let d='';for(let k=0;k<n;k++){const [x,y]=pol(0,0,L,off+k*360/n);d+=`M0 0L${P(x)} ${P(y)}`;}return d;},w=R*.27,L=R-w/2;
  const ln=(d,c,q)=>`<path d="${d}" stroke="${c}" stroke-width="${P(q)}" stroke-linecap="round" fill="none"/>`,a=ring(L*.98,180/n),b=ring(L,0),t=[];for(let k=0;k<12;k++)t.push(pol(-R*.02,-R*.03,R*.06*Math.sqrt(k)*1.25,k*137.5));
  return ln(a,line,w+1.2)+ln(a,sh,w)+ln(b,line,w+.8)+ln(b,'#fff',w-.7)+`<circle r="${P(R*.32)}" cy="${P(R*.03)}" fill="#c98412"/><circle r="${P(R*.29)}" fill="#f6b92b"/>`+dots(t,P(R*.06),'#fde07a');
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
// вързана панделка: g — преливка/цвят, dk — сянка
const bow=(g,dk)=>`<path d="M-3 3C-8 18-20 32-30 50L-18 46L-12 57C-6 40 0 22 4 6Z" fill="${g}"/><path d="M3 3C8 18 20 32 30 50L18 46L12 57C6 40 0 22-4 6Z" fill="${g}"/><path d="M0 0C-20-26-54-22-54-2C-54 18-22 18 0 0Z" fill="${g}"/><path d="M0 0C20-26 54-22 54-2C54 18 22 18 0 0Z" fill="${g}"/><path d="M-6 0C-20-10-38-14-42-4C-36 6-20 6-6 0ZM6 0C20-10 38-14 42-4C36 6 20 6 6 0Z" fill="${dk}" opacity=".55"/><rect x="-8" y="-9" width="16" height="18" rx="6" fill="${g}" stroke="${dk}" stroke-width="1"/>`;
const tulip=(a,b,c)=>`<path d="M-13-2C-18-18-14-34-10-40C-5-36-2-32 0-28C2-32 5-36 10-40C14-34 18-18 13-2C9 5-9 5-13-2Z" fill="${b}"/><path d="M0 4C-12 2-16-16-10-40C-3-32 0-20 0 4Z" fill="${a}"/><path d="M0 4C12 2 16-16 10-40C3-32 0-20 0 4Z" fill="${a}"/><path d="M0 4C-9-4-9-26 0-38C9-26 9-4 0 4Z" fill="${c}"/>`;
function daffodil(a,b,c){let s='';for(let k=0;k<6;k++)s+=`<path d="${petal(9,25)}" fill="${k%2?a:'#fff4c0'}" stroke="${b}" stroke-width=".7" transform="rotate(${k*60})"/>`;let w='';for(let k=0;k<12;k++){const [x,y]=pol(0,0,k%2?9.2:11,k*30);w+=(k?'L':'M')+P(x)+' '+P(y);}
  return s+`<path d="${w}Z" fill="${c}" stroke="${b}" stroke-width="1" stroke-linejoin="round"/><circle r="6" fill="#c9660f" opacity=".7"/>`+dots([[0,-2.5],[2.4,1],[-2.4,1]],2.4,'#ffe58a');}
const N_tree=[".....a......","..a..a..a...",".aa.aaa.aa.b","..aa.a.aa...","...aaaaa....",".b...a...b..","bbb.aaa.bbb."];
// Цветница (Връбница): китка от върбови клонки, здравец и пролетни цветя
function artTsvet(){
  let s=`<defs>${grain(15)}${lg('tsA',[0,'#d9c8ee'],[.45,'#f1e8fa'],[1,'#f8f3fc'])}${rg('tsB',[0,'#fffbe8',1],[.6,'#fff6da',.6],[1,'#fff6da',0])}${lg('tsC',[0,'#e6d98a'],[1,'#a9b04a'])}${lg('tsD',[0,'#e0434a'],[1,'#a3172a'])}${lg('tsE',[0,'#7fae4e'],[1,'#4d7f35'])}</defs>
  <rect width="540" height="960" fill="url(#tsA)"/><circle cx="270" cy="240" r="250" fill="url(#tsB)"/>`;
  let ray='';for(let k=0;k<24;k++){const a=k*15+4,[x,y]=pol(270,300,420,a-2.2),[u,v]=pol(270,300,420,a+2.2);ray+=`M270 300L${P(x)} ${P(y)}L${P(u)} ${P(v)}Z`;}
  s+=`<path d="${ray}" fill="#fff" opacity=".22"/>`;
  // върбова клонка: извита, с редуващи се листа и реси
  const twig=(L,b,a,seed)=>{const r=rnd(seed),q=t=>[2*(1-t)*t*b*.15+t*t*b,-(2*(1-t)*t*L*.55+t*t*L)];let o=`<path d="M0 0Q${P(b*.15)} ${P(-L*.55)} ${b} ${-L}" stroke="#a5682e" stroke-width="3.6" fill="none" stroke-linecap="round"/><path d="M-1 0Q${P(b*.15-1)} ${P(-L*.55)} ${b-.5} ${-L}" stroke="#d8a052" stroke-width="1.2" fill="none"/>`;
    const n=13;for(let i=3;i<=n;i++){const t=i/n,[x,y]=q(t),[x2,y2]=q(Math.min(1,t+.02)),[x1,y1]=q(t-.02),an=Math.atan2(y2-y1,x2-x1)/D,sd=i%2?1:-1;
      if(i%3===1&&i<n)o+=at(x,y,an+sd*34,1,`<ellipse cx="15" rx="13" ry="5.2" fill="url(#tsC)"/>`+dots([[5,-3],[9,3],[13,-4],[17,3.5],[21,-3],[25,1],[11,-.5],[19,0]],2.6,'#fff3a0'));
      else o+=at(x,y,i===n?an:an+sd*(30+r()*10),1,leaf2(i===n?30:34-t*8,5,i%2?'#8fbf58':'#a6cf6a','#6a9d43'));}
    return at(270,392,a,1,o);};
s+=twig(236,-18,-24,21)+twig(236,18,24,22)+twig(228,-10,-7,23)+twig(240,-60,-44,24)+twig(240,60,44,25)+twig(276,-66,-34,3)+twig(276,66,34,4)+twig(286,-34,-16,5)+twig(286,34,16,6)+twig(286,8,0,7)+twig(226,-80,-52,8)+twig(226,80,52,9);
  // дръжките под връзката
  s+=`<g fill="none" stroke-linecap="round"><path d="M262 388C252 420 240 444 226 470M278 388C288 420 300 444 314 470" stroke="#6a9d43" stroke-width="5"/><path d="M266 388C262 424 256 450 250 476M274 388C278 424 284 450 292 474" stroke="#a5682e" stroke-width="5"/><path d="M270 388V480" stroke="#7fae4e" stroke-width="5.5"/></g>`;
  // листа от здравец и лалета
  const gl=(x,y,a,k)=>at(x,y,a,k,geraniumLeaf(26,'#4f9b50','#2b703c','#bfe3a8'));
  s+=gl(178,330,-58,1.25)+gl(362,330,58,1.25)+gl(212,366,-74,1.15)+gl(328,366,74,1.15)+gl(270,214,0,1.05);
  const tl=(x,y,a,c)=>at(x,y,a,1.25,`<path d="M0 0C2 30-2 50 0 78" stroke="url(#tsE)" stroke-width="0"/><path d="M0 2V70" stroke="#5f9a44" stroke-width="4"/>`+tulip(...c));
  const R=['#dd3a4a','#9f1730','#f3677a'],Y=['#f3a92a','#c9741a','#ffcf5a'],V=['#8d56b8','#5f2f8c','#b98adb'];
  s+=tl(222,226,-14,R)+tl(318,226,14,V)+tl(176,266,-32,Y)+tl(364,266,32,R);
  const gz=(x,y,k)=>at(x,y,0,k,geranium('#ea6aa2','#d94f8d','#8c1f56'));
  s+=at(270,250,0,1.45,daffodil('#ffe27a','#d9a32a','#f4941f'))+at(216,290,-20,1.35,daffodil('#ffe27a','#d9a32a','#f4941f'))+at(324,290,24,1.35,daffodil('#ffe27a','#d9a32a','#f4941f'));
  s+=gz(182,306,1.15)+gz(358,308,1.15)+gz(242,322,1.2)+gz(300,322,1.2)+gz(166,284,.8)+gz(376,284,.8);
  const vio=(x,y,a,k)=>at(x,y,a,k,`<path d="${petal(8,15)}" fill="#6a3fa8" transform="rotate(-32)"/><path d="${petal(8,15)}" fill="#6a3fa8" transform="rotate(32)"/><path d="${petal(7,13)}" fill="#8458c4" transform="rotate(-100)"/><path d="${petal(7,13)}" fill="#8458c4" transform="rotate(100)"/><path d="${petal(9.5,16)}" fill="#7a4dbb" transform="rotate(180)"/><path d="M0 3V10M-2 3L-4 9M2 3L4 9" stroke="#e8dcff" stroke-width="1"/><circle r="2.6" fill="#f7b52f"/>`);
  s+=at(270,346,0,1.15,daisy(24))+vio(228,350,-14,1.15)+vio(312,350,14,1.15)+vio(204,336,-30,.95)+vio(336,336,30,.95)+vio(270,302,0,1.05);
  // връзката
  s+=at(270,390,0,.92,bow('url(#tsD)','#6b0c1c'));
  [[70,180,20],[462,150,-30],[92,400,50],[452,398,10],[52,300,-10],[494,284,35]].forEach(([x,y,a],i)=>s+=`<ellipse cx="${x}" cy="${y}" rx="4.5" ry="8" fill="${i%2?'#f3a9c8':'#b98adb'}" opacity=".75" transform="rotate(${a} ${x} ${y})"/>`);
  return slim(s)+grainRect(15,.1)+ribbon(N_tree,{a:'#7a3fa0',b:'#5f9a44'});
}
card({
  id: 'tsvetnitsa', art: artTsvet, top: 492,
  colors: { ink: '#45305c', title: '#5a2a80', accent: '#a5243c', muted: '#63507a', line: 'rgba(90,42,128,.24)', head: '#5a2a80', seal: '#5a2a80', panel: 'rgba(255,255,255,.6)', leaf: '#d6ec9a' },
  demo: { h: 'Честита Цветница!', to: 'За Цветелина и Явор', w: 'Нека осветената върбова клонка пази дома ви, а цветята в него никога не свършват!', l: 'На Цветница в църквата се освещават върбови клонки. Отнасят ги вкъщи и ги поставят до домашната икона — за здраве през цялата година.' },
});
})();
