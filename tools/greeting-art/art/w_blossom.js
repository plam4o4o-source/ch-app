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
// овощен цвят, r≈21
function blossom(g,ln='#efb9c4',st='#e38a9c'){
  let s='';for(let k=0;k<5;k++)s+=`<path d="M0-2C-10-6-12-19-4.5-21C-2-21.5-1-20 0-19C1-20 2-21.5 4.5-21C12-19 10-6 0-2Z" fill="${g}" transform="rotate(${k*72})"/>`;
  s=`<g stroke="${ln}" stroke-width=".7">${s}</g>`;let q='';const t=[];for(let k=0;k<10;k++){const [x,y]=pol(0,0,k%2?10.5:7.5,k*36+6);q+=`M0 0L${P(x)} ${P(y)}`;t.push([x,y]);}
  return s+`<path d="${q}" stroke="${st}" stroke-width=".8"/>`+dots(t,2.5,'#f2b02f')+`<circle r="2.6" fill="#b8c95a"/>`;
}
// кокиче: стъбло от (0,0) нагоре h, цветът виси
function snowdrop(h,gr,g,ln){
  return `<path d="M0 0C-2 ${-h*.5} -2 ${-h} 8 ${-h-8}C15 ${-h-13} 21 ${-h-6} 21 ${-h+2}" fill="none" stroke="${gr}" stroke-width="2.6" stroke-linecap="round"/><path d="M6 ${-h-5}C8 ${-h-20} 18 ${-h-22} 24 ${-h-18}C16 ${-h-14} 12 ${-h-8} 8 ${-h-4}Z" fill="${gr}"/>`+at(21,-h+4,0,1,`<path d="M0 6C-6 14-6 24 0 27C6 24 6 14 0 6Z" fill="#eef6df"/><path d="M-3 22L0 18L3 22" stroke="#4d9a45" stroke-width="2.4" fill="none" stroke-linecap="round"/><path d="M-2 3C-16 10-18 26-12 34C-4 30 0 16 1 4Z" fill="${g}" stroke="${ln}" stroke-width=".7"/><path d="M2 3C16 10 18 26 12 34C4 30 0 16-1 4Z" fill="${g}" stroke="${ln}" stroke-width=".7"/><path d="M0 3C-8 12-7 28 0 35C7 28 8 12 0 3Z" fill="#fff" stroke="${ln}" stroke-width=".7"/><path d="M0 8V28" stroke="${ln}" stroke-width=".8"/><ellipse cy="1" rx="4.6" ry="5.6" fill="${gr}"/>`);
}
const N_tulip=["a.a.a.....",".aaa......","..a...b.b.","b.a.b..b..",".bab...c..","..b...ccc.","..b....c.."];
// Ранна пролет: овощен цвят и кокичета
function artBloss(){
  let s=`<defs>${grain(24)}${rgAt('blA',.5,.27,.85,[0,'#6f88d8'],[.45,'#4459b0'],[1,'#232f74'])}${rg('blB',[0,'#a9bcf5',.35],[1,'#a9bcf5',0])}${lg('blC',[0,'#ffffff'],[1,'#ffd3df'])}${rgAt('blD',.5,1,1,[0,'#ffc2d0'],[.6,'#fff'],[1,'#fff'])}${rgAt('blE',.5,1,1,[0,'#f593ae'],[.6,'#ffd3de'],[1,'#ffeaf0'])}${lg('blF',[0,'#fff'],[1,'#dde8f4'])}${lg('blG',[0,'#8a6248'],[1,'#5a3a2c'])}</defs>
  <rect width="540" height="960" fill="url(#blA)"/><circle cx="270" cy="256" r="240" fill="url(#blB)"/>`;
  const cx=270,cy=258,R=150;
  // две преплетени клонки
  const wave=(ph,am)=>{let d='';for(let k=0;k<=60;k++){const a=k*6-90,[x,y]=pol(cx,cy,R+am*Math.sin(a*4*D+ph),a);d+=(k?'L':'M')+P(x)+' '+P(y);}return d;};
  s+=`<g transform="translate(4 7)">${ringShade(cx,cy,R,'#131f5a',.08)}</g><path d="${wave(0,8)}" stroke="#4a2f26" stroke-width="8" fill="none" stroke-linejoin="round"/><path d="${wave(0,8)}" stroke="#8a6248" stroke-width="3" fill="none"/><path d="${wave(3.14,8)}" stroke="#5a3a2c" stroke-width="6.5" fill="none" stroke-linejoin="round"/><path d="${wave(3.14,8)}" stroke="#a07a5c" stroke-width="2.2" fill="none"/>`;
  // странични клончета с пъпки
  const pup=(x,y,a,k)=>at(x,y,a,k,`<path d="M0 0V-7" stroke="#7f9a4a" stroke-width="2.4"/><path d="M0-7C-8-9-9-20 0-24C9-20 8-9 0-7Z" fill="#f48aa8"/><path d="M0-7C2-12 2-18 0-24C9-20 8-9 0-7Z" fill="#e0648a"/><path d="M-5-8C-3-12 3-12 5-8C3-4-3-4-5-8Z" fill="#7f9a4a"/>`);
  for(let i=0;i<14;i++){const a=i*360/14-70,o=i%2?1:-1;if(a>58&&a<118||i===0||i===13)continue;const [x,y]=pol(cx,cy,R+o*6,a),[u,v]=pol(cx,cy,R+o*(o>0?36:30),a+9),[p,q]=pol(cx,cy,R+o*20,a+3);s+=`<path d="M${P(x)} ${P(y)}Q${P(p)} ${P(q)} ${P(u)} ${P(v)}" stroke="#6a4636" stroke-width="3.4" fill="none" stroke-linecap="round"/>`+pup(u,v,a+(o>0?100:-10),.85)+pup(p,q,a+(o>0?60:-60),.62);}
  for(let i=0;i<26;i++){const a=i*360/26,[x,y]=pol(cx,cy,R+(i%2?9:-9),a);s+=at(x,y,a+90+(i%2?-46:46),1,leaf2(24,6.5,i%3?'#a8d46a':'#8cc25a','#639a40','#e3f5bd'));}
  // цветове
  const r=rnd(12);for(let i=0;i<30;i++){const a=i*12-90+r()*4;if(a>66&&a<114)continue;const d=(i%3-1)*15+r()*5,[x,y]=pol(cx,cy,R+d,a);s+=at(x,y,r()*72,[1.12,.8,.96,.7][i%4],blossom(i%4===2||i%7===3?'url(#blE)':'url(#blD)'));}
  // кокичетата долу
  const lf=(x,y,b,h)=>`<path d="M${x-4} ${y}Q${P(x+b*.3-5)} ${P(y-h*.6)} ${x+b} ${y-h}Q${P(x+b*.3+6)} ${P(y-h*.5)} ${x+4} ${y}Z" fill="#5fa25a"/><path d="M${x} ${y}Q${P(x+b*.3)} ${P(y-h*.55)} ${x+b} ${y-h}Q${P(x+b*.3+6)} ${P(y-h*.5)} ${x+4} ${y}Z" fill="#3d7f45"/>`;
  s+=lf(238,462,-44,74)+lf(302,462,46,74)+lf(254,464,-20,88)+lf(288,464,22,90)+lf(270,466,-4,70);
  const sd=(x,y,a,h,m)=>`<g transform="translate(${x} ${y}) rotate(${a})${m?' scale(-1 1)':''}">${snowdrop(h,'#4d9350','url(#blF)','#a9bcd6')}</g>`;
  s+=sd(246,462,-24,62,1)+sd(294,462,24,62,0)+sd(262,464,-5,82,1)+sd(276,464,6,76,0);
  s+=`<path d="M150 474C176 462 206 464 226 456C250 446 292 446 314 456C334 464 364 462 392 474C356 484 186 484 150 474Z" fill="url(#blF)"/><path d="M196 472C230 460 304 458 346 472" stroke="#b9c8ea" stroke-width="2" fill="none" stroke-linecap="round"/>`;
  [[60,170,20],[486,150,-30],[92,420,50],[462,398,10],[46,318,-10],[504,280,35],[420,440,60],[126,446,-40]].forEach(([x,y,a],i)=>s+=`<path d="M0 0C-7-4-8-12-2-15C5-16 8-6 0 0Z" fill="${i%2?'#ffd3de':'#fff'}" opacity=".85" transform="translate(${x} ${y}) rotate(${a})"/>`);
  s+=initialSlot({x:270,y:288,size:152,fill:'url(#blC)'})+dateSlot({x:270,y:327,size:10.5,spacing:3.4,fill:'#fff3d6'});
  return slim(s)+grainRect(24,.14)+ribbon(N_tulip,{a:'#ffd3de',b:'#b5dc82',c:'#fff'});
}
card({
  id: 'w_blossom', art: artBloss, top: 496,
  colors: { ink: '#f2f4ff', title: '#ffffff', accent: '#ffd0dc', muted: '#d9dff7', line: 'rgba(255,208,220,.42)', head: '#ffffff', seal: '#ffd0dc', panel: 'rgba(12,20,70,.22)', leaf: '#3a4a9a' },
  demo: { h: 'Честит имен ден!', to: 'За Благовеста и Пролет', w: 'Както първият цвят носи надежда, така и днешният ден да ви донесе добри новини!', l: 'Кокичето е първото цвете, което си пробива път през снега, а разцъфналото дръвче е знак, че зимата вече си е отишла.' },
});
})();
