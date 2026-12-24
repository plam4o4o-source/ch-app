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
// мак отпред, r≈34
function poppy(g1,g2,ln){
  const pt='M0 0C-20-6-34-20-26-31C-20-38-13-31-7-35C-2-38 4-33 9-35C17-38 24-34 27-28C32-18 18-5 0 0Z';
  let s='';[[0,g1],[180,g1],[90,g2],[272,g2]].forEach(([a,g])=>s+=`<path d="${pt}" fill="${g}" stroke="${ln}" stroke-width=".8" stroke-opacity=".5" transform="rotate(${a})"/>`);
  let f='';for(const a of [90,272,0,180])for(const q of [-18,-7,6,17]){const [x,y]=pol(0,0,15,a-90+q),[u,v]=pol(0,0,27,a-90+q*1.15);f+=`M${P(x)} ${P(y)}L${P(u)} ${P(v)}`;}
  s+=`<path d="${f}" stroke="${ln}" stroke-width=".9" stroke-opacity=".4" fill="none"/>`;
  for(let k=0;k<4;k++)s+=`<ellipse cy="-9" rx="6" ry="6.5" fill="#241420" transform="rotate(${k*90})"/>`;
  const st=[];for(let k=0;k<18;k++)st.push(pol(0,0,k%2?11.5:9,k*20));
  return s+dots(st,2.6,'#17101a')+`<circle r="6" fill="#9db26a"/><path d="M0-5.5V5.5M-4.8-2.8L4.8 2.8M-4.8 2.8L4.8-2.8" stroke="#4c5a2c" stroke-width="1.3"/>`;
}
// метличина, r≈27
function cornflower(a,b,c){
  const f='M0 0L-3.5-12C-6-17-8-20-9.5-24L-4.6-20.5L-2.6-27L0-21.5L2.6-27L4.6-20.5L9.5-24C8-20 6-17 3.5-12Z';
  let s='';for(let k=0;k<9;k++)s+=`<path d="${f}" fill="${k%2?a:b}" transform="rotate(${k*40})"/>`;
  let q='';for(let k=0;k<14;k++){const [x,y]=pol(0,0,k%2?10.5:7.5,k*25.7);q+=`M0 0L${P(x)} ${P(y)}`;}
  const t=[];for(let k=0;k<14;k++)t.push(pol(0,0,k%2?10.5:7.5,k*25.7));
  return s+`<circle r="7" fill="${c}"/><path d="${q}" stroke="${c}" stroke-width="1.8" stroke-linecap="round"/>`+dots(t,2.2,'#f3d9ff',.9);
}
// житен клас, сочи нагоре: n двойки зърна
function ear(n,a,b,c,L=0){
  const G='M0 0C-7-4-8-14-1-21C6-14 6-4 0 0Z';let aw='',s='';const h=n*10.5;
  for(let k=0;k<n;k++){const y=-k*10.5;aw+=`M-5 ${y-16}L${P(-13-(n-k)*.6)} ${y-50}M5 ${y-16}L${P(13+(n-k)*.6)} ${y-50}`;}
  s+=`<path d="${aw}M0 ${-h-14}V${-h-46}" stroke="${c}" stroke-width=".9" stroke-opacity=".8" fill="none" stroke-linecap="round"/><path d="M0 ${L}V${-h}" stroke="${c}" stroke-width="2.4" stroke-linecap="round"/>`;
  for(let k=0;k<n;k++){const y=-k*10.5;s+=`<path d="${G}" fill="${b}" stroke="${c}" stroke-width=".7" transform="translate(2.5 ${y}) rotate(28)"/><path d="${G}" fill="${a}" stroke="${c}" stroke-width=".7" transform="translate(-2.5 ${y-3}) rotate(-26)"/>`;}
  return s+`<path d="${G}" fill="${a}" stroke="${c}" stroke-width=".7" transform="translate(0 ${-h+2})"/>`;
}
const N_ear=["a..a..b..",".aaa.....","a.a.a.b..",".aaa.bcb.","a.a.a.b..",".aaa.....","..a...b.."];
// Август: сноп жито, извит във венец, с метличини и макове
function artWheat(){
  let s=`<defs>${grain(26)}${rgAt('whA',.5,.28,.85,[0,'#c9713a'],[.38,'#8a3c18'],[1,'#4d1d0e'])}${rg('whB',[0,'#ffe0a0',.55],[1,'#ffe0a0',0])}${lg('whC',[0,'#fff0b8'],[.6,'#f5c95a'],[1,'#dd9f2e'])}${rgAt('whD',.5,1,1,[0,'#a81a14'],[.5,'#e23a24'],[1,'#ff6f4a'])}${rgAt('whE',.5,1,1,[0,'#b8201a'],[.5,'#f04a2e'],[1,'#ff9166'])}${lg('whF',[0,'#f7dd96'],[1,'#c98f34'])}</defs>
  <rect width="540" height="960" fill="url(#whA)"/><circle cx="270" cy="250" r="240" fill="url(#whB)"/>`;
  const cx=270,cy=262,R=150;
  s+=`<g transform="translate(4 9)"><path d="M${pol(cx,cy,R,72).map(P).join(' ')}A${R} ${R} 0 1 0 ${pol(cx,cy,R,108).map(P).join(' ')}" fill="none" stroke="#3a1206" stroke-width="26" opacity=".18"/></g>`;
  // сламките: две дъги от връзката нагоре
  const arc=(r,a0,a1)=>{const [x,y]=pol(cx,cy,r,a0),[u,v]=pol(cx,cy,r,a1);return `M${P(x)} ${P(y)}A${r} ${r} 0 0 ${a1>a0?1:0} ${P(u)} ${P(v)}`;};
  [[-9,'#a86a1e',3.4],[8,'#b87a28',3.4],[-5,'#d9a040',3],[4,'#e6b354',3],[0,'#f5d07a',2.6]].forEach(([q,c,w])=>s+=`<path d="${arc(R+q,86,-62+q)}${arc(R+q,94,242-q)}" stroke="${c}" stroke-width="${w}" fill="none"/>`);
  // класовете — огледално от двете страни, връх към върха на венеца
  const E1=(n)=>ear(n,'#f8d36c','#dfa234','#c98f3a'),E2=(n)=>ear(n,'#eebd52','#cf902a','#c98f3a');
  const side=(m)=>{let o='';for(let i=0;i<9;i++){const a=64-i*16.5,out=i%2;const [x,y]=pol(cx,cy,R+(out?6:-5),m>0?a:180-a);o+=`<g transform="translate(${P(x)} ${P(y)}) rotate(${P(m>0?a+(out?22:-14):180-a+180-(out?22:-14))})">${(out?E2:E1)(i>6?4:5)}</g>`;}return o;};
  s+=side(1)+side(-1);
  // листа на житото и връзката
  s+=`<path d="M250 404H290L286 424H254Z" fill="#9a601a"/>`;
  let st='',st2='';for(let i=-6;i<=6;i++){const x=270+i*3.4,p=`M${P(x)} 404Q${P(270+i*4.6)} 440 ${P(270+i*12)} ${476-Math.abs(i)*2.6}`;i%2?st+=p:st2+=p;}
  s+=`<path d="${st}" stroke="#b87a28" stroke-width="4" fill="none" stroke-linecap="round"/><path d="${st2}" stroke="#f0c662" stroke-width="3.6" fill="none" stroke-linecap="round"/>`;
  const PO=()=>poppy('url(#whD)','url(#whE)','#7a100c'),CO=()=>cornflower('#6f97ff','#4168e0','#6a3ac0');
  const lf=(a,d,r,k)=>{const [x,y]=pol(cx,cy,R+d,a);return at(x,y,r,k,leaf2(38,8,'#8fae4e','#5f8436','#dbe9a4'));};
  s+=lf(66,2,-10,1)+lf(114,2,190,1)+lf(58,10,20,.9)+lf(122,10,160,.9)+lf(74,-12,-60,.8)+lf(106,-12,240,.8);
  [[90,'P',1.28,0],[70,'C',1.1,2],[110,'C',1.1,2],[57,'P',.72,4],[123,'P',.72,4],[79,'C',.74,24],[101,'C',.74,24],[46,'C',.72,-2],[134,'C',.72,-2]].forEach(([a,t,k,d],i)=>{const [x,y]=pol(cx,cy,R+d,a);s+=`<circle cx="${P(x+1)}" cy="${P(y+4)}" r="${P((t==='P'?32:25)*k)}" fill="#3a1206" opacity=".22"/>`+at(x,y,i*41+8,k,t==='P'?PO():CO());});
  s+=at(cx,cy-R+1,0,.86,CO())+at(cx-24,cy-R+8,20,.6,CO())+at(cx+24,cy-R+8,50,.6,CO());
  s+=initialSlot({x:270,y:296,size:152,fill:'url(#whC)'})+dateSlot({x:270,y:335,size:10.5,spacing:3.4,fill:'#ffe9b4'});
  s+=sparkle(66,128,8,'#ffe0a0',.8)+sparkle(476,116,8,'#ffe0a0',.75)+sparkle(500,380,6,'#ffe0a0',.6)+sparkle(44,392,6,'#ffe0a0',.6);
  return slim(s)+grainRect(26)+ribbon(N_ear,{a:'#f5c95a',b:'#ff7a55',c:'#8fb0ff'});
}
card({
  id: 'w_wheat', art: artWheat, top: 492,
  colors: { ink: '#fdf0dc', title: '#fff6dc', accent: '#ffd36e', muted: '#f0d6b8', line: 'rgba(255,211,110,.4)', head: '#ffe6a6', seal: '#ffd36e', panel: 'rgba(40,10,0,.2)', leaf: '#6b2c12' },
  demo: { h: 'Честит имен ден!', to: 'За Мария и Марин', w: 'Нека трудът ви се отплаща като житото — зрънце по зрънце, а накрая — пълен хамбар!', l: 'Август е месецът на прибраната реколта. От новото жито се меси първият хляб и се раздава на близки и съседи за здраве и берекет.' },
});
})();
